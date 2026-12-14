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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CozyProductLookup
import com.example.data.StockItem
import com.example.data.UserPreferences
import com.example.export.ReportExporter
import com.example.ui.ScanDraftState
import com.example.ui.components.BarcodeScannerViewport
import com.example.ui.components.CameraPermissionBadge
import com.example.ui.components.CozyCard
import com.example.ui.components.CozyHeaderBanner
import com.example.ui.components.KawaiiRainbowClipboardCat
import com.example.ui.components.KawaiiSpreadsheetIcon
import com.example.ui.components.SignaturePadDialog
import com.example.ui.components.SignaturePreviewBox
import com.example.ui.theme.MutedCocoaText
import com.example.ui.theme.PastelButter
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPink
import com.example.ui.theme.SoftCreamBorder
import com.example.ui.theme.SoftCreamContainer
import com.example.ui.theme.WarmBrownInk
import com.example.ui.theme.WarmCardWhite

@Composable
fun ScanScreen(
    draft: ScanDraftState,
    preferences: UserPreferences,
    items: List<StockItem>,
    hasCameraPermission: Boolean,
    isExporting: Boolean,
    onRequestCameraPermission: () -> Unit,
    onBarcodeScanned: (String) -> Unit,
    onQuickDemoScan: (String) -> Unit,
    onManualEntry: (String, String) -> Unit,
    onToggleSound: () -> Unit,
    onToggleFlash: () -> Unit,
    onItemNameChange: (String) -> Unit,
    onBarcodeChange: (String) -> Unit,
    onAdjustQuantity: (Long) -> Unit,
    onQuantityInputChange: (String) -> Unit,
    onRemarksChange: (String) -> Unit,
    onScannedByChange: (String) -> Unit,
    onSignatureSaved: (List<List<Offset>>, String) -> Unit,
    onClearSignature: () -> Unit,
    onSaveItem: () -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSignatureDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var demoIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CozyHeaderBanner()

        CameraPermissionBadge(
            granted = hasCameraPermission,
            onClick = onRequestCameraPermission,
        )

        // Scanning Viewport Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Scan Barcode / GTIN",
                style = MaterialTheme.typography.titleLarge,
            )

            BarcodeScannerViewport(
                hasCameraPermission = hasCameraPermission,
                flashEnabled = draft.flashEnabled,
                soundEnabled = preferences.soundEnabled,
                lastScannedBarcode = draft.barcode,
                onRequestPermission = onRequestCameraPermission,
                onBarcodeScanned = onBarcodeScanned,
                onQuickDemoScan = {
                    val samples = CozyProductLookup.quickTestBarcodes
                    val (code, _) = samples[demoIndex % samples.size]
                    demoIndex++
                    onQuickDemoScan(code)
                },
            )

            // Sound, Flash & Manual Entry Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (preferences.soundEnabled) PastelPeach else SoftCreamContainer,
                    border = BorderStroke(1.3.dp, SoftCreamBorder),
                    modifier = Modifier
                        .weight(1.35f)
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleSound)
                        .testTag("sound_toggle_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (preferences.soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = "Toggle cat meow scan sound",
                            tint = WarmBrownInk,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (preferences.soundEnabled) "Scan Sound: Meow (On)" else "Scan Sound: Muted",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrownInk,
                            maxLines = 1,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (draft.flashEnabled) PastelButter else WarmCardWhite,
                    border = BorderStroke(1.3.dp, SoftCreamBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleFlash)
                        .testTag("flash_toggle_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Toggle camera flash",
                            tint = WarmBrownInk,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Flash",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrownInk,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmCardWhite,
                    border = BorderStroke(1.3.dp, SoftCreamBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showManualDialog = true }
                        .testTag("manual_entry_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = "Enter barcode manually",
                            tint = WarmBrownInk,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Manual",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrownInk,
                        )
                    }
                }
            }
        }

        // Scan Input & Metadata Card
        CozyCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetadataRow(label = "• Scanned Item:") {
                    CozyInlineField(
                        value = draft.itemName,
                        onValueChange = onItemNameChange,
                        placeholder = "Product name",
                        modifier = Modifier.testTag("item_name_input"),
                    )
                }

                MetadataRow(label = "• Barcode:") {
                    CozyInlineField(
                        value = draft.barcode,
                        onValueChange = onBarcodeChange,
                        placeholder = "Scan or type GTIN",
                        modifier = Modifier.testTag("barcode_input"),
                    )
                }

                MetadataRow(label = "• Quantity:") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftCreamContainer,
                            border = BorderStroke(1.2.dp, SoftCreamBorder),
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { onAdjustQuantity(-1L) }
                                .testTag("qty_minus_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = WarmBrownInk,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WarmCardWhite,
                            border = BorderStroke(1.4.dp, SoftCreamBorder),
                            modifier = Modifier
                                .width(72.dp)
                                .height(40.dp)
                                .testTag("qty_direct_input"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                BasicTextField(
                                    value = draft.quantityInput,
                                    onValueChange = onQuantityInputChange,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        color = WarmBrownInk,
                                        textAlign = TextAlign.Center,
                                    ),
                                    cursorBrush = SolidColor(WarmBrownInk),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftCreamContainer,
                            border = BorderStroke(1.2.dp, SoftCreamBorder),
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { onAdjustQuantity(1L) }
                                .testTag("qty_plus_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase quantity",
                                    tint = WarmBrownInk,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                MetadataRow(label = "• Remarks:") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CozyInlineField(
                            value = draft.remarks,
                            onValueChange = onRemarksChange,
                            placeholder = "Optional (defaults to Barcode)",
                            modifier = Modifier.testTag("remarks_input"),
                        )
                        Text(
                            text = "(Defaults to Barcode if empty)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedCocoaText,
                        )
                    }
                }

                MetadataRow(label = "• Scanned By:") {
                    CozyInlineField(
                        value = draft.scannedBy,
                        onValueChange = onScannedByChange,
                        placeholder = "Full name",
                        modifier = Modifier.testTag("scanned_by_input"),
                    )
                }

                MetadataRow(label = "• Signature:") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SignaturePreviewBox(
                                strokes = draft.signatureStrokes,
                                signatureName = draft.signatureName,
                                onClick = { showSignatureDialog = true },
                            )
                        }
                        if (draft.signatureStrokes.isNotEmpty()) {
                            IconButton(
                                onClick = onClearSignature,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("clear_signature_inline_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear signature",
                                    tint = MutedCocoaText,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Button(
                    onClick = onSaveItem,
                    enabled = !draft.isSaving,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PastelPeach,
                        contentColor = WarmBrownInk,
                    ),
                    border = BorderStroke(1.8.dp, WarmBrownInk),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_stock_item_button"),
                ) {
                    if (draft.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = WarmBrownInk,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Saving...", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = WarmBrownInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (draft.originalBarcode != null) "Save / Update Stock Item" else "Add to Stock Count",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Export Stock Report Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Export Stock Report",
                style = MaterialTheme.typography.titleLarge,
            )

            CozyCard(containerColor = WarmCardWhite) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Title: ${preferences.reportTitle}  |  Date: ${ReportExporter.formattedDate()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmBrownInk,
                        textAlign = TextAlign.Center,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ColumnHeaderChip("Barcode", Modifier.weight(1f))
                        ColumnHeaderChip("Remarks", Modifier.weight(1.1f))
                        ColumnHeaderChip("Quantity", Modifier.weight(0.8f))
                    }

                    Text(
                        text = "If Remarks is empty, defaults to Barcode",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedCocoaText,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PastelPink,
                    border = BorderStroke(1.8.dp, WarmBrownInk),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !isExporting, onClick = onExportPdf)
                        .testTag("export_pdf_button"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        KawaiiRainbowClipboardCat(modifier = Modifier.size(width = 76.dp, height = 52.dp))
                        Text(
                            text = "Export PDF",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmBrownInk,
                        )
                        Text(
                            text = "Cute Design & Features\n(Title, Date, Signatures & 3 Columns)",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = MutedCocoaText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PastelMint,
                    border = BorderStroke(1.8.dp, WarmBrownInk),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !isExporting, onClick = onExportExcel)
                        .testTag("export_excel_button"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        KawaiiSpreadsheetIcon(modifier = Modifier.size(width = 52.dp, height = 52.dp))
                        Text(
                            text = "Export Excel",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmBrownInk,
                        )
                        Text(
                            text = "Plain 3-Column Table\n(Title, Date, Barcode, Remarks, Qty)",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = MutedCocoaText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            if (items.isEmpty()) {
                Text(
                    text = "Tip: Scan a barcode, tap Sample Scan, or tap Add to Stock Count to populate your report.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedCocoaText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(4.dp))
    }

    if (showSignatureDialog) {
        SignaturePadDialog(
            initialStrokes = draft.signatureStrokes,
            initialName = draft.signatureName.ifBlank { draft.scannedBy },
            onDismiss = { showSignatureDialog = false },
            onSave = { strokes, name ->
                onSignatureSaved(strokes, name)
                showSignatureDialog = false
            },
        )
    }

    if (showManualDialog) {
        ManualBarcodeDialog(
            initialBarcode = draft.barcode,
            initialName = draft.itemName,
            onDismiss = { showManualDialog = false },
            onConfirm = { code, name ->
                onManualEntry(code, name)
                showManualDialog = false
            },
        )
    }
}

@Composable
private fun MetadataRow(
    label: String,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = WarmBrownInk,
            modifier = Modifier.width(114.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun CozyInlineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = WarmCardWhite,
        border = BorderStroke(1.3.dp, SoftCreamBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedCocoaText,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = WarmBrownInk,
                    fontWeight = FontWeight.SemiBold,
                ),
                cursorBrush = SolidColor(WarmBrownInk),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ColumnHeaderChip(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(SoftCreamContainer, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = WarmBrownInk,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun ManualBarcodeDialog(
    initialBarcode: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var barcode by remember { mutableStateOf(initialBarcode) }
    var name by remember { mutableStateOf(initialName) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = WarmCardWhite,
            border = BorderStroke(2.dp, WarmBrownInk),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Enter Barcode / GTIN", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it.take(128) },
                    label = { Text("Barcode / GTIN") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmBrownInk,
                        unfocusedBorderColor = SoftCreamBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(120) },
                    label = { Text("Item Name (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmBrownInk,
                        unfocusedBorderColor = SoftCreamBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) { Text("Cancel") }
                    Button(
                        onClick = { onConfirm(barcode, name) },
                        enabled = barcode.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PastelMint,
                            contentColor = WarmBrownInk,
                        ),
                        border = BorderStroke(1.5.dp, WarmBrownInk),
                        modifier = Modifier.weight(1f),
                    ) { Text("Apply") }
                }
            }
        }
    }
}
