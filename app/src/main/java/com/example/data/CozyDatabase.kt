package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {
    @Query("SELECT * FROM stock_items ORDER BY updatedAtMillis DESC")
    fun observeAllItems(): Flow<List<StockItem>>

    @Query("SELECT * FROM stock_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getItemByBarcode(barcode: String): StockItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: StockItem)

    @Query("DELETE FROM stock_items WHERE barcode = :barcode")
    suspend fun deleteByBarcode(barcode: String)

    @Query("SELECT * FROM export_logs ORDER BY createdAtMillis DESC")
    fun observeExportLogs(): Flow<List<ExportLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExportLog(log: ExportLog)
}

@Database(
    entities = [StockItem::class, ExportLog::class],
    version = 1,
    exportSchema = false,
)
abstract class CozyDatabase : RoomDatabase() {
    abstract fun stockDao(): StockDao

    companion object {
        @Volatile
        private var instance: CozyDatabase? = null

        fun getInstance(context: Context): CozyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CozyDatabase::class.java,
                    "cozy_stock_counter.db",
                ).build().also { instance = it }
            }
        }
    }
}
