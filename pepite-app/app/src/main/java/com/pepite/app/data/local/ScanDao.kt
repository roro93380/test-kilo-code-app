package com.pepite.app.data.local

import androidx.room.*
import com.pepite.app.data.model.Scan
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {

    @Query("SELECT * FROM scans ORDER BY createdAt DESC")
    fun getAllScans(): Flow<List<Scan>>

    @Query("SELECT * FROM scans WHERE id = :id")
    suspend fun getScanById(id: Long): Scan?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: Scan): Long

    @Update
    suspend fun updateScan(scan: Scan)

    @Delete
    suspend fun deleteScan(scan: Scan)

    @Query("SELECT COUNT(*) FROM scans")
    fun getScanCount(): Flow<Int>
}
