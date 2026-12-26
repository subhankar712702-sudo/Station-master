package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}

@Dao
interface ShiftDao {
    @Query("SELECT * FROM active_shift WHERE id = 1")
    fun observeActiveShift(): Flow<ActiveShiftEntity?>

    @Query("SELECT * FROM active_shift WHERE id = 1")
    suspend fun getActiveShiftOnce(): ActiveShiftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveShift(shift: ActiveShiftEntity)

    @Query("DELETE FROM active_shift")
    suspend fun clearShift()
}

@Dao
interface RegisterDao {
    @Query("SELECT * FROM register_entries ORDER BY createdAtMs DESC LIMIT 200")
    fun observeAllEntries(): Flow<List<RegisterEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: RegisterEntryEntity)

    @Query("DELETE FROM register_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM duty_history ORDER BY completedAtMs DESC")
    fun observeHistory(): Flow<List<DutyHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: DutyHistoryEntity)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)
}
