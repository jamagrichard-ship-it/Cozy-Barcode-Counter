package com.example.ui

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CozyProductLookup
import com.example.data.ExportLog
import com.example.data.SignatureCodec
import com.example.data.StockItem
import com.example.data.StockRepository
import com.example.data.UiState
import com.example.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CozyTab(val label: String) {
    SCAN("Scan"),
    STOCK_LIST("Stock List"),
    HISTORY("History"),
    EXPORT("Export"),
    SETTINGS("Settings"),
}

data class ScanDraftState(
    val originalBarcode: String? = null,
    val itemName: String = "Vanilla Coffee Beans (250g)",
    val barcode: String = "8801234567890",
    val quantity: Long = 1L,
    val quantityInput: String = "1",
    val remarks: String = "",
    val scannedBy: String = "Alex Rivera",
    val signatureName: String = "",
    val signatureStrokes: List<List<Offset>> = emptyList(),
    val flashEnabled: Boolean = false,
    val isSaving: Boolean = false,
)

class StockViewModel(
    private val repository: StockRepository,
) : ViewModel() {

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val SCAN_DEBOUNCE_MS = 1200L
    }

    val stockItemsState: StateFlow<UiState<List<StockItem>>> = repository.observeStockItems()
        .map<List<StockItem>, UiState<List<StockItem>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(error.localizedMessage ?: "Failed to load local stock items"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val exportLogsState: StateFlow<UiState<List<ExportLog>>> = repository.observeExportLogs()
        .map<List<ExportLog>, UiState<List<ExportLog>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(error.localizedMessage ?: "Failed to load export history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val preferencesState: StateFlow<UserPreferences> = repository.observePreferences()
        .catch { emit(UserPreferences()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserPreferences(),
        )

    private val _selectedTab = MutableStateFlow(CozyTab.SCAN)
    val selectedTab: StateFlow<CozyTab> = _selectedTab.asStateFlow()

    private val _draft = MutableStateFlow(ScanDraftState())
    val draft: StateFlow<ScanDraftState> = _draft.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val totalUnitsCount: StateFlow<Long> = stockItemsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.sumOf { it.quantity }
                else -> 0L
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0L)

    val filteredStockItems: StateFlow<List<StockItem>> = combine(stockItemsState, _searchQuery) { state, query ->
        val items = (state as? UiState.Success)?.data ?: emptyList()
        val q = query.trim().lowercase()
        if (q.isEmpty()) items
        else items.filter {
            it.itemName.lowercase().contains(q) ||
                it.barcode.lowercase().contains(q) ||
                it.remarks.lowercase().contains(q) ||
                it.scannedBy.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private var lastHandledBarcode: String = ""
    private var lastHandledAtMs: Long = 0L
    private var hydratedPrefs = false

    init {
        viewModelScope.launch {
            preferencesState.collect { prefs ->
                if (!hydratedPrefs && (prefs.defaultScannedBy.isNotBlank() || prefs.savedSignatureStrokes.isNotBlank())) {
                    hydratedPrefs = true
                    _draft.update { current ->
                        current.copy(
                            scannedBy = prefs.defaultScannedBy.ifBlank { current.scannedBy },
                            signatureName = prefs.savedSignatureName.ifBlank { prefs.defaultScannedBy },
                            signatureStrokes = SignatureCodec.decodeFromString(prefs.savedSignatureStrokes)
                                .ifEmpty { current.signatureStrokes },
                        )
                    }
                }
            }
        }
    }

    fun selectTab(tab: CozyTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun onBarcodeDetected(barcode: String, playMeow: () -> Unit, bypassDebounce: Boolean = false) {
        val clean = barcode.trim()
        if (clean.isEmpty()) return

        val now = System.currentTimeMillis()
        if (!bypassDebounce && clean == lastHandledBarcode && (now - lastHandledAtMs) < SCAN_DEBOUNCE_MS) {
            return
        }
        lastHandledBarcode = clean
        lastHandledAtMs = now

        if (preferencesState.value.soundEnabled) {
            playMeow()
        }

        val currentItems = (stockItemsState.value as? UiState.Success)?.data ?: emptyList()
        val resolvedName = CozyProductLookup.resolveName(clean, currentItems)
        val currentDraft = _draft.value
        val sigEncoded = SignatureCodec.encodeToString(currentDraft.signatureStrokes)

        viewModelScope.launch {
            val result = repository.recordScannedBarcode(
                barcode = clean,
                resolvedName = resolvedName,
                defaultRemarks = if (currentDraft.barcode == clean) currentDraft.remarks else "",
                scannedBy = currentDraft.scannedBy.ifBlank { preferencesState.value.defaultScannedBy },
                signatureName = currentDraft.signatureName,
                signatureStrokes = sigEncoded,
            )
            result.onSuccess { savedItem ->
                _draft.update {
                    it.copy(
                        originalBarcode = savedItem.barcode,
                        barcode = savedItem.barcode,
                        itemName = savedItem.itemName,
                        quantity = savedItem.quantity,
                        quantityInput = savedItem.quantity.toString(),
                        remarks = if (savedItem.remarks == savedItem.barcode) "" else savedItem.remarks,
                        scannedBy = savedItem.scannedBy.ifBlank { it.scannedBy },
                    )
                }
                _snackbarMessage.value = "Scanned ${savedItem.itemName} (Qty ${savedItem.quantity})"
            }.onFailure { err ->
                _snackbarMessage.value = "Scan save error: ${err.localizedMessage}"
            }
        }
    }

    fun setManualBarcodeAndName(barcode: String, itemName: String) {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isEmpty()) return
        val existingItems = (stockItemsState.value as? UiState.Success)?.data ?: emptyList()
        val existing = existingItems.firstOrNull { it.barcode == cleanBarcode }
        val resolvedName = itemName.trim().ifEmpty {
            existing?.itemName ?: CozyProductLookup.resolveName(cleanBarcode, existingItems)
        }
        val qty = existing?.quantity ?: 1L
        _draft.update {
            it.copy(
                originalBarcode = existing?.barcode,
                barcode = cleanBarcode,
                itemName = resolvedName,
                quantity = qty,
                quantityInput = qty.toString(),
                remarks = existing?.remarks?.takeIf { r -> r != cleanBarcode } ?: "",
            )
        }
        _snackbarMessage.value = "Loaded $resolvedName"
    }

    fun updateDraftItemName(name: String) {
        _draft.update { it.copy(itemName = name.take(120)) }
    }

    fun updateDraftBarcode(code: String) {
        _draft.update { it.copy(barcode = code.take(128)) }
    }

    fun adjustDraftQuantity(delta: Long) {
        _draft.update {
            val next = (it.quantity + delta).coerceIn(0L, 1_000_000L)
            it.copy(quantity = next, quantityInput = next.toString())
        }
    }

    fun updateDraftQuantityInput(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(7)
        val parsed = digits.toLongOrNull()?.coerceIn(0L, 1_000_000L) ?: 0L
        _draft.update {
            it.copy(quantity = parsed, quantityInput = digits)
        }
    }

    fun updateDraftRemarks(remarks: String) {
        _draft.update { it.copy(remarks = remarks.take(300)) }
    }

    fun updateDraftScannedBy(name: String) {
        val trimmed = name.take(80)
        _draft.update { it.copy(scannedBy = trimmed) }
        viewModelScope.launch {
            val d = _draft.value
            repository.savePersonnelAndSignature(
                scannedBy = trimmed,
                signatureName = d.signatureName,
                signatureStrokes = SignatureCodec.encodeToString(d.signatureStrokes),
            )
        }
    }

    fun updateDraftSignature(strokes: List<List<Offset>>, signerName: String) {
        val cleanSigner = signerName.take(80)
        _draft.update {
            it.copy(
                signatureStrokes = strokes,
                signatureName = cleanSigner,
            )
        }
        viewModelScope.launch {
            repository.savePersonnelAndSignature(
                scannedBy = _draft.value.scannedBy,
                signatureName = cleanSigner,
                signatureStrokes = SignatureCodec.encodeToString(strokes),
            )
        }
    }

    fun clearDraftSignature() {
        updateDraftSignature(emptyList(), _draft.value.signatureName)
    }

    fun toggleFlash() {
        _draft.update { it.copy(flashEnabled = !it.flashEnabled) }
    }

    fun toggleSound(playPreviewMeow: () -> Unit) {
        val nextSound = !preferencesState.value.soundEnabled
        if (nextSound) playPreviewMeow()
        viewModelScope.launch {
            repository.setSoundEnabled(nextSound)
        }
    }

    fun savePreferences(soundEnabled: Boolean, defaultScannedBy: String, reportTitle: String) {
        viewModelScope.launch {
            val result = repository.savePreferences(soundEnabled, defaultScannedBy, reportTitle)
            if (result.isSuccess) {
                _draft.update {
                    it.copy(scannedBy = defaultScannedBy.ifBlank { it.scannedBy })
                }
                _snackbarMessage.value = "Settings saved!"
            } else {
                _snackbarMessage.value = "Failed to save settings"
            }
        }
    }

    fun saveCurrentItem() {
        val d = _draft.value
        val cleanBarcode = d.barcode.trim()
        if (cleanBarcode.isEmpty()) {
            _snackbarMessage.value = "Please scan or enter a barcode first."
            return
        }
        viewModelScope.launch {
            _draft.update { it.copy(isSaving = true) }
            val sigEncoded = SignatureCodec.encodeToString(d.signatureStrokes)
            val result = repository.saveStockItem(
                originalBarcode = d.originalBarcode,
                barcode = cleanBarcode,
                itemName = d.itemName,
                quantity = d.quantity,
                remarks = d.remarks,
                scannedBy = d.scannedBy,
                signatureName = d.signatureName,
                signatureStrokes = sigEncoded,
            )
            _draft.update { it.copy(isSaving = false) }
            result.onSuccess { saved ->
                _draft.update {
                    it.copy(
                        originalBarcode = saved.barcode,
                        barcode = saved.barcode,
                        itemName = saved.itemName,
                        quantity = saved.quantity,
                        quantityInput = saved.quantity.toString(),
                        remarks = saved.remarks,
                    )
                }
                _snackbarMessage.value = "Saved ${saved.itemName} (Qty ${saved.quantity})!"
            }.onFailure { err ->
                _snackbarMessage.value = "Save failed: ${err.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun startEditItem(item: StockItem) {
        _draft.update {
            it.copy(
                originalBarcode = item.barcode,
                itemName = item.itemName,
                barcode = item.barcode,
                quantity = item.quantity,
                quantityInput = item.quantity.toString(),
                remarks = item.remarks,
                scannedBy = item.scannedBy.ifBlank { it.scannedBy },
                signatureName = item.signatureName.ifBlank { it.signatureName },
                signatureStrokes = SignatureCodec.decodeFromString(item.signatureStrokes)
                    .ifEmpty { it.signatureStrokes },
            )
        }
        _selectedTab.value = CozyTab.SCAN
    }

    fun adjustItemQuantity(item: StockItem, delta: Long) {
        val next = (item.quantity + delta).coerceIn(0L, 1_000_000L)
        viewModelScope.launch {
            repository.updateItemQuantity(item.barcode, next)
            if (_draft.value.barcode == item.barcode) {
                _draft.update { it.copy(quantity = next, quantityInput = next.toString()) }
            }
        }
    }

    fun deleteItem(item: StockItem) {
        viewModelScope.launch {
            val result = repository.deleteStockItem(item.barcode)
            if (result.isSuccess) {
                if (_draft.value.originalBarcode == item.barcode) {
                    _draft.update { it.copy(originalBarcode = null) }
                }
                _snackbarMessage.value = "Removed ${item.itemName}"
            }
        }
    }

    fun recordExport(format: String, fileName: String, items: List<StockItem>) {
        val prefs = preferencesState.value
        val totalUnits = items.sumOf { it.quantity }
        viewModelScope.launch {
            repository.recordExportLog(
                title = prefs.reportTitle,
                format = format,
                itemCount = items.size.toLong(),
                totalUnits = totalUnits,
                exportedBy = _draft.value.scannedBy.ifBlank { prefs.defaultScannedBy },
                fileName = fileName,
            )
        }
    }
}
