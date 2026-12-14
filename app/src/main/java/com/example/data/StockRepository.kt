package com.example.data

import kotlinx.coroutines.flow.Flow

class StockRepository(
    private val dao: StockDao,
    private val prefsStore: CozyPreferencesStore,
) {
    fun observeStockItems(): Flow<List<StockItem>> = dao.observeAllItems()

    fun observeExportLogs(): Flow<List<ExportLog>> = dao.observeExportLogs()

    fun observePreferences(): Flow<UserPreferences> = prefsStore.preferencesFlow

    /**
     * Saves or updates an item keyed uniquely by barcode (no duplicate rows).
     * If remarks is left blank, automatically populates it with the barcode.
     */
    suspend fun saveStockItem(
        originalBarcode: String?,
        barcode: String,
        itemName: String,
        quantity: Long,
        remarks: String,
        scannedBy: String,
        signatureName: String,
        signatureStrokes: String,
    ): Result<StockItem> = runCatching {
        val cleanBarcode = barcode.trim().take(128)
        require(cleanBarcode.isNotEmpty()) { "Barcode cannot be empty" }
        val now = System.currentTimeMillis()
        val existing = dao.getItemByBarcode(cleanBarcode)
        val cleanName = itemName.trim().ifEmpty { existing?.itemName ?: "Item #$cleanBarcode" }.take(120)
        val safeQty = quantity.coerceIn(0L, 1_000_000L)
        // Remarks Fallback Rule: default to barcode if left empty
        val resolvedRemarks = remarks.trim().ifEmpty { cleanBarcode }.take(300)
        val cleanScannedBy = scannedBy.trim().take(80)
        val cleanSignatureName = signatureName.trim().take(80)

        if (!originalBarcode.isNullOrBlank() && originalBarcode.trim() != cleanBarcode) {
            dao.deleteByBarcode(originalBarcode.trim())
        }

        val item = StockItem(
            barcode = cleanBarcode,
            itemName = cleanName,
            quantity = safeQty,
            remarks = resolvedRemarks,
            scannedBy = cleanScannedBy,
            signatureName = cleanSignatureName,
            signatureStrokes = signatureStrokes,
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now,
        )
        dao.upsertItem(item)
        prefsStore.savePersonnelAndSignature(
            scannedBy = cleanScannedBy,
            signatureName = cleanSignatureName,
            signatureStrokes = signatureStrokes,
        )
        item
    }

    /**
     * Records a scanned barcode cleanly by incrementing existing quantity (+1)
     * or creating a single unique row for that Barcode/GTIN.
     */
    suspend fun recordScannedBarcode(
        barcode: String,
        resolvedName: String,
        defaultRemarks: String,
        scannedBy: String,
        signatureName: String,
        signatureStrokes: String,
    ): Result<StockItem> = runCatching {
        val cleanBarcode = barcode.trim().take(128)
        require(cleanBarcode.isNotEmpty()) { "Barcode cannot be empty" }
        val now = System.currentTimeMillis()
        val existing = dao.getItemByBarcode(cleanBarcode)
        val nextQty = ((existing?.quantity ?: 0L) + 1L).coerceIn(1L, 1_000_000L)
        val resolvedRemarks = existing?.remarks?.trim()?.ifEmpty { cleanBarcode }
            ?: defaultRemarks.trim().ifEmpty { cleanBarcode }

        val item = StockItem(
            barcode = cleanBarcode,
            itemName = existing?.itemName ?: resolvedName.trim().ifEmpty { "Item #$cleanBarcode" }.take(120),
            quantity = nextQty,
            remarks = resolvedRemarks.take(300),
            scannedBy = scannedBy.trim().ifEmpty { existing?.scannedBy.orEmpty() }.take(80),
            signatureName = signatureName.trim().ifEmpty { existing?.signatureName.orEmpty() }.take(80),
            signatureStrokes = signatureStrokes.ifEmpty { existing?.signatureStrokes.orEmpty() },
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now,
        )
        dao.upsertItem(item)
        item
    }

    suspend fun updateItemQuantity(barcode: String, quantity: Long): Result<Unit> = runCatching {
        val existing = dao.getItemByBarcode(barcode) ?: return@runCatching
        val safeQty = quantity.coerceIn(0L, 1_000_000L)
        dao.upsertItem(
            existing.copy(
                quantity = safeQty,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteStockItem(barcode: String): Result<Unit> = runCatching {
        dao.deleteByBarcode(barcode)
    }

    suspend fun recordExportLog(
        title: String,
        format: String,
        itemCount: Long,
        totalUnits: Long,
        exportedBy: String,
        fileName: String,
    ): Result<Unit> = runCatching {
        dao.insertExportLog(
            ExportLog(
                title = title.trim().ifEmpty { "Cozy Stock Count" }.take(120),
                format = if (format == "EXCEL") "EXCEL" else "PDF",
                itemCount = itemCount.coerceIn(0L, 100_000L),
                totalUnits = totalUnits.coerceIn(0L, 10_000_000L),
                exportedBy = exportedBy.trim().take(80),
                fileName = fileName.trim().ifEmpty { "stock_report" }.take(150),
                createdAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun savePreferences(
        soundEnabled: Boolean,
        defaultScannedBy: String,
        reportTitle: String,
    ): Result<Unit> = runCatching {
        prefsStore.updatePreferences(soundEnabled, defaultScannedBy, reportTitle)
    }

    suspend fun setSoundEnabled(enabled: Boolean): Result<Unit> = runCatching {
        prefsStore.setSoundEnabled(enabled)
    }

    suspend fun savePersonnelAndSignature(
        scannedBy: String,
        signatureName: String,
        signatureStrokes: String,
    ): Result<Unit> = runCatching {
        prefsStore.savePersonnelAndSignature(scannedBy, signatureName, signatureStrokes)
    }
}
