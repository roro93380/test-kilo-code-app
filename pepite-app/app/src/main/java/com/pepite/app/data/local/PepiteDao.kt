package com.pepite.app.data.local

import androidx.room.*
import com.pepite.app.data.model.Pepite
import kotlinx.coroutines.flow.Flow

@Dao
interface PepiteDao {

    @Query("SELECT * FROM pepites WHERE isTrashed = 0 ORDER BY createdAt DESC")
    fun getAllPepites(): Flow<List<Pepite>>

    @Query("SELECT * FROM pepites WHERE scanId = :scanId AND isTrashed = 0 ORDER BY profit DESC")
    fun getPepitesByScan(scanId: Long): Flow<List<Pepite>>

    @Query("SELECT * FROM pepites WHERE isFavorite = 1 AND isTrashed = 0 ORDER BY createdAt DESC")
    fun getFavorites(): Flow<List<Pepite>>

    @Query("SELECT * FROM pepites WHERE isTrashed = 1 ORDER BY updatedAt DESC")
    fun getTrashed(): Flow<List<Pepite>>

    @Query("SELECT * FROM pepites WHERE id = :id")
    suspend fun getPepiteById(id: Long): Pepite?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPepite(pepite: Pepite): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPepites(pepites: List<Pepite>)

    @Update
    suspend fun updatePepite(pepite: Pepite)

    @Query("UPDATE pepites SET isFavorite = :isFavorite, updatedAt = :timestamp WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE pepites SET isTrashed = :isTrashed, updatedAt = :timestamp WHERE id = :id")
    suspend fun setTrashed(id: Long, isTrashed: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM pepites WHERE isTrashed = 1")
    suspend fun emptyTrash()

    @Delete
    suspend fun deletePepite(pepite: Pepite)

    @Query("SELECT COUNT(*) FROM pepites WHERE isTrashed = 0")
    fun getPepiteCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(profit), 0) FROM pepites WHERE isTrashed = 0")
    fun getTotalProfit(): Flow<Double>
}
