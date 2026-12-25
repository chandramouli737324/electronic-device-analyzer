package com.example.data.local

import com.example.data.model.IcPin
import com.example.data.model.IcRecord

object IcCatalog {
    val all: List<IcRecord> = listOf(
        IcRecord(
            partNumber = "NE555",
            name = "Precision Timer IC",
            manufacturer = "Texas Instruments / Signetics (original)",
            family = "Analog Timer",
            packageType = "DIP-8 / SOIC-8",
            supplyVoltage = "4.5 V to 16 V DC",
            description = "Classic precision timing IC capable of producing accurate time delays (monostable) or continuous square-wave oscillation (astable).",
            applications = listOf("LED flashers & tone generators", "PWM dimming and motor control", "Debounce & delay circuits", "Missing-pulse detectors"),
            pins = listOf(
                IcPin(1, "GND", "Ground reference (0 V)"),
                IcPin(2, "TRIG", "Trigger input — pulls output HIGH when < 1/3 VCC"),
                IcPin(3, "OUT", "Push-pull timer output"),
                IcPin(4, "RESET", "Active-LOW reset input (tie to VCC if unused)"),
                IcPin(5, "CTRL", "Control voltage (2/3 VCC; decouple via 10 nF to GND)"),
                IcPin(6, "THRES", "Threshold input — pulls output LOW when > 2/3 VCC"),
                IcPin(7, "DISCH", "Open-collector discharge path for timing capacitor"),
                IcPin(8, "VCC", "Positive supply voltage (+4.5 V to +16 V)"),
            ),
            relatedIcs = listOf("TLC555", "LM556", "CD4017"),
            datasheetNote = "Educational reference summary. Always confirm exact suffix ratings (e.g., NE555P vs TLC555 CMOS) against the manufacturer datasheet.",
        ),
        IcRecord(
            partNumber = "LM358",
            name = "Dual Operational Amplifier",
            manufacturer = "Texas Instruments / ON Semiconductor",
            family = "Analog Op-Amp",
            packageType = "DIP-8 / SOIC-8",
            supplyVoltage = "3 V to 32 V (single) or ±1.5 V to ±16 V",
            description = "Two independent high-gain, internally frequency-compensated op-amps designed specifically for single-supply operation down to 3 V.",
            applications = listOf("Sensor amplification", "Voltage comparators", "Active low-pass filters", "Battery-powered analog conditioning"),
            pins = listOf(
                IcPin(1, "OUT1", "Channel 1 output"),
                IcPin(2, "IN1−", "Channel 1 inverting input"),
                IcPin(3, "IN1+", "Channel 1 non-inverting input"),
                IcPin(4, "GND", "Negative supply / ground"),
                IcPin(5, "IN2+", "Channel 2 non-inverting input"),
                IcPin(6, "IN2−", "Channel 2 inverting input"),
                IcPin(7, "OUT2", "Channel 2 output"),
                IcPin(8, "VCC", "Positive supply voltage"),
            ),
            relatedIcs = listOf("LM324", "LM741", "TL072"),
            datasheetNote = "Educational reference summary. Note: output is not rail-to-rail (typically swings to VCC − 1.5 V).",
        ),
        IcRecord(
            partNumber = "LM741",
            name = "General-Purpose Single Op-Amp",
            manufacturer = "Texas Instruments (historically Fairchild)",
            family = "Analog Op-Amp",
            packageType = "DIP-8 / SOIC-8",
            supplyVoltage = "±10 V to ±18 V (dual supply recommended)",
            description = "Foundational general-purpose operational amplifier widely taught in university electronics labs for inverting, non-inverting, and summing circuits.",
            applications = listOf("Educational lab experiments", "Basic voltage followers", "DC differential amplifiers", "Analog summers & integrators"),
            pins = listOf(
                IcPin(1, "OFFSET N1", "Offset null adjustment"),
                IcPin(2, "IN−", "Inverting input"),
                IcPin(3, "IN+", "Non-inverting input"),
                IcPin(4, "V−", "Negative supply voltage"),
                IcPin(5, "OFFSET N2", "Offset null adjustment"),
                IcPin(6, "OUT", "Single-ended output"),
                IcPin(7, "V+", "Positive supply voltage"),
                IcPin(8, "NC", "No internal connection"),
            ),
            relatedIcs = listOf("LM358", "TL071", "NE5532"),
            datasheetNote = "Educational reference summary. Not ideal for low-voltage 5 V single-supply designs; prefer LM358 or rail-to-rail op-amps.",
        ),
        IcRecord(
            partNumber = "L7805",
            name = "Fixed +5 V Linear Voltage Regulator",
            manufacturer = "STMicroelectronics / TI (LM7805)",
            family = "Power Management",
            packageType = "TO-220 / DPAK",
            supplyVoltage = "Input 7 V to 25 V (max ~35 V depending on variant)",
            description = "Three-terminal positive linear regulator delivering a fixed regulated +5 V DC output with built-in thermal overload and short-circuit protection.",
            applications = listOf("Benchtop +5 V logic rails", "Microcontroller supply regulation", "Post-rectifier linear supplies"),
            pins = listOf(
                IcPin(1, "IN", "Unregulated DC input (add 0.33 µF decoupling cap to GND)"),
                IcPin(2, "GND", "Ground reference (metal tab connected to GND)"),
                IcPin(3, "OUT", "Regulated +5 V DC output (add 0.1 µF cap to GND)"),
            ),
            relatedIcs = listOf("L7812", "LM317", "AMS1117-3.3"),
            datasheetNote = "Educational reference summary. Dissipates (Vin − 5 V) × Iload as heat; heatsink required at higher currents.",
        ),
        IcRecord(
            partNumber = "LM317",
            name = "Adjustable Positive Voltage Regulator",
            manufacturer = "Texas Instruments / STMicroelectronics",
            family = "Power Management",
            packageType = "TO-220 / SOT-223",
            supplyVoltage = "Output 1.25 V to 37 V (Vin ≥ Vout + 3 V)",
            description = "Adjustable 3-terminal positive linear regulator whose output voltage is set by two external resistors via Vout = 1.25 × (1 + R2/R1).",
            applications = listOf("Variable lab power supplies", "Constant-current LED drivers", "Battery charging current limiters"),
            pins = listOf(
                IcPin(1, "ADJ", "Adjustment pin (reference 1.25 V relative to OUT)"),
                IcPin(2, "OUT", "Regulated output (metal tab is connected to OUT!)"),
                IcPin(3, "IN", "Unregulated DC input"),
            ),
            relatedIcs = listOf("L7805", "L7812", "LM337"),
            datasheetNote = "Educational reference summary. Caution: the TO-220 metal tab is electrically connected to OUT, NOT GND.",
        ),
        IcRecord(
            partNumber = "74HC595",
            name = "8-Bit Serial-In Parallel-Out Shift Register",
            manufacturer = "Texas Instruments / Nexperia / NXP",
            family = "74HC CMOS Logic",
            packageType = "DIP-16 / SOIC-16",
            supplyVoltage = "2 V to 6 V DC",
            description = "High-speed CMOS shift register with a storage register and 3-state outputs, allowing 3 microcontroller pins to control 8 (or daisy-chained) digital outputs.",
            applications = listOf("Expanding MCU digital outputs", "7-segment LED matrix driving", "Serial-to-parallel bus conversion"),
            pins = listOf(
                IcPin(1, "QB", "Parallel output B"),
                IcPin(2, "QC", "Parallel output C"),
                IcPin(3, "QD", "Parallel output D"),
                IcPin(4, "QE", "Parallel output E"),
                IcPin(5, "QF", "Parallel output F"),
                IcPin(6, "QG", "Parallel output G"),
                IcPin(7, "QH", "Parallel output H"),
                IcPin(8, "GND", "Ground (0 V)"),
                IcPin(9, "QH'", "Serial carry-out for daisy-chaining"),
                IcPin(10, "SRCLR", "Active-LOW shift register clear"),
                IcPin(11, "SRCLK", "Shift register clock (rising edge)"),
                IcPin(12, "RCLK", "Latch / storage register clock (rising edge)"),
                IcPin(13, "OE", "Active-LOW output enable"),
                IcPin(14, "SER", "Serial data input"),
                IcPin(15, "QA", "Parallel output A"),
                IcPin(16, "VCC", "Supply voltage (+2 V to +6 V)"),
            ),
            relatedIcs = listOf("CD4017", "74HC165", "SN7400"),
            datasheetNote = "Educational reference summary. Remember total package current limit (~70 mA typical) when driving multiple LEDs.",
        ),
        IcRecord(
            partNumber = "CD4017",
            name = "Decade Counter / Divider (10 Outputs)",
            manufacturer = "Texas Instruments / NXP",
            family = "4000-Series CMOS Logic",
            packageType = "DIP-16 / SOIC-16",
            supplyVoltage = "3 V to 15 V DC",
            description = "5-stage Johnson decade counter with 10 decoded outputs (Q0–Q9) that step HIGH sequentially on each rising clock edge.",
            applications = listOf("LED chaser sequences (often paired with NE555)", "Frequency division by 10", "Rotary step selection circuits"),
            pins = listOf(
                IcPin(1, "Q5", "Decoded output 5"),
                IcPin(2, "Q1", "Decoded output 1"),
                IcPin(3, "Q0", "Decoded output 0 (active on reset)"),
                IcPin(4, "Q2", "Decoded output 2"),
                IcPin(5, "Q6", "Decoded output 6"),
                IcPin(6, "Q7", "Decoded output 7"),
                IcPin(7, "Q3", "Decoded output 3"),
                IcPin(8, "VSS", "Ground (0 V)"),
                IcPin(9, "Q8", "Decoded output 8"),
                IcPin(10, "Q4", "Decoded output 4"),
                IcPin(11, "Q9", "Decoded output 9"),
                IcPin(12, "CO", "Carry-out (1 cycle per 10 clocks)"),
                IcPin(13, "CLKEN", "Active-HIGH clock inhibit (tie LOW to count)"),
                IcPin(14, "CLK", "Rising-edge clock input"),
                IcPin(15, "RESET", "Active-HIGH reset to Q0"),
                IcPin(16, "VDD", "Positive supply (+3 V to +15 V)"),
            ),
            relatedIcs = listOf("NE555", "74HC595", "CD4026"),
            datasheetNote = "Educational reference summary. Always use series resistors on LEDs and tie unused inputs (CLKEN/RESET) to GND.",
        ),
        IcRecord(
            partNumber = "L293D",
            name = "Quadruple Half-H Motor Driver",
            manufacturer = "Texas Instruments / STMicroelectronics",
            family = "Motor Driver",
            packageType = "DIP-16",
            supplyVoltage = "Logic 4.5–7 V, Motor 4.5–36 V (600 mA/ch)",
            description = "Integrated dual H-bridge driver with built-in clamp diodes for bidirectional speed and direction control of up to two DC motors or one stepper motor.",
            applications = listOf("Small robotics DC motors", "Bipolar stepper driving", "Relay/solenoid driver arrays"),
            pins = listOf(
                IcPin(1, "EN1,2", "Enable driver pair 1 & 2 (PWM speed control)"),
                IcPin(2, "1A", "Input 1"),
                IcPin(3, "1Y", "Motor output 1"),
                IcPin(4, "GND", "Ground / heatsink pin"),
                IcPin(5, "GND", "Ground / heatsink pin"),
                IcPin(6, "2Y", "Motor output 2"),
                IcPin(7, "2A", "Input 2"),
                IcPin(8, "VCC2", "Motor power supply (up to 36 V)"),
                IcPin(9, "EN3,4", "Enable driver pair 3 & 4"),
                IcPin(10, "3A", "Input 3"),
                IcPin(11, "3Y", "Motor output 3"),
                IcPin(12, "GND", "Ground / heatsink pin"),
                IcPin(13, "GND", "Ground / heatsink pin"),
                IcPin(14, "4Y", "Motor output 4"),
                IcPin(15, "4A", "Input 4"),
                IcPin(16, "VCC1", "Logic supply (+5 V)"),
            ),
            relatedIcs = listOf("DRV8833", "TB6612FNG", "SN754410"),
            datasheetNote = "Educational reference summary. Expect ~1.4–2.4 V bipolar drop across the outputs; consider MOSFET drivers for battery efficiency.",
        ),
        IcRecord(
            partNumber = "LM386",
            name = "Low-Voltage Audio Power Amplifier",
            manufacturer = "Texas Instruments",
            family = "Audio Amplifier",
            packageType = "DIP-8 / SOIC-8",
            supplyVoltage = "4 V to 12 V (LM386N-4 up to 18 V)",
            description = "Compact audio amplifier designed for battery-powered projects, defaulting to a voltage gain of 20 (adjustable up to 200 with an external capacitor).",
            applications = listOf("Mini benchtop speakers", "Intercom and buzzer audio stages", "AM/FM hobby radio receivers"),
            pins = listOf(
                IcPin(1, "GAIN", "Gain setting pin (bridge to pin 8 via 10 µF for gain 200)"),
                IcPin(2, "IN−", "Inverting input (often tied to GND)"),
                IcPin(3, "IN+", "Non-inverting audio input"),
                IcPin(4, "GND", "Ground (0 V)"),
                IcPin(5, "VOUT", "Amplified output (AC-couple via ~220–470 µF cap)"),
                IcPin(6, "VS", "Positive supply voltage"),
                IcPin(7, "BYPASS", "Optional decoupling to GND for lower hum"),
                IcPin(8, "GAIN", "Gain setting pin"),
            ),
            relatedIcs = listOf("PAM8403", "TDA2030", "LM358"),
            datasheetNote = "Educational reference summary. Typical output power is 0.25–0.7 W into an 8 Ω speaker.",
        ),
        IcRecord(
            partNumber = "SN7400",
            name = "Quad 2-Input NAND Gate",
            manufacturer = "Texas Instruments",
            family = "7400 TTL Logic",
            packageType = "DIP-14 / SOIC-14",
            supplyVoltage = "4.75 V to 5.25 V (74HC00: 2 V to 6 V)",
            description = "Four independent 2-input NAND gates — the universal digital logic building block capable of synthesizing any Boolean function.",
            applications = listOf("Combinational logic circuits", "SR latches and debouncing", "Digital electronics fundamentals"),
            pins = listOf(
                IcPin(1, "1A", "Gate 1 input A"),
                IcPin(2, "1B", "Gate 1 input B"),
                IcPin(3, "1Y", "Gate 1 output"),
                IcPin(4, "2A", "Gate 2 input A"),
                IcPin(5, "2B", "Gate 2 input B"),
                IcPin(6, "2Y", "Gate 2 output"),
                IcPin(7, "GND", "Ground (0 V)"),
                IcPin(8, "3Y", "Gate 3 output"),
                IcPin(9, "3A", "Gate 3 input A"),
                IcPin(10, "3B", "Gate 3 input B"),
                IcPin(11, "4Y", "Gate 4 output"),
                IcPin(12, "4A", "Gate 4 input A"),
                IcPin(13, "4B", "Gate 4 input B"),
                IcPin(14, "VCC", "Positive supply (+5 V)"),
            ),
            relatedIcs = listOf("74HC00", "74HC04", "74HC08"),
            datasheetNote = "Educational reference summary. Verify TTL (7400/74LS00) vs CMOS (74HC00) supply and logic thresholds before mixing.",
        ),
    )

    fun normalizePartNumber(raw: String): String {
        val cleaned = raw.uppercase().replace(Regex("[^A-Z0-9\\-]"), "").trim()
        return cleaned
    }

    fun search(query: String): List<IcRecord> {
        if (query.isBlank()) return all
        val norm = normalizePartNumber(query)
        val lower = query.trim().lowercase()
        return all.filter { ic ->
            ic.partNumber.lowercase().contains(lower) ||
                (norm.isNotEmpty() && norm.contains(ic.partNumber.uppercase())) ||
                ic.name.lowercase().contains(lower) ||
                ic.family.lowercase().contains(lower) ||
                ic.manufacturer.lowercase().contains(lower) ||
                ic.description.lowercase().contains(lower)
        }
    }

    fun findBestMatch(rawText: String): IcRecord? {
        if (rawText.isBlank()) return null
        val normalized = normalizePartNumber(rawText)
        return all.firstOrNull { normalized.contains(it.partNumber.uppercase()) }
    }
}
