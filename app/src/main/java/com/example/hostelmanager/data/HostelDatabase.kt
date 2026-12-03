package com.example.hostelmanager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Requirement b.iii: Thread-safe Singleton RoomDatabase class.
 * Manages the offline SQLite database ("hostel_database") for HostelRoom entities.
 */
@Database(
    entities = [HostelRoom::class],
    version = 1,
    exportSchema = false
)
abstract class HostelDatabase : RoomDatabase() {

    // Exposes RoomDao so the ViewModel can read/write room records
    abstract fun roomDao(): RoomDao

    companion object {
        // @Volatile ensures INSTANCE updates are immediately visible across all threads
        @Volatile
        private var INSTANCE: HostelDatabase? = null

        /**
         * Returns the single shared HostelDatabase instance using double-checked locking
         * to prevent creating multiple database connections simultaneously.
         */
        fun getDatabase(context: Context): HostelDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HostelDatabase::class.java,
                    "hostel_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
