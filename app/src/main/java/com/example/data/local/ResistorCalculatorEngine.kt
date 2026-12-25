package com.example.data.local

import com.example.data.model.ResistorBandColor
import com.example.data.model.ResistorCalcResult
import com.example.ui.theme.BandBlack
import com.example.ui.theme.BandBlue
import com.example.ui.theme.BandBrown
import com.example.ui.theme.BandGold
import com.example.ui.theme.BandGray
import com.example.ui.theme.BandGreen
import com.example.ui.theme.BandOrange
import com.example.ui.theme.BandRed
import com.example.ui.theme.BandSilver
import com.example.ui.theme.BandViolet
import com.example.ui.theme.BandWhite
import com.example.ui.theme.BandYellow
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.TextPrimary
import kotlin.math.abs

object ResistorCalculatorEngine {
    val allColors: List<ResistorBandColor> = listOf(
        ResistorBandColor("black", "Black", BandBlack, TextPrimary, 0, 1.0, null, 250),
        ResistorBandColor("brown", "Brown", BandBrown, TextPrimary, 1, 10.0, "±1%", 100),
        ResistorBandColor("red", "Red", BandRed, TextPrimary, 2, 100.0, "±2%", 50),
        ResistorBandColor("orange", "Orange", BandOrange, LabBgDeep, 3, 1_000.0, null, 15),
        ResistorBandColor("yellow", "Yellow", BandYellow, LabBgDeep, 4, 10_000.0, null, 25),
        ResistorBandColor("green", "Green", BandGreen, TextPrimary, 5, 100_000.0, "±0.5%", 20),
        ResistorBandColor("blue", "Blue", BandBlue, TextPrimary, 6, 1_000_000.0, "±0.25%", 10),
        ResistorBandColor("violet", "Violet", BandViolet, TextPrimary, 7, 10_000_000.0, "±0.1%", 5),
        ResistorBandColor("gray", "Gray", BandGray, TextPrimary, 8, 100_000_000.0, "±0.05%", 1),
        ResistorBandColor("white", "White", BandWhite, LabBgDeep, 9, 1_000_000_000.0, null, null),
        ResistorBandColor("gold", "Gold", BandGold, LabBgDeep, null, 0.1, "±5%", null),
        ResistorBandColor("silver", "Silver", BandSilver, LabBgDeep, null, 0.01, "±10%", null),
    )

    val digitColors: List<ResistorBandColor> = allColors.filter { it.digit != null }
    val firstDigitColors: List<ResistorBandColor> = allColors.filter { it.digit != null && it.digit > 0 }
    val multiplierColors: List<ResistorBandColor> = allColors.filter { it.multiplier != null }
    val toleranceColors: List<ResistorBandColor> = allColors.filter { it.tolerance != null }
    val tempCoeffColors: List<ResistorBandColor> = allColors.filter { it.tempCoeffPpm != null }

    fun findById(id: String): ResistorBandColor =
        allColors.firstOrNull { it.id == id } ?: allColors.first()

    fun calculate(
        bandCount: Int,
        band1: ResistorBandColor,
        band2: ResistorBandColor,
        band3: ResistorBandColor,
        multiplier: ResistorBandColor,
        tolerance: ResistorBandColor,
        tempCoeff: ResistorBandColor?,
    ): ResistorCalcResult {
        val d1 = band1.digit ?: 0
        val d2 = band2.digit ?: 0
        val d3 = band3.digit ?: 0
        val mult = multiplier.multiplier ?: 1.0

        val significantDigits = if (bandCount == 4) {
            d1 * 10 + d2
        } else {
            d1 * 100 + d2 * 10 + d3
        }

        val ohms = significantDigits * mult
        val formatted = formatOhms(ohms)
        val tolStr = tolerance.tolerance ?: "±20%"
        val tolPercent = parseTolerancePercent(tolStr)
        val minOhms = ohms * (1.0 - tolPercent / 100.0)
        val maxOhms = ohms * (1.0 + tolPercent / 100.0)
        val rangeStr = "${formatOhms(minOhms)} – ${formatOhms(maxOhms)}"
        val tempStr = if (bandCount == 6 && tempCoeff?.tempCoeffPpm != null) {
            "${tempCoeff.tempCoeffPpm} ppm/K"
        } else {
            null
        }

        val steps = buildList {
            if (bandCount == 4) {
                add("1. Significant digits: ${band1.label} ($d1) and ${band2.label} ($d2) → $significantDigits")
                add("2. Multiplier: ${multiplier.label} (×${formatMultiplier(mult)})")
            } else {
                add("1. Significant digits: ${band1.label} ($d1), ${band2.label} ($d2), ${band3.label} ($d3) → $significantDigits")
                add("2. Multiplier: ${multiplier.label} (×${formatMultiplier(mult)})")
            }
            add("3. Resistance: $significantDigits × ${formatMultiplier(mult)} = $formatted")
            add("4. Tolerance: ${tolerance.label} ($tolStr) → Range $rangeStr")
            if (tempStr != null && tempCoeff != null) {
                add("5. Temperature coeff: ${tempCoeff.label} ($tempStr)")
            }
        }

        return ResistorCalcResult(
            resistanceOhms = ohms,
            formattedValue = formatted,
            tolerance = tolStr,
            tempCoeff = tempStr,
            steps = steps,
            rangeText = rangeStr,
        )
    }

    fun formatOhms(ohms: Double): String {
        val absVal = abs(ohms)
        return when {
            absVal >= 1_000_000_000.0 -> "${trimDecimal(ohms / 1_000_000_000.0)} GΩ"
            absVal >= 1_000_000.0 -> "${trimDecimal(ohms / 1_000_000.0)} MΩ"
            absVal >= 1_000.0 -> "${trimDecimal(ohms / 1_000.0)} kΩ"
            else -> "${trimDecimal(ohms)} Ω"
        }
    }

    private fun formatMultiplier(mult: Double): String = when {
        mult >= 1_000_000_000.0 -> "1 G"
        mult >= 1_000_000.0 -> "${trimDecimal(mult / 1_000_000.0)} M"
        mult >= 1_000.0 -> "${trimDecimal(mult / 1_000.0)} k"
        mult < 1.0 -> String.format(java.util.Locale.US, "%.2f", mult)
        else -> trimDecimal(mult)
    }

    private fun trimDecimal(value: Double): String {
        val formatted = String.format(java.util.Locale.US, "%.2f", value)
        return formatted.trimEnd('0').trimEnd('.')
    }

    private fun parseTolerancePercent(tol: String): Double =
        tol.replace("±", "").replace("%", "").toDoubleOrNull() ?: 5.0
}
