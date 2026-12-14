package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.MeowSoundPlayer
import com.example.data.CozyDatabase
import com.example.data.CozyPreferencesStore
import com.example.data.StockRepository
import com.example.data.UiState
import com.example.export.ExportedFileResult
import com.example.export.ReportExporter
import com.example.ui.CozyTab
import com.example.ui.StockViewModel
import com.example.ui.components.KawaiiRainbowClipboardCat
import com.example.ui.components.KawaiiSpreadsheetIcon
import com.example.ui.components.graphPaperBackground
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StockListScreen
import com.example.ui.theme.CozyStockTheme
import com.example.ui.theme.MutedCocoaText
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPink
import com.example.ui.theme.SoftCreamBorder
import com.example.ui.theme.SoftCreamContainer
import com.example.ui.theme.WarmBrownInk
import com.example.ui.theme.WarmCardWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CozyStockTheme {
                CozyStockHome()
            }
        }
    }
}

@Composable
fun CozyStockHome() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: StockViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dao = CozyDatabase.getInstance(app).stockDao()
                val prefsStore = CozyPreferencesStore(app)
                StockViewModel(
                    repository = StockRepository(dao, prefsStore),
                )
            }
        },
    )

    val meowPlayer = remember(context) { MeowSoundPlayer(context) }
    LaunchedEffect(meowPlayer) {
        meowPlayer.warmUp()
    }
    DisposableEffect(meowPlayer) {
        onDispose { meowPlayer.release() }
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            viewModel.showMessage("Camera permission denied — you can still use Manual Entry!")
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            delay(350)
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
    val stockItemsState by viewModel.stockItemsState.collectAsStateWithLifecycle()
    val filteredItems by viewModel.filteredStockItems.collectAsStateWithLifecycle()
    val exportLogsState by viewModel.exportLogsState.collectAsStateWithLifecycle()
    val totalUnits by viewModel.totalUnitsCount.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val stockItems = (stockItemsState as? UiState.Success)?.data ?: emptyList()

    var isExporting by remember { mutableStateOf(false) }
    var pendingExportDialog by remember { mutableStateOf<ExportedFileResult?>(null) }

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*"),
    ) { destUri ->
        val exported = pendingExportDialog
        if (destUri != null && exported != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openOutputStream(destUri)?.use { out ->
                        exported.file.inputStream().use { input -> input.copyTo(out) }
                    }
                }.onSuccess {
                    viewModel.showMessage("Saved ${exported.fileName}!")
                }.onFailure { err ->
                    viewModel.showMessage("Save failed: ${err.localizedMessage}")
                }
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    BackHandler(enabled = selectedTab != CozyTab.SCAN) {
        viewModel.selectTab(CozyTab.SCAN)
    }

    fun triggerPdfExport() {
        if (isExporting) return
        scope.launch {
            isExporting = true
            val result = ReportExporter.generateCutePdfReport(
                context = context,
                reportTitle = preferences.reportTitle,
                items = stockItems,
                defaultScannedBy = draft.scannedBy.ifBlank { preferences.defaultScannedBy },
                fallbackSignatureName = draft.signatureName,
                fallbackStrokes = draft.signatureStrokes,
            )
            isExporting = false
            result.onSuccess { exported ->
                viewModel.recordExport("PDF", exported.fileName, stockItems)
                pendingExportDialog = exported
            }.onFailure { err ->
                viewModel.showMessage("PDF export failed: ${err.localizedMessage}")
            }
        }
    }

    fun triggerExcelExport() {
        if (isExporting) return
        scope.launch {
            isExporting = true
            val result = ReportExporter.generatePlainExcelReport(
                context = context,
                reportTitle = preferences.reportTitle,
                items = stockItems,
            )
            isExporting = false
            result.onSuccess { exported ->
                viewModel.recordExport("EXCEL", exported.fileName, stockItems)
                pendingExportDialog = exported
            }.onFailure { err ->
                viewModel.showMessage("Excel export failed: ${err.localizedMessage}")
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .graphPaperBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                // Bottom Summary Metrics Bar
                Surface(
                    color = SoftCreamContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        HorizontalDivider(color = SoftCreamBorder, thickness = 1.dp)
                        Text(
                            text = "Total Scanned: $totalUnits Items  |  Date: ${ReportExporter.formattedDate()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmBrownInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp, horizontal = 12.dp),
                        )
                        HorizontalDivider(color = SoftCreamBorder, thickness = 1.dp)
                    }
                }

                // 5-Tab Bottom Navigation Bar
                NavigationBar(
                    containerColor = WarmCardWhite,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                ) {
                    CozyTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        val icon = when (tab) {
                            CozyTab.SCAN -> if (selected) Icons.Rounded.QrCodeScanner else Icons.Outlined.QrCodeScanner
                            CozyTab.STOCK_LIST -> if (selected) Icons.AutoMirrored.Rounded.FormatListBulleted else Icons.AutoMirrored.Outlined.FormatListBulleted
                            CozyTab.HISTORY -> if (selected) Icons.Rounded.History else Icons.Outlined.History
                            CozyTab.EXPORT -> if (selected) Icons.Rounded.Download else Icons.Outlined.Download
                            CozyTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = WarmBrownInk,
                                selectedTextColor = WarmBrownInk,
                                indicatorColor = PastelPeach,
                                unselectedIconColor = MutedCocoaText,
                                unselectedTextColor = MutedCocoaText,
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
            ) {
                when (selectedTab) {
                    CozyTab.SCAN -> ScanScreen(
                        draft = draft,
                        preferences = preferences,
                        items = stockItems,
                        hasCameraPermission = hasCameraPermission,
                        isExporting = isExporting,
                        onRequestCameraPermission = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onBarcodeScanned = { code ->
                            viewModel.onBarcodeDetected(code, { meowPlayer.playMeow() })
                        },
                        onQuickDemoScan = { code ->
                            viewModel.onBarcodeDetected(
                                barcode = code,
                                playMeow = { meowPlayer.playMeow() },
                                bypassDebounce = true,
                            )
                        },
                        onManualEntry = { code, name ->
                            viewModel.setManualBarcodeAndName(code, name)
                        },
                        onToggleSound = {
                            viewModel.toggleSound { meowPlayer.playMeow() }
                        },
                        onToggleFlash = { viewModel.toggleFlash() },
                        onItemNameChange = viewModel::updateDraftItemName,
                        onBarcodeChange = viewModel::updateDraftBarcode,
                        onAdjustQuantity = viewModel::adjustDraftQuantity,
                        onQuantityInputChange = viewModel::updateDraftQuantityInput,
                        onRemarksChange = viewModel::updateDraftRemarks,
                        onScannedByChange = viewModel::updateDraftScannedBy,
                        onSignatureSaved = viewModel::updateDraftSignature,
                        onClearSignature = viewModel::clearDraftSignature,
                        onSaveItem = viewModel::saveCurrentItem,
                        onExportPdf = ::triggerPdfExport,
                        onExportExcel = ::triggerExcelExport,
                    )

                    CozyTab.STOCK_LIST -> StockListScreen(
                        itemsState = stockItemsState,
                        filteredItems = filteredItems,
                        searchQuery = searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onAdjustQuantity = viewModel::adjustItemQuantity,
                        onEditItem = viewModel::startEditItem,
                        onDeleteItem = viewModel::deleteItem,
                        onGoToScan = { viewModel.selectTab(CozyTab.SCAN) },
                    )

                    CozyTab.HISTORY -> HistoryScreen(
                        exportLogsState = exportLogsState,
                        stockItemsState = stockItemsState,
                        onEditItem = viewModel::startEditItem,
                    )

                    CozyTab.EXPORT -> ExportScreen(
                        items = stockItems,
                        preferences = preferences,
                        isExporting = isExporting,
                        onExportPdf = ::triggerPdfExport,
                        onExportExcel = ::triggerExcelExport,
                    )

                    CozyTab.SETTINGS -> SettingsScreen(
                        preferences = preferences,
                        onPlayTestMeow = { meowPlayer.playMeow() },
                        onSavePreferences = viewModel::savePreferences,
                    )
                }
            }
        }
    }

    // Export Complete Action Dialog (Save to Device / Share)
    val exported = pendingExportDialog
    if (exported != null) {
        Dialog(onDismissRequest = { pendingExportDialog = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = WarmCardWhite,
                border = BorderStroke(2.dp, WarmBrownInk),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (exported.format == "PDF") {
                        KawaiiRainbowClipboardCat(modifier = Modifier.size(width = 84.dp, height = 60.dp))
                    } else {
                        KawaiiSpreadsheetIcon(modifier = Modifier.size(60.dp))
                    }

                    Text(
                        text = "${exported.format} Ready!",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = exported.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                saveDocumentLauncher.launch(exported.fileName)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PastelMint,
                                contentColor = WarmBrownInk,
                            ),
                            border = BorderStroke(1.5.dp, WarmBrownInk),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = {
                                val chooser = Intent.createChooser(
                                    ReportExporter.buildShareIntent(exported),
                                    "Share ${exported.fileName}",
                                )
                                runCatching { context.startActivity(chooser) }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PastelPink,
                                contentColor = WarmBrownInk,
                            ),
                            border = BorderStroke(1.5.dp, WarmBrownInk),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(ReportExporter.buildViewIntent(exported))
                            }.onFailure {
                                viewModel.showMessage("No viewer installed — use Save or Share!")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, SoftCreamBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Open Preview", color = WarmBrownInk)
                    }

                    OutlinedButton(
                        onClick = { pendingExportDialog = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Close", color = MutedCocoaText)
                    }
                }
            }
        }
    }
}
