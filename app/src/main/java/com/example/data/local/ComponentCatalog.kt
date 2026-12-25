package com.example.data.local

import com.example.data.model.ComponentCategory
import com.example.data.model.ComponentEntry

object ComponentCatalog {
    val all: List<ComponentEntry> = listOf(
        // RESISTORS
        ComponentEntry(
            id = "res_carbon_film",
            category = ComponentCategory.RESISTORS,
            name = "Axial Through-Hole Resistor",
            symbolKey = "resistor",
            definition = "A passive two-terminal component that provides controlled electrical resistance according to Ohm's Law (V = I × R).",
            workingPrinciple = "Conductive film or composite material restricts the flow of charge carriers, converting excess electrical energy into heat proportional to P = I²R.",
            characteristics = listOf(
                "Common ratings: 1/8 W, 1/4 W, 1/2 W, 1 W",
                "Standard E12 / E24 / E96 series values",
                "4-band (±5%, ±10%), 5-band (±1%), 6-band (adds ppm/K tempco)",
                "Non-polarized — orientation in circuit does not matter",
            ),
            types = listOf("Carbon Film (tan body)", "Metal Film (blue body, ±1%)", "Wirewound (power)", "SMD Thick Film (e.g., 103 = 10 kΩ)"),
            applications = listOf("Current limiting for LEDs", "Voltage dividers & sensor biasing", "Pull-up / pull-down logic lines", "RC timing and filter networks"),
            advantages = listOf("Inexpensive and widely available", "Stable and predictable behavior", "Non-polarized and easy to read via color bands"),
            limitations = listOf("Dissipates power as heat", "Color bands can fade or appear ambiguous under poor lighting", "Must be measured with a multimeter for verified resistance"),
            examples = listOf("220 Ω (Red-Red-Brown-Gold) for 5V LEDs", "10 kΩ (Brown-Black-Orange-Gold) pull-up resistor", "1 kΩ ±1% metal film (Brown-Black-Black-Brown-Brown)"),
            inspectionTip = "Locate the wider gap before the gold/silver/brown tolerance band so you read the bands in the correct order.",
        ),
        ComponentEntry(
            id = "res_smd",
            category = ComponentCategory.RESISTORS,
            name = "SMD Chip Resistor",
            symbolKey = "resistor",
            definition = "A miniature surface-mount resistor marked with 3-digit, 4-digit, or EIA-96 alphanumeric codes.",
            workingPrinciple = "A thin resistive layer deposited on a ceramic substrate limits current between end-cap solder terminations.",
            characteristics = listOf(
                "3-digit code: first two digits + multiplier (472 = 4.7 kΩ)",
                "4-digit code: first three digits + multiplier (1002 = 10 kΩ)",
                "'R' indicates decimal point (4R7 = 4.7 Ω)",
                "Tiny packages: 0402, 0603, 0805, 1206",
            ),
            types = listOf("Thick Film General Purpose", "Thin Film Precision", "Current-Sense Shunt"),
            applications = listOf("Smartphones and compact PCBs", "High-frequency RF circuits", "Battery current sensing"),
            advantages = listOf("Minimal parasitic inductance", "Tiny PCB footprint", "Low cost in automated assembly"),
            limitations = listOf("Lower power rating than axial power resistors", "0402 and smaller parts often have no printed markings"),
            examples = listOf("103 = 10 kΩ", "471 = 470 Ω", "0 / 000 = 0 Ω jumper"),
            inspectionTip = "Use diffuse angled lighting to read laser-etched dark codes on matte black ceramic bodies.",
        ),
        // CAPACITORS
        ComponentEntry(
            id = "cap_electrolytic",
            category = ComponentCategory.CAPACITORS,
            name = "Aluminum Electrolytic Capacitor",
            symbolKey = "capacitor_polarized",
            definition = "A polarized high-capacitance capacitor using an aluminum oxide dielectric layer and conductive electrolyte.",
            workingPrinciple = "Applying DC voltage separates positive and negative charge across an ultra-thin insulating oxide layer, storing energy as E = ½CV².",
            characteristics = listOf(
                "Typical range: 1 µF to 10,000+ µF",
                "Polarized: stripe with minus signs marks the negative (cathode) lead",
                "Voltage rating printed directly (e.g., 16V, 25V, 50V)",
                "Temperature ratings commonly 85 °C or 105 °C",
            ),
            types = listOf("Radial Through-Hole", "Axial", "SMD Can Electrolytic", "Solid Polymer"),
            applications = listOf("Power supply smoothing & bulk decoupling", "Audio coupling and bass filtering", "Low-frequency timing circuits"),
            advantages = listOf("Very high capacitance per unit volume", "Low cost for bulk energy storage"),
            limitations = listOf("Reverse polarity can vent or burst the capacitor", "Electrolyte dries out over time, increasing ESR", "Poor high-frequency performance compared to ceramic"),
            examples = listOf("100 µF 25V rail bulk capacitor", "470 µF 16V power filter", "10 µF 50V coupling cap"),
            inspectionTip = "Always read both capacitance (µF) and maximum working voltage (V), and check for a bulging top vent.",
        ),
        ComponentEntry(
            id = "cap_ceramic",
            category = ComponentCategory.CAPACITORS,
            name = "Ceramic Disc / MLCC Capacitor",
            symbolKey = "capacitor",
            definition = "A non-polarized capacitor using ceramic material as its dielectric, ideal for high-frequency bypassing.",
            workingPrinciple = "Electric dipoles inside the ceramic polarize when voltage is applied across opposing metal plates, storing and releasing energy rapidly.",
            characteristics = listOf(
                "3-digit code in picofarads: 104 = 10 × 10⁴ pF = 100 nF (0.1 µF)",
                "Non-polarized — safe in AC or bidirectional circuits",
                "Very low ESR and ESL at high frequencies",
                "Dielectric classes: C0G/NP0 (stable), X7R, Y5V",
            ),
            types = listOf("Ceramic Disc (through-hole)", "Multilayer Ceramic Chip (MLCC)", "High-Voltage Safety Disc (X/Y class)"),
            applications = listOf("IC power-pin decoupling (0.1 µF)", "Crystal oscillator loading (18–22 pF)", "RF filtering and snubber networks"),
            advantages = listOf("Fast transient response", "Long lifespan with no electrolyte", "Compact and non-polarized"),
            limitations = listOf("Lower max capacitance than electrolytics", "Class 2 (X7R/Y5V) loses capacitance under DC bias"),
            examples = listOf("104 = 0.1 µF (100 nF)", "103 = 10 nF (0.01 µF)", "22 = 22 pF"),
            inspectionTip = "A bar beneath the 3-digit code sometimes indicates voltage class; small SMD MLCCs carry no printed value.",
        ),
        ComponentEntry(
            id = "cap_film",
            category = ComponentCategory.CAPACITORS,
            name = "Polyester / Film Capacitor",
            symbolKey = "capacitor",
            definition = "A non-polarized capacitor built with thin plastic film dielectrics such as polyester (Mylar) or polypropylene.",
            workingPrinciple = "Metalized film electrodes separated by a stable polymer dielectric store electrostatic energy with minimal leakage and distortion.",
            characteristics = listOf(
                "Typical markings: '104J 63V' (100 nF, ±5%, 63V)",
                "Tolerance letters: J = ±5%, K = ±10%, M = ±20%",
                "Low dielectric absorption and tight stability",
            ),
            types = listOf("Box Film (yellow/red/blue cube)", "Dipped Polyester", "Polypropylene Audio/AC Safety"),
            applications = listOf("Audio crossovers and tone controls", "Precision integrators & timing", "AC mains suppression (X2 rated only)"),
            advantages = listOf("High stability over time and temperature", "Self-healing in metalized film types"),
            limitations = listOf("Physically larger than ceramic equivalents", "More expensive for large capacitance"),
            examples = listOf("224K 100V = 0.22 µF ±10% 100V", "105J 63V = 1 µF ±5% 63V"),
            inspectionTip = "Read the printed code carefully: the letter immediately after the digits encodes tolerance, not unit.",
        ),
        // INDUCTORS
        ComponentEntry(
            id = "ind_power",
            category = ComponentCategory.INDUCTORS,
            name = "Wirewound / Shielded Power Inductor",
            symbolKey = "inductor",
            definition = "A passive two-terminal component that stores energy in a magnetic field whenever current flows through its coiled wire.",
            workingPrinciple = "By Faraday's Law, changing current induces an opposing voltage (V = L × dI/dt), resisting sudden current changes while passing steady DC.",
            characteristics = listOf(
                "3-digit code in µH: 470 = 47 µH, 101 = 100 µH",
                "'R' indicates decimal in µH: 4R7 = 4.7 µH, 2R2 = 2.2 µH",
                "Key unprinted specs: saturation current (Isat) and DC resistance (DCR)",
                "Axial color-coded inductors look similar to resistors (often pale green body)",
            ),
            types = listOf("Ferrite Toroid", "SMD Shielded Power Drum", "Axial Molded RF Choke", "Air-Core RF Coil"),
            applications = listOf("Buck/boost switch-mode power supplies", "EMI / RF noise suppression chokes", "LC resonant tuning circuits"),
            advantages = listOf("High efficiency energy transfer in SMPS", "Effective high-frequency noise filtering"),
            limitations = listOf("Magnetic core saturation cannot be seen visually", "Physical size grows quickly at high current ratings"),
            examples = listOf("330 = 33 µH", "100 = 10 µH", "4R7 = 4.7 µH"),
            inspectionTip = "Distinguish axial inductors from resistors by checking for a pale green or fatter body and verifying low DC resistance on a multimeter.",
        ),
        // BJTs
        ComponentEntry(
            id = "bjt_transistor",
            category = ComponentCategory.BJTS,
            name = "Bipolar Junction Transistor (BJT)",
            symbolKey = "bjt",
            definition = "A three-terminal current-controlled semiconductor device (Base, Collector, Emitter) used for switching and linear amplification.",
            workingPrinciple = "A small current flowing into the Base-Emitter junction (NPN) or out of it (PNP) controls a much larger Collector-Emitter current (Ic ≈ β × Ib).",
            characteristics = listOf(
                "Three terminals: Base (B), Collector (C), Emitter (E)",
                "NPN / PNP polarity CANNOT be determined from package shape alone",
                "Pinout varies by part & manufacturer (e.g., BC547 vs 2N2222A TO-92 are reversed!)",
                "Common packages: TO-92, SOT-23, TO-126, TO-220",
            ),
            types = listOf("NPN (e.g., 2N2222A, 2N3904, BC547, TIP120)", "PNP (e.g., 2N3906, BC557, 2N2907)"),
            applications = listOf("Driving relays, buzzers, and LED strips", "Small-signal audio preamplifiers", "Logic level shifting and inverter stages"),
            advantages = listOf("Predictable Vbe (~0.65–0.7 V) turn-on threshold", "Low cost and widely documented"),
            limitations = listOf("Requires continuous base current when on", "Pinouts differ across identically shaped TO-92 parts"),
            examples = listOf("BC547 (NPN, flat face left-to-right: C-B-E)", "2N2222A / 2N3904 (NPN, flat face left-to-right: E-B-C)", "BC557 (PNP, flat face left-to-right: C-B-E)"),
            inspectionTip = "Always read the laser-etched part number on the flat face and verify C-B-E vs E-B-C pinout in its datasheet before soldering.",
        ),
        // FETs
        ComponentEntry(
            id = "fet_mosfet",
            category = ComponentCategory.FETS,
            name = "MOSFET / JFET Field-Effect Transistor",
            symbolKey = "mosfet",
            definition = "A three-terminal voltage-controlled transistor (Gate, Drain, Source) with extremely high gate input impedance.",
            workingPrinciple = "An electric field created by Gate-Source voltage (Vgs) modulates a conductive semiconductor channel between Drain and Source without drawing steady gate current.",
            characteristics = listOf(
                "Terminals: Gate (G), Drain (D), Source (S)",
                "Key parameters: Vds(max), Vgs(th), Rds(on), N-channel vs P-channel",
                "Common packages: TO-220, TO-252 (DPAK), SOIC-8, SOT-23, TO-92 (JFET)",
                "Check logic-level gate rating before driving directly from 3.3V/5V MCUs",
            ),
            types = listOf("N-Channel Enhancement MOSFET (e.g., IRLZ44N, IRF540N, 2N7000)", "P-Channel MOSFET (e.g., IRF9540N, AO3401)", "N-Channel JFET (e.g., J201, 2N5457)"),
            applications = listOf("High-efficiency DC motor & LED PWM control", "Power supply switching and DC-DC converters", "Reverse polarity protection circuits"),
            advantages = listOf("Virtually zero steady-state gate current", "Very low Rds(on) conduction loss", "Fast switching speeds"),
            limitations = listOf("Sensitive to static electricity (ESD) on the gate", "Standard power MOSFETs may not turn fully on at 3.3V logic"),
            examples = listOf("IRLZ44N (Logic-level N-CH, TO-220: G-D-S)", "2N7000 (Small-signal N-CH, TO-92)", "IRF9540N (P-CH, TO-220: G-D-S)"),
            inspectionTip = "A TO-220 package can house a MOSFET, BJT, voltage regulator, or Schottky diode — never assume without reading the part marking.",
        ),
        // DIODES
        ComponentEntry(
            id = "dio_standard",
            category = ComponentCategory.DIODES,
            name = "Rectifier / Signal / Zener Diode",
            symbolKey = "diode",
            definition = "A polarized two-terminal semiconductor junction that allows current to flow readily in one direction (Anode → Cathode).",
            workingPrinciple = "Forward bias shrinks the PN depletion region so current conducts above ~0.7 V (silicon) or ~0.3 V (Schottky); reverse bias blocks current up to breakdown voltage.",
            characteristics = listOf(
                "Printed band ring ALWAYS marks the Cathode (−)",
                "Common silicon rectifier: 1N4001–1N4007 (1 A, 50–1000 V)",
                "Fast signal diode: 1N4148 (glass DO-35 body)",
                "Zener diodes regulate at reverse breakdown voltage (printed on body)",
            ),
            types = listOf("Rectifier Diode (1N4007)", "Schottky Barrier Diode (1N5819, low Vf)", "Fast Switching Signal Diode (1N4148)", "Zener Voltage Reference Diode", "Light-Emitting Diode (LED)"),
            applications = listOf("AC-to-DC bridge rectification", "Inductive flyback protection across relays/motors", "Reverse polarity protection", "Voltage clamping and regulation"),
            advantages = listOf("Simple passive protection", "Low cost and reliable polarity marking"),
            limitations = listOf("Forward voltage drop wastes power as heat", "Glass-body 1N4148 and Zener diodes look nearly identical without reading codes"),
            examples = listOf("1N4007 (1 A, 1000 V rectifier)", "1N5819 (1 A, 40 V Schottky)", "1N4148 (high-speed signal)"),
            inspectionTip = "Use a multimeter's diode mode to measure forward drop (~0.2–0.35 V Schottky, ~0.6–0.7 V Silicon) and verify cathode orientation.",
        ),
        // INTEGRATED CIRCUITS
        ComponentEntry(
            id = "ic_dip_smd",
            category = ComponentCategory.ICS,
            name = "Integrated Circuit (DIP / SOIC / QFP)",
            symbolKey = "ic",
            definition = "A miniaturized electronic circuit combining transistors, resistors, capacitors, and logic blocks on a single silicon die inside a multi-pin package.",
            workingPrinciple = "Internal silicon stages process analog voltages, timing signals, power regulation, or digital logic according to the part number's architecture.",
            characteristics = listOf(
                "Pin 1 is marked by a dot, dimple, or semicircular notch on one end",
                "Pin numbering goes counter-clockwise when viewed from above",
                "Date/lot codes often appear beneath or beside the actual part number",
                "Prefixes identify manufacturer/grade (e.g., NE, LM, SN, CD, MC, TL)",
            ),
            types = listOf("Timers (NE555)", "Op-Amps (LM358, LM741)", "Linear Regulators (L7805, LM317)", "Logic & Drivers (CD4017, 74HC595, L293D)", "Microcontrollers (ATmega328P)"),
            applications = listOf("Pulse generation and PWM control", "Sensor signal amplification", "Regulated DC power rails", "Embedded control & digital interfacing"),
            advantages = listOf("Drastically reduces PCB size and part count", "Tightly matched internal transistor behavior"),
            limitations = listOf("Package alone never identifies internal function", "Exceeding supply voltage or reversing power pins permanently damages the IC"),
            examples = listOf("NE555P (DIP-8 timer)", "LM358N (DIP-8 dual op-amp)", "L7805CV (TO-220 5V regulator)"),
            inspectionTip = "Strip manufacturing prefixes/suffixes carefully when searching the IC Explorer (e.g., NE555P → NE555), and never trust obscured OCR text blindly.",
        ),
    )

    fun byCategory(category: ComponentCategory): List<ComponentEntry> =
        all.filter { it.category == category }

    fun search(query: String, category: ComponentCategory? = null): List<ComponentEntry> {
        val base = if (category != null) byCategory(category) else all
        if (query.isBlank()) return base
        val q = query.trim().lowercase()
        return base.filter { entry ->
            entry.name.lowercase().contains(q) ||
                entry.category.label.lowercase().contains(q) ||
                entry.definition.lowercase().contains(q) ||
                entry.examples.any { it.lowercase().contains(q) } ||
                entry.types.any { it.lowercase().contains(q) }
        }
    }
}
