package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.ResistorCalculatorEngine
import com.example.ui.ScannerUiState
import com.example.ui.components.CircuitSymbolCanvas
import com.example.ui.components.GlassLabCard
import com.example.ui.components.LocalLabImage
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerificationChip
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberContainer
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    scannerState: ScannerUiState,
    onImageCaptured: (Bitmap) -> Unit,
    onIdentify: () -> Unit,
    onRetake: () -> Unit,
    onSaveToHistory: (String) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onOpenIcExplorer: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var useBackCamera by remember { mutableStateOf(true) }
    var notesInput by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            onMessage("Camera permission denied. You can still upload a component photo.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val bmp = decodeBitmapFromUri(context, uri)
            if (bmp != null) {
                notesInput = ""
                onImageCaptured(bmp)
            } else {
                onMessage("Could not read selected image.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "AI Component Scanner",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Live CameraX optical capture & marking analysis",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("scanner_upload_button"),
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Upload", color = ElectricCyan)
            }
        }

        when (scannerState) {
            is ScannerUiState.Ready -> {
                if (hasCameraPermission) {
                    CameraPreviewCard(
                        useBackCamera = useBackCamera,
                        onSwitchCamera = { useBackCamera = !useBackCamera },
                        onPhotoCaptured = { bmp ->
                            notesInput = ""
                            onImageCaptured(bmp)
                        },
                        onCameraError = { msg -> onMessage(msg) },
                    )
                } else {
                    GlassLabCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = ElectricCyan.copy(alpha = 0.35f),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            LocalLabImage(
                                resId = R.drawable.img_scanner_guide,
                                contentDescription = stringResource(R.string.cd_scanner_guide),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Camera Access Needed",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.camera_permission_rationale),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("grant_camera_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = LabBgDeep,
                                ),
                            ) {
                                Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Enable Camera")
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Pick Photo", color = ElectricCyan)
                            }
                        }
                    }
                }

                // Benchtop tips
                GlassLabCard(containerColor = LabSurface.copy(alpha = 0.85f)) {
                    Text(
                        text = "Capture Tips for Accurate OCR & Band Reading",
                        style = MaterialTheme.typography.titleSmall,
                        color = ElectricCyan,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• Place the component flat on a dark, matte surface.\n" +
                            "• Use bright, diffuse light to avoid shiny epoxy glare.\n" +
                            "• Frame resistor color bands or laser-etched IC markings clearly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            is ScannerUiState.Preview -> {
                GlassLabCard(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        bitmap = scannerState.bitmap.asImageBitmap(),
                        contentDescription = "Captured component preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onRetake,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Retake")
                        }
                        Button(
                            onClick = onIdentify,
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("capture_identify_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = LabBgDeep,
                            ),
                        ) {
                            Icon(Icons.Outlined.CenterFocusStrong, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Identify Component")
                        }
                    }
                }
            }

            is ScannerUiState.Analyzing -> {
                GlassLabCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ElectricCyan.copy(alpha = 0.5f),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp)),
                    ) {
                        Image(
                            bitmap = scannerState.bitmap.asImageBitmap(),
                            contentDescription = "Analyzing component",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(LabBgDeep.copy(alpha = 0.68f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(20.dp),
                            ) {
                                CircularProgressIndicator(color = ElectricCyan, strokeWidth = 3.dp)
                                Text(
                                    text = "Analyzing with ElectroVision AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricCyan,
                                )
                                Text(
                                    text = scannerState.stepText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            is ScannerUiState.Error -> {
                GlassLabCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = StatusRedContainer.copy(alpha = 0.4f),
                    borderColor = StatusRed.copy(alpha = 0.5f),
                ) {
                    if (scannerState.bitmap != null) {
                        Image(
                            bitmap = scannerState.bitmap.asImageBitmap(),
                            contentDescription = "Captured component",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    Text(
                        text = "Analysis Failed",
                        style = MaterialTheme.typography.titleMedium,
                        color = StatusRed,
                    )
                    Text(
                        text = scannerState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f)) {
                            Text("Retake")
                        }
                        if (scannerState.bitmap != null) {
                            Button(
                                onClick = onIdentify,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = LabBgDeep),
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            is ScannerUiState.Result -> {
                val analysis = scannerState.analysis
                val symbolKey = when (analysis.category.lowercase()) {
                    "resistors" -> "resistor"
                    "capacitors" -> "capacitor"
                    "inductors" -> "inductor"
                    "bjts" -> "bjt"
                    "fets" -> "mosfet"
                    "diodes" -> "diode"
                    "integrated circuits" -> "ic"
                    else -> "ic"
                }

                // Captured Image + Status Header
                GlassLabCard(borderColor = ElectricCyan.copy(alpha = 0.4f)) {
                    Image(
                        bitmap = scannerState.bitmap.asImageBitmap(),
                        contentDescription = "Identified component photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(analysis.status)
                        VerificationChip(analysis.verificationLevel)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LabBgDeep,
                            border = BorderStroke(1.dp, LabOutline),
                        ) {
                            CircuitSymbolCanvas(symbolKey, tint = ElectricCyan, modifier = Modifier.size(56.dp).padding(6.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = analysis.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                            )
                            Text(
                                text = analysis.componentName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // Extracted Readouts
                GlassLabCard {
                    Text("Extracted Data & Markings", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                    Spacer(Modifier.height(8.dp))
                    if (analysis.extractedValue.isNotBlank()) {
                        ReadoutRow("Estimated Value", analysis.extractedValue)
                    }
                    if (analysis.extractedMarkings.isNotBlank()) {
                        ReadoutRow("OCR Markings", analysis.extractedMarkings)
                    }
                    if (analysis.toleranceOrRating.isNotBlank()) {
                        ReadoutRow("Tolerance / Rating", analysis.toleranceOrRating)
                    }
                    if (analysis.colorBands.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Detected Color Bands", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            analysis.colorBands.forEach { bandName ->
                                val match = ResistorCalculatorEngine.allColors.firstOrNull {
                                    it.label.equals(bandName.trim(), ignoreCase = true)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = match?.color ?: LabSurfaceElevated,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                ) {
                                    Text(
                                        text = bandName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = match?.textColor ?: MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (analysis.extractedValue.isBlank() && analysis.extractedMarkings.isBlank() && analysis.colorBands.isEmpty()) {
                        Text(
                            text = "No markings or color bands could be read with confidence. Inspect physically in brighter light.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                // Technical Explanation
                GlassLabCard {
                    if (analysis.workingPrinciple.isNotBlank()) {
                        Text("Working Principle", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(analysis.workingPrinciple, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(10.dp))
                    }
                    if (analysis.applications.isNotBlank()) {
                        Text("Applications", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(analysis.applications, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(10.dp))
                    }
                    if (analysis.pinoutNotes.isNotBlank()) {
                        Text("Polarity & Pinout Notes", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(analysis.pinoutNotes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }

                // Honesty & Verification Notice
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusAmberContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Outlined.WarningAmber, null, tint = StatusAmber, modifier = Modifier.size(20.dp))
                        Text(
                            text = analysis.uncertaintyNotes.ifBlank { analysis.verificationLevel.detail },
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusAmber,
                        )
                    }
                }

                // Save Notes + Action Buttons
                GlassLabCard {
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it.take(500) },
                        label = { Text("Lab Notes (optional)") },
                        placeholder = { Text("e.g., Measured 9.94 kΩ on DMM", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = LabOutline,
                        ),
                    )
                    if (scannerState.saveError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(scannerState.saveError, style = MaterialTheme.typography.bodySmall, color = StatusRed)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onSaveToHistory(notesInput) },
                            enabled = !scannerState.isSaving && scannerState.savedScanId == null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_scan_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (scannerState.savedScanId != null) StatusGreen else ElectricCyan,
                                contentColor = LabBgDeep,
                            ),
                        ) {
                            Icon(
                                if (scannerState.savedScanId != null) Icons.Outlined.BookmarkAdded else Icons.Outlined.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when {
                                    scannerState.isSaving -> "Saving…"
                                    scannerState.savedScanId != null -> "Saved"
                                    else -> "Save Scan"
                                }
                            )
                        }
                        OutlinedButton(
                            onClick = onRetake,
                            modifier = Modifier.weight(0.75f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Scan New")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val ctx = "${analysis.componentName} (${analysis.category}) — Markings: ${analysis.extractedMarkings.ifBlank { "none" }}, Value: ${analysis.extractedValue.ifBlank { "unverified" }}"
                                onAskAiTutor(ctx)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask AI Tutor", color = ElectricCyan)
                        }
                        if (analysis.matchedIcPart != null) {
                            OutlinedButton(
                                onClick = { onOpenIcExplorer(analysis.matchedIcPart) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Outlined.Memory, null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("IC Pinout", color = ElectricCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadoutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CameraPreviewCard(
    useBackCamera: Boolean,
    onSwitchCamera: () -> Unit,
    onPhotoCaptured: (Bitmap) -> Unit,
    onCameraError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    DisposableEffect(useBackCamera, lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val preferredSelector = if (useBackCamera) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }
                val selector = when {
                    cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        onCameraError("No camera detected on this device. Use Upload Photo instead.")
                        return@Runnable
                    }
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            } catch (e: Exception) {
                Log.e("ScannerScreen", "Camera bind failed", e)
                onCameraError("Camera preview unavailable. Try uploading a photo instead.")
            }
        }
        providerFuture.addListener(listener, executor)
        onDispose {
            try {
                if (providerFuture.isDone) providerFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    GlassLabCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = ElectricCyan.copy(alpha = 0.4f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .background(LabBgDeep),
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )
            // Optical Scanner Reticle Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val boxSize = minOf(size.width, size.height) * 0.62f
                val left = (size.width - boxSize) / 2f
                val top = (size.height - boxSize) / 2f
                val corner = boxSize * 0.16f
                val sw = 3.dp.toPx()
                val c = ElectricCyan
                // Top-left
                drawLine(c, Offset(left, top), Offset(left + corner, top), sw)
                drawLine(c, Offset(left, top), Offset(left, top + corner), sw)
                // Top-right
                drawLine(c, Offset(left + boxSize - corner, top), Offset(left + boxSize, top), sw)
                drawLine(c, Offset(left + boxSize, top), Offset(left + boxSize, top + corner), sw)
                // Bottom-left
                drawLine(c, Offset(left, top + boxSize), Offset(left + corner, top + boxSize), sw)
                drawLine(c, Offset(left, top + boxSize - corner), Offset(left, top + boxSize), sw)
                // Bottom-right
                drawLine(c, Offset(left + boxSize - corner, top + boxSize), Offset(left + boxSize, top + boxSize), sw)
                drawLine(c, Offset(left + boxSize, top + boxSize - corner), Offset(left + boxSize, top + boxSize), sw)
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                shape = RoundedCornerShape(50),
                color = LabBgDeep.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = "Center component inside reticle",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            IconButton(
                onClick = onSwitchCamera,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(LabBgDeep.copy(alpha = 0.65f), CircleShape),
            ) {
                Icon(Icons.Outlined.Cameraswitch, contentDescription = "Switch camera", tint = ElectricCyan)
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = {
                imageCapture.takePicture(
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            val bmp = imageProxyToBitmap(image)
                            image.close()
                            if (bmp != null) {
                                onPhotoCaptured(bmp)
                            } else {
                                onCameraError("Failed to decode captured frame.")
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e("ScannerScreen", "Capture failed", exception)
                            onCameraError("Capture failed: ${exception.localizedMessage ?: "unknown error"}")
                        }
                    },
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("camera_shutter_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = LabBgDeep),
        ) {
            Icon(Icons.Outlined.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.capture_and_identify), style = MaterialTheme.typography.titleMedium)
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    return try {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val rotation = image.imageInfo.rotationDegrees
        if (rotation != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        } else {
            raw
        }
    } catch (_: Exception) {
        null
    }
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
    } catch (_: Exception) {
        null
    }
}
