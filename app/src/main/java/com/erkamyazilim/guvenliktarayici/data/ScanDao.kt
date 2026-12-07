package com.erkamyazilim.guvenliktarayici.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Insert
    suspend fun insert(scan: ScanEntity): Long

    @Query("SELECT * FROM scan_results ORDER BY scannedAtEpochMillis DESC")
    fun observeAll(): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scan_results WHERE id = :id")
    suspend fun getById(id: Long): ScanEntity?

    @Query("DELETE FROM scan_results WHERE id = :id")
    suspend fun deleteById(id: Long)
}
