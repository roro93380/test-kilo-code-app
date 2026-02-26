package com.pepite.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pepite.app.data.model.Pepite
import com.pepite.app.data.model.Scan
import com.pepite.app.data.model.UserProfile

@Database(
    entities = [Pepite::class, Scan::class, UserProfile::class],
    version = 1,
    exportSchema = false
)
abstract class PepiteDatabase : RoomDatabase() {

    abstract fun pepiteDao(): PepiteDao
    abstract fun scanDao(): ScanDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: PepiteDatabase? = null

        fun getDatabase(context: Context): PepiteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PepiteDatabase::class.java,
                    "pepite_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
