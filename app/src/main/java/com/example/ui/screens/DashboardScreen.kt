package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LearningCatalog
import com.example.data.model.ComponentCategory
import com.example.data.model.LessonProgressRecord
import com.example.data.model.QuizResultRecord
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.ui.DataState
import com.example.ui.components.CircuitSymbolCanvas
import com.example.ui.components.EmptyLabPlaceholder
import com.example.ui.components.GlassLabCard
import com.example.ui.components.LocalLabImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    userEmail: String?,
    scansState: DataState<List<ScanRecord>>,
    quizState: DataState<List<QuizResultRecord>>,
    lessonState: DataState<List<LessonProgressRecord>>,
    screenProtectionEnabled: Boolean,
    appLockEnabled: Boolean,
    deviceLockConfigured: Boolean,
    onToggleScreenProtection: (Boolean) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCategory: (ComponentCategory) -> Unit,
    onSearchLibrary: (String) -> Unit,
    onOpenResistorCalc: () -> Unit,
    onOpenIcExplorer: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenTutor: () -> Unit,
    onSignOut: () -> Unit,
) {
    var searchText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }

    val scans = (scansState as? DataState.Success)?.data.orEmpty()
    val quizzes = (quizState as? DataState.Success)?.data.orEmpty()
    val completedLessons = (lessonState as? DataState.Success)?.data?.count { it.completed } ?: 0

    val categoryCounts = remember(scans) {
        scans.groupingBy { it.category }.eachCount()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricCyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircuitSymbolCanvas("ic", tint = ElectricCyan, modifier = Modifier.size(28.dp))
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("dashboard_menu_button"),
                    ) {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape,
                            color = LabSurfaceElevated,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (userEmail?.firstOrNull()?.uppercaseChar() ?: 'E').toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricCyan,
                                )
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = LabSurfaceElevated,
                    ) {
                        if (!userEmail.isNullOrBlank()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                onClick = { showMenu = false },
                                enabled = false,
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Security & App Lock") },
                            leadingIcon = { Icon(Icons.Outlined.Security, null, tint = StatusGreen) },
                            onClick = {
                                showMenu = false
                                showSecurityDialog = true
                            },
                        )
                        if (deviceLockConfigured) {
                            DropdownMenuItem(
                                text = { Text("Lock App Now") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = ElectricCyan) },
                                onClick = {
                                    showMenu = false
                                    onLockNow()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("About ElectroVision AI") },
                            leadingIcon = { Icon(Icons.Outlined.Info, null, tint = ElectricCyan) },
                            onClick = {
                                showMenu = false
                                showAboutDialog = true
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Sign out") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                showMenu = false
                                onSignOut()
                            },
                        )
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(LabSurfaceElevated)
                    .clickable(onClick = onOpenScanner)
                    .testTag("hero_scanner_card"),
            ) {
                LocalLabImage(
                    resId = R.drawable.img_lab_hero,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    LabBgDeep.copy(alpha = 0.96f),
                                    LabBgDeep.copy(alpha = 0.72f),
                                    Color.Transparent,
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.72f)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ElectricCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "LIVE VISION SCANNER",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "Identify physical parts in seconds",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Button(
                        onClick = onOpenScanner,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = LabBgDeep,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_scan_button"),
                    ) {
                        Icon(Icons.Outlined.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start Scan", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick Search Bar
        item {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Search NE555, resistor, MOSFET…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricCyan) },
                trailingIcon = {
                    if (searchText.isNotBlank()) {
                        TextButton(onClick = { onSearchLibrary(searchText.trim()) }) {
                            Text("Go", color = ElectricCyan)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = LabSurface,
                    unfocusedContainerColor = LabSurface,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = LabOutline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_search_input"),
            )
        }

        // Live Lab Statistics (Real Firestore Data Only)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = "Identified",
                    value = scans.size.toString(),
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "Lessons",
                    value = "$completedLessons/${LearningCatalog.lessons.size}",
                    accent = StatusGreen,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "Quizzes",
                    value = quizzes.size.toString(),
                    accent = StatusPurple,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Tool Access
        item {
            SectionHeader(title = "Lab Instruments", subtitle = "Precision calculators & verified references")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickToolCard("Resistor Calc", "4/5/6-band", Icons.Outlined.ColorLens, ElectricCyan, onOpenResistorCalc, Modifier.weight(1f))
                QuickToolCard("IC Explorer", "Pinouts", Icons.Outlined.Memory, CobaltBlue, onOpenIcExplorer, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickToolCard("Learn & Quiz", "6 lessons", Icons.Outlined.School, StatusGreen, onOpenLearn, Modifier.weight(1f))
                QuickToolCard("AI Tutor", "Live Q&A", Icons.Outlined.AutoAwesome, StatusPurple, onOpenTutor, Modifier.weight(1f))
            }
        }

        // 7 Component Categories
        item {
            SectionHeader(
                title = "7 Component Categories",
                subtitle = "Verified educational library & scan breakdown",
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                items(ComponentCategory.entries) { category ->
                    val count = categoryCounts[category.label] ?: 0
                    val symbolKey = when (category) {
                        ComponentCategory.RESISTORS -> "resistor"
                        ComponentCategory.CAPACITORS -> "capacitor"
                        ComponentCategory.INDUCTORS -> "inductor"
                        ComponentCategory.BJTS -> "bjt"
                        ComponentCategory.FETS -> "mosfet"
                        ComponentCategory.DIODES -> "diode"
                        ComponentCategory.ICS -> "ic"
                    }
                    GlassLabCard(
                        onClick = { onOpenCategory(category) },
                        modifier = Modifier
                            .width(148.dp)
                            .testTag("category_card_${category.name.lowercase()}"),
                        containerColor = LabSurfaceElevated.copy(alpha = 0.85f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            CircuitSymbolCanvas(symbolKey, tint = ElectricCyan, modifier = Modifier.size(40.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LabBgDeep,
                            ) {
                                Text(
                                    text = category.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = category.shortLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "$count scanned",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (count > 0) StatusGreen else TextMuted,
                        )
                    }
                }
            }
        }

        // Recent Identification History
        item {
            SectionHeader(
                title = "Recent Activity",
                subtitle = "Your cloud-synced component scans",
                trailing = {
                    if (scans.isNotEmpty()) {
                        TextButton(onClick = onOpenHistory) {
                            Text("View all", color = ElectricCyan)
                        }
                    }
                },
            )
        }

        if (scansState is DataState.Error) {
            item {
                GlassLabCard(borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)) {
                    Text(
                        text = scansState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        } else if (scans.isEmpty()) {
            item {
                EmptyLabPlaceholder(
                    title = "No scans recorded yet",
                    message = "Capture or upload a resistor, capacitor, diode, transistor, or IC photo to start building your lab log.",
                    icon = { Icon(Icons.Outlined.History, null, tint = ElectricCyan, modifier = Modifier.size(26.dp)) },
                    action = {
                        Button(
                            onClick = onOpenScanner,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = LabBgDeep),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Open AI Scanner")
                        }
                    },
                )
            }
        } else {
            items(scans.take(4), key = { it.id }) { scan ->
                GlassLabCard(onClick = onOpenHistory) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scan.componentName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = buildString {
                                    append(scan.category)
                                    if (scan.extractedValue.isNotBlank()) append(" • ${scan.extractedValue}")
                                    else if (scan.extractedMarkings.isNotBlank()) append(" • ${scan.extractedMarkings}")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(ScanStatus.safeParse(scan.status))
                    }
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = LabSurfaceElevated,
            title = { Text("ElectroVision AI", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Text(
                    "AI-Based Electronic Component Recognition, Analysis, and Interactive Learning Platform.\n\n" +
                        "ElectroVision AI separates visual classification, OCR-extracted markings, and verified educational catalog entries. Always confirm critical ratings with a multimeter and official manufacturer datasheets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = ElectricCyan)
                }
            },
        )
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            containerColor = LabSurfaceElevated,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.Security, null, tint = StatusGreen)
                    Text("Security Center", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Anyone can sign in with their own Google ID. Your scans, quiz results, and lesson progress stay strictly private to ${userEmail ?: "your signed-in account"}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusGreen,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Biometric / PIN Lock", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (deviceLockConfigured) "Re-lock after 30s in background"
                                else "Set a phone PIN/fingerprint in Android Settings",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (deviceLockConfigured) TextSecondary else StatusAmber,
                            )
                        }
                        Switch(
                            checked = appLockEnabled && deviceLockConfigured,
                            onCheckedChange = onToggleAppLock,
                            enabled = deviceLockConfigured,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Screenshot Protection", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Blocks screenshots & recents preview",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Switch(
                            checked = screenProtectionEnabled,
                            onCheckedChange = onToggleScreenProtection,
                        )
                    }
                    Text(
                        "Android Auto-Backup is disabled so private lab data cannot be copied via backups.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
            },
            confirmButton = {
                if (deviceLockConfigured) {
                    TextButton(onClick = {
                        showSecurityDialog = false
                        onLockNow()
                    }) {
                        Text("Lock Now", color = ElectricCyan)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showSecurityDialog = false }) {
                    Text("Done", color = ElectricCyan)
                }
            },
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    GlassLabCard(
        modifier = modifier,
        containerColor = LabSurface,
        borderColor = accent.copy(alpha = 0.30f),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassLabCard(
        onClick = onClick,
        modifier = modifier,
        containerColor = LabSurface,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
            }
        }
    }
}
