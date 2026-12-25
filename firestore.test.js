const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "user_alice_01";
const BOB_UID = "user_bob_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any user subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("scans").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quiz_results").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get());
});

test("Cross-user access to scans, quiz_results, and lesson_progress is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const ts = new Date(Date.now() - 4000);
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("scans").doc("alice_scan").set({
      userId: ALICE_UID,
      category: "Resistors",
      componentName: "10k Resistor",
      status: "IDENTIFIED",
      verificationLevel: "AI_VISUAL",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("scans").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("scans").doc("alice_scan").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quiz_results").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("scans").doc("alice_scan").update({
      notes: "Unauthorized edit",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("scans").doc("alice_scan").delete());
});

test("Signed-in user can manage their own scans, quiz results, and lesson progress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const scanRef = aliceDb.collection("users").doc(ALICE_UID).collection("scans").doc("scan_001");

  await assertSucceeds(
    scanRef.set({
      userId: ALICE_UID,
      category: "Resistors",
      componentName: "4-Band Carbon Film Resistor",
      status: "IDENTIFIED",
      extractedMarkings: "",
      extractedValue: "10 kΩ",
      colorBands: "Brown, Black, Orange, Gold",
      toleranceOrRating: "±5%",
      workingPrinciple: "Limits electrical current per Ohm's law.",
      applications: "Pull-up resistor",
      pinoutNotes: "Non-polarized",
      verificationLevel: "AI_VISUAL",
      notes: "Measured 9.94 kΩ",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scans").orderBy("createdAt", "desc").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").orderBy("createdAt", "desc").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get()
  );
  await assertSucceeds(
    scanRef.update({
      notes: "Verified on DMM",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    scanRef.update({
      componentName: "Tampered",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(scanRef.delete());
});
