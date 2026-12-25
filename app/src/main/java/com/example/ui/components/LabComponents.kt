package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.IcRecord
import com.example.data.model.ResistorBandColor
import com.example.data.model.ScanStatus
import com.example.data.model.VerificationLevel
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.LabSurfaceHigh
import com.example.ui.theme.ResistorBodyBlue
import com.example.ui.theme.ResistorBodyTan
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberContainer
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenContainer
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

/**
 * Subtle PCB circuit-grid laboratory background used across screens.
 */
@Composable
fun LabGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val gridColor = LabOutline.copy(alpha = 0.20f)
    val dotColor = ElectricCyan.copy(alpha = 0.08f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LabBgDeep)
            .drawBehind {
                val step = 36.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.8f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.8f)
                    y += step
                }
                var gx = step
                while (gx < size.width) {
                    var gy = step
                    while (gy < size.height) {
                        drawCircle(dotColor, radius = 1.6f, center = Offset(gx, gy))
                        gy += step * 2
                    }
                    gx += step * 2
                }
            }
    ) {
        content()
    }
}

@Composable
fun GlassLabCard(
    modifier: Modifier = Modifier,
    borderColor: Color = LabOutline,
    containerColor: Color = LabSurface.copy(alpha = 0.90f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
fun LocalLabImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun StatusBadge(status: ScanStatus, modifier: Modifier = Modifier) {
    val (bg, fg, icon) = when (status) {
        ScanStatus.IDENTIFIED -> Triple(StatusGreenContainer, StatusGreen, Icons.Outlined.CheckCircle)
        ScanStatus.PARTIALLY_IDENTIFIED -> Triple(CyanContainer, ElectricCyan, Icons.Outlined.Info)
        ScanStatus.NEEDS_CLEARER_IMAGE -> Triple(StatusAmberContainer, StatusAmber, Icons.Outlined.WarningAmber)
        ScanStatus.UNKNOWN -> Triple(StatusRedContainer, StatusRed, Icons.Outlined.HelpOutline)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(
                text = status.displayLabel,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun VerificationChip(level: VerificationLevel, modifier: Modifier = Modifier) {
    val color = when (level) {
        VerificationLevel.VERIFIED_DB -> StatusGreen
        VerificationLevel.OCR_EXTRACTED -> ElectricCyan
        VerificationLevel.AI_VISUAL -> StatusAmber
        VerificationLevel.UNVERIFIED -> StatusRed
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
    ) {
        Text(
            text = level.displayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

/**
 * Crisp technical schematic symbol drawn with Compose Canvas.
 */
@Composable
fun CircuitSymbolCanvas(
    symbolKey: String,
    tint: Color = ElectricCyan,
    modifier: Modifier = Modifier.size(48.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val cx = w / 2f
        val sw = (w * 0.055f).coerceIn(2f, 5f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (symbolKey) {
            "resistor" -> {
                val path = Path().apply {
                    moveTo(w * 0.08f, cy)
                    lineTo(w * 0.22f, cy)
                    lineTo(w * 0.28f, cy - h * 0.20f)
                    lineTo(w * 0.38f, cy + h * 0.20f)
                    lineTo(w * 0.48f, cy - h * 0.20f)
                    lineTo(w * 0.58f, cy + h * 0.20f)
                    lineTo(w * 0.68f, cy - h * 0.20f)
                    lineTo(w * 0.76f, cy)
                    lineTo(w * 0.92f, cy)
                }
                drawPath(path, color = tint, style = stroke)
            }
            "capacitor", "capacitor_polarized" -> {
                drawLine(tint, Offset(w * 0.10f, cy), Offset(w * 0.43f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.43f, h * 0.22f), Offset(w * 0.43f, h * 0.78f), sw * 1.15f, StrokeCap.Round)
                if (symbolKey == "capacitor_polarized") {
                    val arcPath = Path().apply {
                        moveTo(w * 0.60f, h * 0.22f)
                        quadraticTo(w * 0.50f, cy, w * 0.60f, h * 0.78f)
                    }
                    drawPath(arcPath, tint, style = stroke)
                    // Plus mark on anode side
                    drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.32f, h * 0.28f), sw * 0.8f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.26f, h * 0.22f), Offset(w * 0.26f, h * 0.34f), sw * 0.8f, StrokeCap.Round)
                } else {
                    drawLine(tint, Offset(w * 0.57f, h * 0.22f), Offset(w * 0.57f, h * 0.78f), sw * 1.15f, StrokeCap.Round)
                }
                drawLine(tint, Offset(w * 0.57f, cy), Offset(w * 0.90f, cy), sw, StrokeCap.Round)
            }
            "inductor" -> {
                val path = Path().apply {
                    moveTo(w * 0.08f, cy + h * 0.06f)
                    lineTo(w * 0.20f, cy + h * 0.06f)
                    cubicTo(w * 0.20f, cy - h * 0.24f, w * 0.40f, cy - h * 0.24f, w * 0.40f, cy + h * 0.06f)
                    cubicTo(w * 0.40f, cy - h * 0.24f, w * 0.60f, cy - h * 0.24f, w * 0.60f, cy + h * 0.06f)
                    cubicTo(w * 0.60f, cy - h * 0.24f, w * 0.80f, cy - h * 0.24f, w * 0.80f, cy + h * 0.06f)
                    lineTo(w * 0.92f, cy + h * 0.06f)
                }
                drawPath(path, color = tint, style = stroke)
            }
            "diode" -> {
                drawLine(tint, Offset(w * 0.10f, cy), Offset(w * 0.35f, cy), sw, StrokeCap.Round)
                val tri = Path().apply {
                    moveTo(w * 0.35f, h * 0.26f)
                    lineTo(w * 0.35f, h * 0.74f)
                    lineTo(w * 0.65f, cy)
                    close()
                }
                drawPath(tri, color = tint.copy(alpha = 0.25f))
                drawPath(tri, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.65f, h * 0.25f), Offset(w * 0.65f, h * 0.75f), sw * 1.1f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.65f, cy), Offset(w * 0.90f, cy), sw, StrokeCap.Round)
            }
            "bjt" -> {
                drawCircle(tint.copy(alpha = 0.6f), radius = w * 0.34f, center = Offset(cx, cy), style = Stroke(sw * 0.7f))
                drawLine(tint, Offset(w * 0.10f, cy), Offset(w * 0.40f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.26f), Offset(w * 0.40f, h * 0.74f), sw * 1.2f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.38f), Offset(w * 0.74f, h * 0.16f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.62f), Offset(w * 0.74f, h * 0.84f), sw, StrokeCap.Round)
            }
            "mosfet" -> {
                drawLine(tint, Offset(w * 0.12f, h * 0.70f), Offset(w * 0.36f, h * 0.70f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.26f), Offset(w * 0.36f, h * 0.74f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.22f), Offset(w * 0.46f, h * 0.36f), sw * 1.1f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.43f), Offset(w * 0.46f, h * 0.57f), sw * 1.1f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.64f), Offset(w * 0.46f, h * 0.78f), sw * 1.1f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.29f), Offset(w * 0.78f, h * 0.29f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.29f), Offset(w * 0.78f, h * 0.12f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.71f), Offset(w * 0.78f, h * 0.71f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.78f, h * 0.88f), sw, StrokeCap.Round)
            }
            else -> { // ic
                drawRoundRect(
                    color = tint.copy(alpha = 0.18f),
                    topLeft = Offset(w * 0.26f, h * 0.18f),
                    size = Size(w * 0.48f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.26f, h * 0.18f),
                    size = Size(w * 0.48f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke,
                )
                listOf(0.30f, 0.50f, 0.70f).forEach { frac ->
                    drawLine(tint, Offset(w * 0.08f, h * frac), Offset(w * 0.26f, h * frac), sw, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.74f, h * frac), Offset(w * 0.92f, h * frac), sw, StrokeCap.Round)
                }
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.37f, h * 0.30f))
            }
        }
    }
}

/**
 * Dynamic axial resistor visual illustration supporting 4-, 5-, and 6-band codes.
 */
@Composable
fun ResistorDiagramCanvas(
    bandCount: Int,
    bands: List<ResistorBandColor>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(104.dp),
) {
    val bodyColor = if (bandCount == 4) ResistorBodyTan else ResistorBodyBlue
    val bodyHighlight = Color.White.copy(alpha = 0.24f)
    val bodyShadow = Color.Black.copy(alpha = 0.28f)
    val leadColor = Color(0xFFB8C7D9)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f

        // Axial metallic leads
        drawLine(
            color = leadColor,
            start = Offset(w * 0.04f, cy),
            end = Offset(w * 0.96f, cy),
            strokeWidth = 10.dp.toPx(),
            cap = StrokeCap.Round,
        )

        val bodyLeft = w * 0.16f
        val bodyRight = w * 0.84f
        val bodyW = bodyRight - bodyLeft
        val bodyH = h * 0.62f
        val bodyTop = cy - bodyH / 2f

        // Main cylindrical resistor body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(bodyHighlight, bodyColor, bodyColor, bodyShadow),
                startY = bodyTop,
                endY = bodyTop + bodyH,
            ),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
        )
        // Base solid fill tint so gradient stays vivid
        drawRoundRect(
            color = bodyColor.copy(alpha = 0.72f),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
        )
        // Top specular glint
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(bodyLeft + 18.dp.toPx(), bodyTop + 7.dp.toPx()),
            size = Size(bodyW - 36.dp.toPx(), 6.dp.toPx()),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )

        // Band positions along resistor body (wider gap before tolerance band)
        val positions: List<Float> = when (bandCount) {
            4 -> listOf(0.18f, 0.34f, 0.50f, 0.80f)
            5 -> listOf(0.14f, 0.27f, 0.40f, 0.54f, 0.81f)
            else -> listOf(0.12f, 0.24f, 0.36f, 0.48f, 0.66f, 0.84f)
        }
        val bandWidth = (bodyW * 0.068f).coerceIn(10.dp.toPx(), 20.dp.toPx())
        bands.take(positions.size).forEachIndexed { idx, band ->
            val bx = bodyLeft + bodyW * positions[idx] - bandWidth / 2f
            drawRect(
                color = band.color,
                topLeft = Offset(bx, bodyTop + 1.dp.toPx()),
                size = Size(bandWidth, bodyH - 2.dp.toPx()),
            )
            // Subtle band edge outline for dark bands on blue body
            drawRect(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(bx, bodyTop + 1.dp.toPx()),
                size = Size(bandWidth, bodyH - 2.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

/**
 * Interactive-style visual pinout diagram for DIP and TO-220 ICs.
 */
@Composable
fun IcPinoutDiagram(ic: IcRecord, modifier: Modifier = Modifier) {
    val isThreePin = ic.pins.size <= 4
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = LabBgDeep,
        border = BorderStroke(1.dp, LabOutline),
    ) {
        if (isThreePin) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(14.dp)
                        .background(Color(0xFF7D92AA), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
                )
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(64.dp)
                        .background(Color(0xFF1A2536), RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = ic.partNumber,
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan,
                    )
                }
                Row(
                    modifier = Modifier.width(180.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ic.pins.forEach { pin ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(22.dp)
                                    .background(Color(0xFFB8C7D9)),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("${pin.number}: ${pin.name}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }
                }
            }
        } else {
            val half = ic.pins.size / 2
            val leftPins = ic.pins.take(half)
            val rightPins = ic.pins.drop(half).reversed()
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.End,
                    ) {
                        leftPins.forEach { pin ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = pin.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LabSurfaceHigh,
                                ) {
                                    Text(
                                        text = "${pin.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .width(76.dp)
                            .height((half * 30).dp.coerceAtLeast(116.dp))
                            .background(Color(0xFF141E2E), RoundedCornerShape(10.dp))
                            .border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                    ) {
                        // Top notch indicator
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(width = 22.dp, height = 9.dp)
                                .background(LabBgDeep, RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)),
                        )
                        // Pin 1 dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 10.dp, top = 12.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan),
                        )
                        Text(
                            text = ic.partNumber,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        rightPins.forEach { pin ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LabSurfaceHigh,
                                ) {
                                    Text(
                                        text = "${pin.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = pin.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Top view • Cyan dot marks Pin 1",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun EmptyLabPlaceholder(
    title: String,
    message: String,
    iconTint: Color = ElectricCyan,
    icon: @Composable () -> Unit,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    GlassLabCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = LabSurfaceElevated.copy(alpha = 0.65f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            if (action != null) {
                Spacer(Modifier.height(4.dp))
                action()
            }
        }
    }
}

fun heightDp(value: Int): Dp = value.dp
