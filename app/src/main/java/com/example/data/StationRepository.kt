package com.example.data

import kotlinx.coroutines.flow.Flow

class StationRepository(private val db: StationMasterDatabase) {
    val profileFlow: Flow<PlayerProfileEntity?> = db.profileDao().observeProfile()
    val activeShiftFlow: Flow<ActiveShiftEntity?> = db.shiftDao().observeActiveShift()
    val registerEntriesFlow: Flow<List<RegisterEntryEntity>> = db.registerDao().observeAllEntries()
    val dutyHistoryFlow: Flow<List<DutyHistoryEntity>> = db.historyDao().observeHistory()
    val achievementsFlow: Flow<List<AchievementEntity>> = db.achievementDao().observeAchievements()

    suspend fun getOrCreateProfile(): PlayerProfileEntity {
        val existing = db.profileDao().getProfileOnce()
        if (existing != null) return existing
        val created = PlayerProfileEntity()
        db.profileDao().upsertProfile(created)
        return created
    }

    suspend fun saveProfile(profile: PlayerProfileEntity) {
        db.profileDao().upsertProfile(profile.copy(lastUpdatedMs = System.currentTimeMillis()))
    }

    suspend fun saveActiveShift(shift: ActiveShiftEntity) {
        db.shiftDao().saveShift(shift.copy(updatedAtMs = System.currentTimeMillis()))
    }

    suspend fun getActiveShiftOnce(): ActiveShiftEntity? = db.shiftDao().getActiveShiftOnce()

    suspend fun clearActiveShift() = db.shiftDao().clearShift()

    suspend fun addRegisterEntry(
        registerType: String,
        stationId: String,
        simTime: String,
        referenceNo: String,
        summary: String,
        details: String,
        officerName: String
    ) {
        db.registerDao().insertEntry(
            RegisterEntryEntity(
                registerType = registerType,
                stationId = stationId,
                simTime = simTime,
                referenceNo = referenceNo,
                summary = summary,
                details = details,
                officerName = officerName
            )
        )
    }

    suspend fun addDutyHistory(entry: DutyHistoryEntity) {
        db.historyDao().insertHistory(entry)
    }

    suspend fun unlockAchievement(id: String) {
        db.achievementDao().upsertAchievement(
            AchievementEntity(achievementId = id, unlocked = true, unlockedAtMs = System.currentTimeMillis())
        )
    }
}
