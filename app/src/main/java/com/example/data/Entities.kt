package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "A. Banerjee",
    val totalXp: Int = 0,
    val shiftsCompleted: Int = 0,
    val bestScore: Int = 0,
    val safetyScoreAvg: Int = 100,
    val languageCode: String = "EN",
    val soundEnabled: Boolean = true,
    val weatherMode: String = "AUTO", // AUTO, CLEAR, RAIN, FOG
    val unlockedStationIds: String = "bdgh",
    val completedLessons: String = "",
    val certificatesEarned: String = "",
    val lastUpdatedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_shift")
data class ActiveShiftEntity(
    @PrimaryKey val id: Int = 1,
    val stationId: String,
    val gameMode: String,
    val shiftNumber: Int,
    val shiftMinute: Int, // 0..480 (8 hours)
    val startHour: Int,   // 6 for day shift, 22 for night shift
    val joiningDutyDoneMask: Int,
    val dutyStarted: Boolean,
    val handoverRemarks: String,
    val safetyScore: Int,
    val taskScore: Int,
    val commScore: Int,
    val passengerScore: Int,
    val recordScore: Int,
    val managementScore: Int,
    val timeScore: Int,
    val savedStateBlob: String, // serialized compact train/point/signal snapshot
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "register_entries")
data class RegisterEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val registerType: String, // DIARY, ARRIVAL, DEPARTURE, SIGNAL, MESSAGE, OCCURRENCE, COMPLAINT, EQUIPMENT, HANDOVER, ATTENDANCE
    val stationId: String,
    val simTime: String,
    val referenceNo: String,
    val summary: String,
    val details: String,
    val officerName: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "duty_history")
data class DutyHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stationId: String,
    val stationName: String,
    val gameMode: String,
    val totalScore: Int,
    val safetyScore: Int,
    val punctualityScore: Int,
    val commScore: Int,
    val passengerScore: Int,
    val recordScore: Int,
    val handoverScore: Int,
    val stars: Int,
    val xpEarned: Int,
    val rankTitle: String,
    val completedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlocked: Boolean,
    val unlockedAtMs: Long
)
