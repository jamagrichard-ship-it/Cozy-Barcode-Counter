package com.example.data

import androidx.compose.ui.geometry.Offset
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Entity(tableName = "stock_items")
data class StockItem(
    @PrimaryKey val barcode: String,
    val itemName: String,
    val quantity: Long,
    val remarks: String,
    val scannedBy: String,
    val signatureName: String,
    val signatureStrokes: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
) {
    fun exportRemarks(): String = remarks.trim().ifEmpty { barcode }
}

@Entity(tableName = "export_logs")
data class ExportLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val format: String,
    val itemCount: Long,
    val totalUnits: Long,
    val exportedBy: String,
    val fileName: String,
    val createdAtMillis: Long,
)

data class UserPreferences(
    val soundEnabled: Boolean = true,
    val defaultScannedBy: String = "Alex Rivera",
    val reportTitle: String = "Cozy Stock Count",
    val savedSignatureName: String = "",
    val savedSignatureStrokes: String = "",
)

object SignatureCodec {
    private const val MAX_STROKES = 45

    fun encodeToString(strokes: List<List<Offset>>): String {
        return strokes
            .filter { it.isNotEmpty() }
            .take(MAX_STROKES)
            .joinToString("|") { stroke ->
                stroke.joinToString(";") { pt ->
                    val x = pt.x.coerceIn(0f, 1f)
                    val y = pt.y.coerceIn(0f, 1f)
                    String.format(Locale.US, "%.3f,%.3f", x, y)
                }
            }
    }

    fun decodeFromString(encoded: String): List<List<Offset>> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split('|').mapNotNull { strokeStr ->
            val points = strokeStr.split(';').mapNotNull { pair ->
                val parts = pair.split(',')
                if (parts.size == 2) {
                    val x = parts[0].toFloatOrNull()
                    val y = parts[1].toFloatOrNull()
                    if (x != null && y != null) {
                        Offset(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
                    } else null
                } else null
            }
            points.takeIf { it.isNotEmpty() }
        }
    }
}

object CozyProductLookup {
    private val knownProducts = mapOf(
        "8801234567890" to "Vanilla Coffee Beans (250g)",
        "4901234567894" to "Matcha Latte Tin (100g)",
        "5012345678900" to "Salted Butter Pretzels (150g)",
        "012345678905" to "Caramel Oat Syrup (500ml)",
        "8901234567898" to "Honey Chamomile Tea Box",
    )

    val quickTestBarcodes: List<Pair<String, String>> = listOf(
        "8801234567890" to "Vanilla Coffee Beans (250g)",
        "4901234567894" to "Matcha Latte Tin (100g)",
        "5012345678900" to "Salted Butter Pretzels (150g)",
    )

    fun resolveName(barcode: String, existingItems: List<StockItem>): String {
        val clean = barcode.trim()
        existingItems.firstOrNull { it.barcode == clean }?.let { return it.itemName }
        knownProducts[clean]?.let { return it }
        return "Item #$clean"
    }
}
