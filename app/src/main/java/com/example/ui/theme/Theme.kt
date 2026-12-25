package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixSurface = androidx.compose.ui.graphics.Color(0xFF1D3557)

private val LabColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = LabBgDeep,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanBright,
    secondary = CobaltBlue,
    onSecondary = TextPrimary,
    secondaryContainer = CobaltContainer,
    onSecondaryContainer = CobaltSoft,
    tertiary = StatusGreen,
    onTertiary = LabBgDeep,
    tertiaryContainer = StatusGreenContainer,
    onTertiaryContainer = StatusGreen,
    background = LabBgDeep,
    onBackground = TextPrimary,
    surface = LabSurface,
    onSurface = TextPrimary,
    surfaceVariant = LabSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = LabBgDeep,
    surfaceContainerLow = LabSurface,
    surfaceContainer = LabSurfaceElevated,
    surfaceContainerHigh = LabSurfaceHigh,
    surfaceContainerHighest = ColorMixSurface,
    outline = LabOutline,
    outlineVariant = LabOutline.copy(alpha = 0.55f),
    error = StatusRed,
    onError = LabBgDeep,
    errorContainer = StatusRedContainer,
    onErrorContainer = StatusRed,
)

val LabShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ElectroVisionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LabColorScheme,
        typography = Typography,
        shapes = LabShapes,
        content = content,
    )
}
