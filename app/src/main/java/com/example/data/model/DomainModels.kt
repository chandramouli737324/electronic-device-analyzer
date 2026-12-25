package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class ComponentCategory(
    val label: String,
    val shortLabel: String,
    val code: String,
    val description: String,
) {
    RESISTORS(
        label = "Resistors",
        shortLabel = "Resistors",
        code = "R",
        description = "Limit current & divide voltage",
    ),
    CAPACITORS(
        label = "Capacitors",
        shortLabel = "Capacitors",
        code = "C",
        description = "Store charge & filter signals",
    ),
    INDUCTORS(
        label = "Inductors",
        shortLabel = "Inductors",
        code = "L",
        description = "Store magnetic energy & choke AC",
    ),
    BJTS(
        label = "BJTs",
        shortLabel = "BJTs",
        code = "Q",
        description = "Current-controlled transistors",
    ),
    FETS(
        label = "FETs",
        shortLabel = "FETs",
        code = "M",
        description = "Voltage-controlled MOSFET & JFET",
    ),
    DIODES(
        label = "Diodes",
        shortLabel = "Diodes",
        code = "D",
        description = "One-way current & regulation",
    ),
    ICS(
        label = "Integrated Circuits",
        shortLabel = "ICs",
        code = "U",
        description = "Timers, op-amps, regulators & logic",
    );

    companion object {
        fun fromLabel(raw: String): ComponentCategory? =
            entries.firstOrNull {
                it.label.equals(raw.trim(), ignoreCase = true) ||
                    it.shortLabel.equals(raw.trim(), ignoreCase = true) ||
                    it.name.equals(raw.trim(), ignoreCase = true)
            }
    }
}

enum class ScanStatus(val displayLabel: String) {
    IDENTIFIED("Identified"),
    PARTIALLY_IDENTIFIED("Partially Identified"),
    NEEDS_CLEARER_IMAGE("Needs Clearer Image"),
    UNKNOWN("Unknown Component");

    companion object {
        fun safeParse(raw: String?): ScanStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: UNKNOWN
    }
}

enum class VerificationLevel(val displayLabel: String, val detail: String) {
    AI_VISUAL(
        displayLabel = "AI Visual Classification",
        detail = "Classified from package shape and visual cues only; electrical ratings require measurement or datasheet check.",
    ),
    OCR_EXTRACTED(
        displayLabel = "OCR Marking Extracted",
        detail = "Text markings read visually from the component body. Verify against the physical part in bright light.",
    ),
    VERIFIED_DB(
        displayLabel = "Catalog Reference Matched",
        detail = "Matched against ElectroVision AI's bundled educational reference database.",
    ),
    UNVERIFIED(
        displayLabel = "Unverified / Needs Inspection",
        detail = "Part number or bands could not be confirmed reliably from the image.",
    );

    companion object {
        fun safeParse(raw: String?): VerificationLevel =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: UNVERIFIED
    }
}

data class ComponentEntry(
    val id: String,
    val category: ComponentCategory,
    val name: String,
    val symbolKey: String,
    val definition: String,
    val workingPrinciple: String,
    val characteristics: List<String>,
    val types: List<String>,
    val applications: List<String>,
    val advantages: List<String>,
    val limitations: List<String>,
    val examples: List<String>,
    val inspectionTip: String,
    val isEducationalReference: Boolean = true,
)

data class IcPin(
    val number: Int,
    val name: String,
    val function: String,
)

data class IcRecord(
    val partNumber: String,
    val name: String,
    val manufacturer: String,
    val family: String,
    val packageType: String,
    val supplyVoltage: String,
    val description: String,
    val applications: List<String>,
    val pins: List<IcPin>,
    val relatedIcs: List<String>,
    val datasheetNote: String,
    val isVerifiedEducational: Boolean = true,
)

data class LessonEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val categoryTag: String,
    val readMinutes: Int,
    val summary: String,
    val keyPoints: List<String>,
    val practicalExample: String,
    val symbolKey: String,
)

data class QuizQuestion(
    val id: String,
    val topic: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val visualTag: String? = null,
)

data class ResistorBandColor(
    val id: String,
    val label: String,
    val color: Color,
    val textColor: Color,
    val digit: Int?,
    val multiplier: Double?,
    val tolerance: String?,
    val tempCoeffPpm: Int?,
)

data class ResistorCalcResult(
    val resistanceOhms: Double,
    val formattedValue: String,
    val tolerance: String,
    val tempCoeff: String?,
    val steps: List<String>,
    val rangeText: String,
)

data class AiAnalysisResult(
    val category: String,
    val componentName: String,
    val status: ScanStatus,
    val extractedMarkings: String,
    val extractedValue: String,
    val colorBands: List<String>,
    val toleranceOrRating: String,
    val workingPrinciple: String,
    val applications: String,
    val pinoutNotes: String,
    val verificationLevel: VerificationLevel,
    val uncertaintyNotes: String,
    val matchedIcPart: String? = null,
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false,
)
