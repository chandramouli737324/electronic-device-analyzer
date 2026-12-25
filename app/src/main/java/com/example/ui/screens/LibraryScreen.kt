package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ComponentCatalog
import com.example.data.model.ComponentCategory
import com.example.data.model.ComponentEntry
import com.example.ui.components.CircuitSymbolCanvas
import com.example.ui.components.GlassLabCard
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    selectedCategory: ComponentCategory?,
    query: String,
    onCategorySelected: (ComponentCategory?) -> Unit,
    onQueryChange: (String) -> Unit,
) {
    var activeDetail by remember { mutableStateOf<ComponentEntry?>(null) }

    val filtered = remember(query, selectedCategory) {
        ComponentCatalog.search(query, selectedCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Component Library",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Verified educational guides across all 7 categories",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search parts, codes, examples…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricCyan) },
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
                    .testTag("library_search_input"),
            )
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text("All (${ComponentCatalog.all.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanContainer,
                        selectedLabelColor = ElectricCyan,
                    ),
                )
            }
            items(ComponentCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category.shortLabel) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanContainer,
                        selectedLabelColor = ElectricCyan,
                    ),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(filtered, key = { it.id }) { entry ->
                GlassLabCard(
                    onClick = { activeDetail = entry },
                    modifier = Modifier.testTag("library_item_${entry.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LabBgDeep,
                            border = BorderStroke(1.dp, LabOutline),
                        ) {
                            CircuitSymbolCanvas(
                                symbolKey = entry.symbolKey,
                                tint = ElectricCyan,
                                modifier = Modifier
                                    .size(58.dp)
                                    .padding(8.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.category.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                            )
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = entry.definition,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }
        }
    }

    if (activeDetail != null) {
        val item = activeDetail!!
        ModalBottomSheet(
            onDismissRequest = { activeDetail = null },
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LabBgDeep,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                    ) {
                        CircuitSymbolCanvas(
                            symbolKey = item.symbolKey,
                            tint = ElectricCyan,
                            modifier = Modifier
                                .size(68.dp)
                                .padding(10.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.category.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        Text(item.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StatusGreenContainer,
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Outlined.CheckCircle, null, tint = StatusGreen, modifier = Modifier.size(12.dp))
                                Text("Educational Reference", style = MaterialTheme.typography.labelSmall, color = StatusGreen)
                            }
                        }
                    }
                }

                DetailSection("Definition", item.definition)
                DetailSection("Working Principle", item.workingPrinciple)
                BulletSection("Key Characteristics", item.characteristics)
                BulletSection("Common Types", item.types)
                BulletSection("Applications", item.applications)
                BulletSection("Practical Examples", item.examples)
                BulletSection("Advantages", item.advantages)
                BulletSection("Limitations", item.limitations)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CyanContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.TipsAndUpdates, null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Benchtop Inspection Tip", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            Text(item.inspectionTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
        Spacer(Modifier.height(3.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun BulletSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
        items.forEach { text ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("•", color = ElectricCyan)
                Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
