package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.IcCatalog
import com.example.data.local.ResistorCalculatorEngine
import com.example.data.model.IcRecord
import com.example.data.model.ResistorBandColor
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.data.model.VerificationLevel
import com.example.ui.DataState
import com.example.ui.ResistorCalcState
import com.example.ui.components.EmptyLabPlaceholder
import com.example.ui.components.GlassLabCard
import com.example.ui.components.IcPinoutDiagram
import com.example.ui.components.ResistorDiagramCanvas
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerificationChip
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

enum class ToolsTab(val label: String) {
    RESISTOR("Resistor"),
    IC_EXPLORER("IC Explorer"),
    HISTORY("History"),
}

@Composable
fun ToolsScreen(
    activeTab: ToolsTab,
    onSelectTab: (ToolsTab) -> Unit,
    resistorState: ResistorCalcState,
    onBandCountChange: (Int) -> Unit,
    onBand1: (ResistorBandColor) -> Unit,
    onBand2: (ResistorBandColor) -> Unit,
    onBand3: (ResistorBandColor) -> Unit,
    onMultiplier: (ResistorBandColor) -> Unit,
    onTolerance: (ResistorBandColor) -> Unit,
    onTempCoeff: (ResistorBandColor) -> Unit,
    icQuery: String,
    onIcQueryChange: (String) -> Unit,
    scansState: DataState<List<ScanRecord>>,
    onUpdateNotes: (String, String) -> Unit,
    onDeleteScan: (String) -> Unit,
    onOpenScanner: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Text(
                text = "Lab Instruments",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Color decoder, IC pinouts & cloud scan history",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Spacer(Modifier.height(10.dp))
        PrimaryTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = LabBgDeep,
            contentColor = ElectricCyan,
        ) {
            ToolsTab.entries.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("tools_tab_${tab.name.lowercase()}"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            val icon = when (tab) {
                                ToolsTab.RESISTOR -> Icons.Outlined.ColorLens
                                ToolsTab.IC_EXPLORER -> Icons.Outlined.Memory
                                ToolsTab.HISTORY -> Icons.Outlined.History
                            }
                            Icon(icon, null, modifier = Modifier.size(16.dp))
                            Text(tab.label, maxLines = 1)
                        }
                    },
                )
            }
        }

        when (activeTab) {
            ToolsTab.RESISTOR -> ResistorCalculatorTab(
                state = resistorState,
                onBandCountChange = onBandCountChange,
                onBand1 = onBand1,
                onBand2 = onBand2,
                onBand3 = onBand3,
                onMultiplier = onMultiplier,
                onTolerance = onTolerance,
                onTempCoeff = onTempCoeff,
            )
            ToolsTab.IC_EXPLORER -> IcExplorerTab(
                query = icQuery,
                onQueryChange = onIcQueryChange,
            )
            ToolsTab.HISTORY -> HistoryTab(
                scansState = scansState,
                onUpdateNotes = onUpdateNotes,
                onDeleteScan = onDeleteScan,
                onOpenScanner = onOpenScanner,
            )
        }
    }
}

@Composable
private fun ResistorCalculatorTab(
    state: ResistorCalcState,
    onBandCountChange: (Int) -> Unit,
    onBand1: (ResistorBandColor) -> Unit,
    onBand2: (ResistorBandColor) -> Unit,
    onBand3: (ResistorBandColor) -> Unit,
    onMultiplier: (ResistorBandColor) -> Unit,
    onTolerance: (ResistorBandColor) -> Unit,
    onTempCoeff: (ResistorBandColor) -> Unit,
) {
    val calc = state.result
    val bandsList = remember(state) {
        buildList {
            add(state.band1)
            add(state.band2)
            if (state.bandCount >= 5) add(state.band3)
            add(state.multiplier)
            add(state.tolerance)
            if (state.bandCount == 6) add(state.tempCoeff)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Band Count Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(4, 5, 6).forEach { count ->
                FilterChip(
                    selected = state.bandCount == count,
                    onClick = { onBandCountChange(count) },
                    label = { Text("$count-Band") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("band_count_$count"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanContainer,
                        selectedLabelColor = ElectricCyan,
                    ),
                )
            }
        }

        // Dynamic Axial Resistor + Readout Card
        GlassLabCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
            ResistorDiagramCanvas(bandCount = state.bandCount, bands = bandsList)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text("CALCULATED RESISTANCE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = calc.formattedValue,
                        style = MaterialTheme.typography.displayLarge,
                        color = ElectricCyan,
                        modifier = Modifier.testTag("resistor_value_output"),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyanContainer,
                    ) {
                        Text(
                            text = calc.tolerance,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    if (calc.tempCoeff != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = calc.tempCoeff,
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusAmber,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Valid range: ${calc.rangeText}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        // Band Pickers
        BandSelectorCard("Band 1 — 1st Digit", ResistorCalculatorEngine.firstDigitColors, state.band1, onBand1)
        BandSelectorCard("Band 2 — 2nd Digit", ResistorCalculatorEngine.digitColors, state.band2, onBand2)
        if (state.bandCount >= 5) {
            BandSelectorCard("Band 3 — 3rd Digit", ResistorCalculatorEngine.digitColors, state.band3, onBand3)
        }
        BandSelectorCard("Multiplier Band", ResistorCalculatorEngine.multiplierColors, state.multiplier, onMultiplier)
        BandSelectorCard("Tolerance Band", ResistorCalculatorEngine.toleranceColors, state.tolerance, onTolerance)
        if (state.bandCount == 6) {
            BandSelectorCard("Temp. Coefficient (ppm/K)", ResistorCalculatorEngine.tempCoeffColors, state.tempCoeff, onTempCoeff)
        }

        // Step-by-step explanation
        GlassLabCard {
            Text("Step-by-Step Calculation", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
            Spacer(Modifier.height(6.dp))
            calc.steps.forEach { step ->
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun BandSelectorCard(
    title: String,
    options: List<ResistorBandColor>,
    selected: ResistorBandColor,
    onSelect: (ResistorBandColor) -> Unit,
) {
    GlassLabCard(containerColor = LabSurface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(selected.label, style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options, key = { it.id }) { colorItem ->
                val isSelected = colorItem.id == selected.id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = 56.dp, height = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorItem.color)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) ElectricCyan else Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelect(colorItem) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = colorItem.label.take(3).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorItem.textColor,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IcExplorerTab(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    var selectedIc by remember { mutableStateOf<IcRecord?>(null) }
    val results = remember(query) { IcCatalog.search(query) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search IC part # (e.g. NE555, LM358, 7805)…", color = TextMuted) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = ElectricCyan) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = LabSurface,
                unfocusedContainerColor = LabSurface,
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = LabOutline,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("ic_search_input"),
        )
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(results, key = { it.partNumber }) { ic ->
                GlassLabCard(
                    onClick = { selectedIc = ic },
                    modifier = Modifier.testTag("ic_item_${ic.partNumber}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ic.partNumber, style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                            Text(ic.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text("${ic.family} • ${ic.packageType} • ${ic.pins.size} pins", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = LabBgDeep,
                            border = BorderStroke(1.dp, LabOutline),
                        ) {
                            Text(
                                text = "Pinout",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedIc != null) {
        val ic = selectedIc!!
        ModalBottomSheet(
            onDismissRequest = { selectedIc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = LabSurfaceElevated,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(ic.partNumber, style = MaterialTheme.typography.headlineLarge, color = ElectricCyan)
                Text(ic.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "${ic.manufacturer} • ${ic.family}\nPackage: ${ic.packageType} • Supply: ${ic.supplyVoltage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Text(ic.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

                Text("Pin Configuration Diagram", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                IcPinoutDiagram(ic)

                Text("Pin Functions", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                ic.pins.forEach { pin ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LabBgDeep,
                            modifier = Modifier.width(34.dp),
                        ) {
                            Text(
                                text = "${pin.number}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp),
                            )
                        }
                        Text(
                            text = pin.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(74.dp),
                        )
                        Text(
                            text = pin.function,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text("Applications", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                Text(ic.applications.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                Text("Related ICs: ${ic.relatedIcs.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LabBgDeep,
                    border = BorderStroke(1.dp, LabOutline),
                ) {
                    Text(
                        text = ic.datasheetNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusAmber,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun HistoryTab(
    scansState: DataState<List<ScanRecord>>,
    onUpdateNotes: (String, String) -> Unit,
    onDeleteScan: (String) -> Unit,
    onOpenScanner: () -> Unit,
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var editingScan by remember { mutableStateOf<ScanRecord?>(null) }
    var editNotesText by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf<ScanRecord?>(null) }
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    val allScans = (scansState as? DataState.Success)?.data.orEmpty()
    val filtered = remember(allScans, search) {
        if (search.isBlank()) allScans
        else {
            val q = search.trim().lowercase()
            allScans.filter {
                it.componentName.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.extractedMarkings.lowercase().contains(q) ||
                    it.notes.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter scan history…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = ElectricCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = LabSurface,
                    unfocusedContainerColor = LabSurface,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = LabOutline,
                ),
                modifier = Modifier.weight(1f),
            )
            if (allScans.isNotEmpty()) {
                IconButton(
                    onClick = {
                        val report = buildString {
                            appendLine("ElectroVision AI — Identification Report")
                            appendLine("Total saved scans: ${allScans.size}")
                            appendLine("--------------------------------")
                            allScans.forEach { s ->
                                appendLine("• ${s.componentName} [${s.category}]")
                                if (s.extractedValue.isNotBlank()) appendLine("  Value: ${s.extractedValue}")
                                if (s.extractedMarkings.isNotBlank()) appendLine("  Markings: ${s.extractedMarkings}")
                                if (s.colorBands.isNotBlank()) appendLine("  Bands: ${s.colorBands}")
                                appendLine("  Status: ${s.status} (${s.verificationLevel})")
                                if (s.notes.isNotBlank()) appendLine("  Notes: ${s.notes}")
                            }
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "ElectroVision AI Lab Report")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Export Identification Report"))
                    },
                    modifier = Modifier.testTag("export_history_button"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = "Export report", tint = ElectricCyan)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (scansState) {
            is DataState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading scan history…", color = TextSecondary)
                }
            }
            is DataState.Error -> {
                Box(modifier = Modifier.padding(16.dp)) {
                    GlassLabCard(borderColor = StatusRed.copy(alpha = 0.5f)) {
                        Text(scansState.message, color = StatusRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is DataState.Success -> {
                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyLabPlaceholder(
                            title = if (allScans.isEmpty()) "History is empty" else "No matching scans",
                            message = "Scan and save electronic components to keep a searchable cloud lab log.",
                            icon = { Icon(Icons.Outlined.History, null, tint = ElectricCyan) },
                            action = {
                                TextButton(onClick = onOpenScanner) {
                                    Text("Open AI Scanner", color = ElectricCyan)
                                }
                            },
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filtered, key = { it.id }) { scan ->
                            GlassLabCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(scan.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                    Text(
                                        text = scan.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(scan.componentName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                if (scan.extractedValue.isNotBlank() || scan.extractedMarkings.isNotBlank()) {
                                    Text(
                                        text = listOf(scan.extractedValue, scan.extractedMarkings)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusGreen,
                                    )
                                }
                                if (scan.colorBands.isNotBlank()) {
                                    Text("Bands: ${scan.colorBands}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (scan.notes.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Notes: ${scan.notes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(ScanStatus.safeParse(scan.status))
                                        VerificationChip(VerificationLevel.safeParse(scan.verificationLevel))
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingScan = scan
                                            editNotesText = scan.notes
                                        }) {
                                            Icon(Icons.Outlined.EditNote, contentDescription = "Edit notes", tint = ElectricCyan)
                                        }
                                        IconButton(onClick = { confirmDelete = scan }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete scan", tint = StatusRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingScan != null) {
        AlertDialog(
            onDismissRequest = { editingScan = null },
            containerColor = LabSurfaceElevated,
            title = { Text("Update Lab Notes") },
            text = {
                OutlinedTextField(
                    value = editNotesText,
                    onValueChange = { editNotesText = it.take(500) },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateNotes(editingScan!!.id, editNotesText)
                    editingScan = null
                }) {
                    Text("Save", color = ElectricCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingScan = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (confirmDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            containerColor = LabSurfaceElevated,
            title = { Text("Delete Scan Record?") },
            text = { Text("Remove \"${confirmDelete!!.componentName}\" from your identification history?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteScan(confirmDelete!!.id)
                    confirmDelete = null
                }) {
                    Text("Delete", color = StatusRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}
