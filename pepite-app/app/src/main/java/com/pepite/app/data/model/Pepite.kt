package com.pepite.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "pepites")
data class Pepite(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val scanId: Long = 0,
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val sellerPrice: Double = 0.0,
    val estimatedValue: Double = 0.0,
    val profit: Double = 0.0,
    val sourcePlatform: String = "",
    val sourceUrl: String = "",
    val category: String = "",
    val condition: String = "",
    val isFavorite: Boolean = false,
    val isTrashed: Boolean = false,
    val confidenceScore: Float = 0f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "scans")
data class Scan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val videoPath: String = "",
    val status: ScanStatus = ScanStatus.RECORDING,
    val pepiteCount: Int = 0,
    val totalProfit: Double = 0.0,
    val sourcePlatform: String = "",
    val duration: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class ScanStatus {
    RECORDING,
    COMPRESSING,
    ANALYZING,
    COMPLETED,
    FAILED
}

@Serializable
data class GeminiAnalysisResult(
    val items: List<GeminiItem> = emptyList()
)

@Serializable
data class GeminiItem(
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val sellerPrice: Double = 0.0,
    val estimatedValue: Double = 0.0,
    val profit: Double = 0.0,
    val sourcePlatform: String = "",
    val sourceUrl: String = "",
    val category: String = "",
    val condition: String = "",
    val confidenceScore: Float = 0f,
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val username: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val isPremium: Boolean = false,
    val scanCount: Int = 0,
    val pepiteCount: Int = 0,
    val totalProfit: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
)
