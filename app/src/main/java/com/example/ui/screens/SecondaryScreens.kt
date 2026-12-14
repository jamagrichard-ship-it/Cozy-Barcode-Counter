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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExportLog
import com.example.data.SignatureCodec
import com.example.data.StockItem
import com.example.data.UiState
import com.example.data.UserPreferences
import com.example.export.ReportExporter
import com.example.ui.components.CozyCard
import com.example.ui.components.KawaiiHeadphoneCat
import com.example.ui.components.KawaiiRainbowClipboardCat
import com.example.ui.components.KawaiiSpreadsheetIcon
import com.example.ui.components.SignatureStrokesCanvas
import com.example.ui.theme.AlertCoralBg
import com.example.ui.theme.AlertCoralText
import com.example.ui.theme.MutedCocoaText
import com.example.ui.theme.PastelLilac
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPink
import com.example.ui.theme.SoftCreamBorder
import com.example.ui.theme.SoftCreamContainer
import com.example.ui.theme.WarmBrownInk
import com.example.ui.theme.WarmCardWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "Just now"
    return SimpleDateFormat("MMM dd, h:mm a", Locale.US).format(Date(millis))
}

@Composable
fun StockListScreen(
    itemsState: UiState<List<StockItem>>,
    filteredItems: List<StockItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAdjustQuantity: (StockItem, Long) -> Unit,
    onEditItem: (StockItem) -> Unit,
    onDeleteItem: (StockItem) -> Unit,
    onGoToScan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Stock List",
            style = MaterialTheme.typography.displaySmall,
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search name, barcode, or remarks...") },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedCocoaText)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = WarmBrownInk)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WarmCardWhite,
                unfocusedContainerColor = WarmCardWhite,
                focusedBorderColor = WarmBrownInk,
                unfocusedBorderColor = SoftCreamBorder,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stock_search_input"),
        )

        when (itemsState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = WarmBrownInk)
                }
            }

            is UiState.Error -> {
                CozyCard(containerColor = AlertCoralBg, borderColor = AlertCoralText) {
                    Text(
                        text = itemsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlertCoralText,
                    )
                }
            }

            is UiState.Success -> {
                if (filteredItems.isEmpty()) {
                    CozyCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KawaiiHeadphoneCat(modifier = Modifier.size(64.dp))
                            Text(
                                text = if (searchQuery.isBlank()) "Your stock shelf is empty!" else "No matching stock items",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    "Scan a barcode or tap Add to Stock Count on the Scan tab to save your first item."
                                } else {
                                    "Try another barcode, product name, or shelf remark."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                            if (searchQuery.isBlank()) {
                                Button(
                                    onClick = onGoToScan,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PastelPeach,
                                        contentColor = WarmBrownInk,
                                    ),
                                    border = BorderStroke(1.5.dp, WarmBrownInk),
                                ) {
                                    Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Go to Scan")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        items(filteredItems, key = { it.barcode }) { item ->
                            val decodedStrokes = remember(item.signatureStrokes) {
                                SignatureCodec.decodeFromString(item.signatureStrokes)
                            }
                            val displayTime = formatTimestamp(
                                item.updatedAtMillis.takeIf { it > 0L } ?: item.createdAtMillis
                            )
                            CozyCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.itemName,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "Barcode: ${item.barcode}",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { onEditItem(item) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Edit ${item.itemName}",
                                                    tint = WarmBrownInk,
                                                )
                                            }
                                            IconButton(onClick = { onDeleteItem(item) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete ${item.itemName}",
                                                    tint = AlertCoralText,
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (item.remarks.isNotBlank() && item.remarks != item.barcode) {
                                                    "Remarks: ${item.remarks}"
                                                } else {
                                                    "Remarks: ${item.exportRemarks()}"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedCocoaText,
                                            )
                                            if (item.scannedBy.isNotBlank()) {
                                                Text(
                                                    text = "By: ${item.scannedBy} • $displayTime",
                                                    fontSize = 11.sp,
                                                    color = MutedCocoaText,
                                                )
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = SoftCreamContainer,
                                                border = BorderStroke(1.2.dp, SoftCreamBorder),
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clickable { onAdjustQuantity(item, -1L) },
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Text(
                                                text = item.quantity.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.width(34.dp),
                                                textAlign = TextAlign.Center,
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = PastelMint,
                                                border = BorderStroke(1.2.dp, SoftCreamBorder),
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clickable { onAdjustQuantity(item, 1L) },
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }

                                    if (decodedStrokes.isNotEmpty()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text("Sig:", style = MaterialTheme.typography.labelSmall)
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = SoftCreamContainer,
                                                border = BorderStroke(1.dp, SoftCreamBorder),
                                                modifier = Modifier
                                                    .width(120.dp)
                                                    .height(28.dp),
                                            ) {
                                                SignatureStrokesCanvas(
                                                    strokes = decodedStrokes,
                                                    strokeWidthDp = 1.8f,
                                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                                )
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
    }
}

@Composable
fun HistoryScreen(
    exportLogsState: UiState<List<ExportLog>>,
    stockItemsState: UiState<List<StockItem>>,
    onEditItem: (StockItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val logs = (exportLogsState as? UiState.Success)?.data ?: emptyList()
    val items = (stockItemsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            Text("History", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Recent exports and counted stock timeline",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        item {
            Text("Exported Reports", style = MaterialTheme.typography.titleLarge)
        }

        if (exportLogsState is UiState.Loading) {
            item { CircularProgressIndicator(color = WarmBrownInk) }
        } else if (logs.isEmpty()) {
            item {
                CozyCard(containerColor = SoftCreamContainer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = MutedCocoaText)
                        Text(
                            text = "No PDF or Excel reports exported yet.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                val isPdf = log.format == "PDF"
                CozyCard(containerColor = WarmCardWhite) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(if (isPdf) PastelPink else PastelMint, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isPdf) Icons.Rounded.Description else Icons.Rounded.TableChart,
                                contentDescription = log.format,
                                tint = WarmBrownInk,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${log.format} • ${log.itemCount} items (${log.totalUnits} units)",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "${log.fileName} • ${formatTimestamp(log.createdAtMillis)}",
                                fontSize = 11.sp,
                                color = MutedCocoaText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("Recent Count Activity", style = MaterialTheme.typography.titleLarge)
        }

        if (items.isEmpty()) {
            item {
                CozyCard(containerColor = SoftCreamContainer) {
                    Text(
                        text = "Scanned and saved items will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        } else {
            items(items.take(25), key = { "hist_${it.barcode}" }) { item ->
                val displayTime = formatTimestamp(
                    item.updatedAtMillis.takeIf { it > 0L } ?: item.createdAtMillis
                )
                CozyCard(
                    modifier = Modifier.clickable { onEditItem(item) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.itemName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${item.barcode} • $displayTime",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PastelPeach,
                            border = BorderStroke(1.dp, SoftCreamBorder),
                        ) {
                            Text(
                                text = "Qty ${item.quantity}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportScreen(
    items: List<StockItem>,
    preferences: UserPreferences,
    isExporting: Boolean,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalUnits = items.sumOf { it.quantity }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Export Stock Report", style = MaterialTheme.typography.displaySmall)

        CozyCard(containerColor = PastelPeach.copy(alpha = 0.45f)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = preferences.reportTitle,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Date: ${ReportExporter.formattedDate()}  •  ${items.size} Rows  •  $totalUnits Total Units",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmBrownInk,
                )
            }
        }

        // Export Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PastelPink,
                border = BorderStroke(2.dp, WarmBrownInk),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isExporting, onClick = onExportPdf)
                    .testTag("export_tab_pdf_button"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KawaiiRainbowClipboardCat(modifier = Modifier.size(width = 80.dp, height = 56.dp))
                    Text("Export PDF", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Cute Design, Title, Date, Signatures & 3 Columns",
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = MutedCocoaText,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PastelMint,
                border = BorderStroke(2.dp, WarmBrownInk),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isExporting, onClick = onExportExcel)
                    .testTag("export_tab_excel_button"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KawaiiSpreadsheetIcon(modifier = Modifier.size(56.dp))
                    Text("Export Excel", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Plain 3-Column Table\n(Title, Date, Barcode, Remarks, Qty)",
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = MutedCocoaText,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        // Live 3-Column Table Preview
        CozyCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "3-Column Table Preview",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Empty Remarks automatically default to Barcode in exports.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PastelLilac, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                ) {
                    Text("Barcode / GTIN", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.1f))
                    Text("Remarks", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.1f))
                    Text("Qty", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.5f), textAlign = TextAlign.End)
                }

                if (items.isEmpty()) {
                    Text(
                        text = "No stock items yet — add items on the Scan tab.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.barcode,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmBrownInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.1f),
                            )
                            Text(
                                text = item.exportRemarks(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedCocoaText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.1f),
                            )
                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(0.5f),
                                textAlign = TextAlign.End,
                            )
                        }
                        HorizontalDivider(color = SoftCreamContainer)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onPlayTestMeow: () -> Unit,
    onSavePreferences: (Boolean, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var soundEnabled by remember(preferences.soundEnabled) { mutableStateOf(preferences.soundEnabled) }
    var scannedBy by remember(preferences.defaultScannedBy) { mutableStateOf(preferences.defaultScannedBy) }
    var reportTitle by remember(preferences.reportTitle) { mutableStateOf(preferences.reportTitle) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.displaySmall)

        CozyCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Scan Sound: Cat Meow", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Play cute meow sound when a barcode is detected",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            if (it) onPlayTestMeow()
                            onSavePreferences(it, scannedBy, reportTitle)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WarmCardWhite,
                            checkedTrackColor = PastelMintAccent,
                        ),
                    )
                }

                OutlinedButton(
                    onClick = onPlayTestMeow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SoftCreamBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = WarmBrownInk)
                    Spacer(Modifier.width(8.dp))
                    Text("Test Cat Meow Sound ♪", color = WarmBrownInk)
                }

                HorizontalDivider(color = SoftCreamContainer)

                OutlinedTextField(
                    value = scannedBy,
                    onValueChange = { scannedBy = it.take(80) },
                    label = { Text("Default Scanned By") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmBrownInk,
                        unfocusedBorderColor = SoftCreamBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = reportTitle,
                    onValueChange = { reportTitle = it.take(120) },
                    label = { Text("Default Report Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmBrownInk,
                        unfocusedBorderColor = SoftCreamBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = { onSavePreferences(soundEnabled, scannedBy, reportTitle) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PastelMint,
                        contentColor = WarmBrownInk,
                    ),
                    border = BorderStroke(1.5.dp, WarmBrownInk),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Preferences", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        CozyCard(containerColor = SoftCreamContainer) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(PastelPeach, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = WarmBrownInk,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Local Device Storage", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Instant offline access with no sign-up required. Your scanned items, personnel name, and handwritten signature stay saved privately on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedCocoaText,
                    )
                }
            }
        }
    }
}
