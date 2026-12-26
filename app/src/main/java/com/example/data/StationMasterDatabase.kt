package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        ActiveShiftEntity::class,
        RegisterEntryEntity::class,
        DutyHistoryEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StationMasterDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun shiftDao(): ShiftDao
    abstract fun registerDao(): RegisterDao
    abstract fun historyDao(): HistoryDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: StationMasterDatabase? = null

        fun getInstance(context: Context): StationMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StationMasterDatabase::class.java,
                    "station_master_offline.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
