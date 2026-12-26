package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RailwayAudioEngine
import com.example.data.*
import com.example.localization.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class StationUiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val activeTab: ControlTab = ControlTab.DASHBOARD,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val hasSavedShift: Boolean = false,
    val activeStation: StationSpec = StationDataCatalog.stations.first(),
    val gameMode: GameMode = GameMode.CAREER,
    val shiftNumber: Int = 1,
    val startHour: Int = 6,
    val shiftMinute: Int = 0, // 0..480
    val clockSpeed: Int = 1, // 0=paused, 1, 4, 10
    val weather: WeatherCondition = WeatherCondition.CLEAR,
    val joiningDutyItems: List<JoiningDutyItem> = StationDataCatalog.initialJoiningDutyChecklist(),
    val dutyStarted: Boolean = false,
    val showJoiningDialog: Boolean = false,
    val trains: List<TrainState> = emptyList(),
    val points: List<TrackPoint> = StationDataCatalog.initialPoints(),
    val signals: List<RailwaySignal> = StationDataCatalog.initialSignals(),
    val comms: List<CommMessage> = emptyList(),
    val passengerRequests: List<PassengerRequest> = emptyList(),
    val staff: List<StaffMember> = StationDataCatalog.initialStaff(),
    val facilities: List<FacilityItem> = StationDataCatalog.initialFacilities(),
    val emergencies: List<EmergencyIncident> = emptyList(),
    val registers: List<RegisterEntryEntity> = emptyList(),
    val dutyHistory: List<DutyHistoryEntity> = emptyList(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val safetyScore: Int = 100,
    val taskScore: Int = 0,
    val commScore: Int = 0,
    val passengerScore: Int = 0,
    val recordScore: Int = 0,
    val managementScore: Int = 0,
    val timeScore: Int = 80,
    val announcementsCount: Int = 0,
    val announcedLanguages: Set<String> = emptySet(),
    val handoverRemarks: String = "",
    val ringingMessageId: String? = null,
    val bannerMessage: String? = null,
    val bannerIsError: Boolean = false,
    val lastReport: DutyReport? = null,
    val selectedAnnouncementTrainId: String? = null,
    val selectedAnnouncementType: String = "ARRIVAL",
    val selectedAnnouncementLang: AppLanguage = AppLanguage.ENGLISH
) {
    val formattedSimTime: String
        get() {
            val totalMin = (startHour * 60 + shiftMinute) % (24 * 60)
            val hh = totalMin / 60
            val mm = totalMin % 60
            return "%02d:%02d".format(hh, mm)
        }

    val joiningDutyCompletedCount: Int get() = joiningDutyItems.count { it.completed }
    val allJoiningDutyDone: Boolean get() = joiningDutyItems.all { it.completed }
    val activeEmergencyCount: Int get() = emergencies.count { it.active && !it.resolved }
    val pendingCommsCount: Int get() = comms.count { it.requiresAck && !it.acknowledged }
    val pendingPassengerCount: Int get() = passengerRequests.count { !it.resolved }
    val currentRank: CareerRank get() = StationDataCatalog.rankForXp(profile.totalXp)
    val daylightFactor: Float
        get() {
            val hour = ((startHour * 60 + shiftMinute) % (24 * 60)) / 60f
            return when {
                hour < 5.5f || hour >= 19.5f -> 0.18f
                hour in 5.5f..7.5f -> (hour - 5.5f) / 2f * 0.72f + 0.18f
                hour in 17f..19.5f -> 0.9f - ((hour - 17f) / 2.5f * 0.72f)
                else -> 0.95f
            }
        }
    val nextObjectiveText: String
        get() = when {
            !dutyStarted -> "Complete Taking Charge checklist (${joiningDutyCompletedCount}/8)"
            activeEmergencyCount > 0 -> "CRITICAL: Resolve active emergency in Emergency Centre"
            trains.any { it.status == TrainStatus.AT_OUTER || it.status == TrainStatus.APPROACHING } -> {
                val t = trains.first { it.status == TrainStatus.AT_OUTER || it.status == TrainStatus.APPROACHING }
                "Receive ${t.number} ${t.name} on PF-${t.assignedPlatform}"
            }
            trains.any { it.status == TrainStatus.ARRIVED && !it.arrLogged } -> {
                val t = trains.first { it.status == TrainStatus.ARRIVED && !it.arrLogged }
                "Log arrival of ${t.number} in Timetable & Announce"
            }
            trains.any { it.status == TrainStatus.ARRIVED } -> {
                val t = trains.first { it.status == TrainStatus.ARRIVED }
                "Align Point P102 & clear Starter for ${t.number}"
            }
            pendingCommsCount > 0 -> "Answer ${pendingCommsCount} pending control message(s)"
            pendingPassengerCount > 0 -> "Resolve ${pendingPassengerCount} passenger service request(s)"
            shiftMinute >= 420 -> "Prepare & sign Shift Handover report"
            else -> "Monitor track circuits, logs, and station facilities"
        }
}

class StationMasterViewModel(application: Application) : AndroidViewModel(application) {
    private val db = StationMasterDatabase.getInstance(application)
    private val repository = StationRepository(db)
    val audio = RailwayAudioEngine(application)

    private val _ui = MutableStateFlow(StationUiState())
    val ui: StateFlow<StationUiState> = _ui.asStateFlow()

    private var simJob: Job? = null
    private var bannerJob: Job? = null
    private var emergencySpawnedThisShift = false
    private var commsSpawnedThisShift = false
    private var tickAccumulator = 0f

    init {
        viewModelScope.launch {
            val profile = repository.getOrCreateProfile()
            audio.soundEnabled = profile.soundEnabled
            _ui.update {
                it.copy(
                    profile = profile,
                    language = AppLanguage.fromCode(profile.languageCode),
                    selectedAnnouncementLang = AppLanguage.fromCode(profile.languageCode)
                )
            }
        }
        viewModelScope.launch {
            repository.profileFlow.filterNotNull().collect { p ->
                audio.soundEnabled = p.soundEnabled
                _ui.update {
                    it.copy(profile = p, language = AppLanguage.fromCode(p.languageCode))
                }
            }
        }
        viewModelScope.launch {
            repository.activeShiftFlow.collect { saved ->
                _ui.update { it.copy(hasSavedShift = saved != null) }
            }
        }
        viewModelScope.launch {
            repository.registerEntriesFlow.collect { entries ->
                _ui.update { it.copy(registers = entries) }
            }
        }
        viewModelScope.launch {
            repository.dutyHistoryFlow.collect { history ->
                _ui.update { it.copy(dutyHistory = history) }
            }
        }
        viewModelScope.launch {
            repository.achievementsFlow.collect { list ->
                _ui.update {
                    it.copy(unlockedAchievementIds = list.filter { a -> a.unlocked }.map { a -> a.achievementId }.toSet())
                }
            }
        }
        startSimulationLoop()
    }

    private fun startSimulationLoop() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            while (true) {
                delay(250L)
                val state = _ui.value
                if (state.screen != AppScreen.CONTROL_ROOM) continue
                // Smooth train visual motion always runs when not paused
                if (state.clockSpeed > 0) {
                    advanceTrainAnimations(state.clockSpeed)
                }
                if (state.dutyStarted && state.clockSpeed > 0) {
                    tickAccumulator += 0.25f * state.clockSpeed
                    if (tickAccumulator >= 3.2f) {
                        tickAccumulator = 0f
                        advanceSimulationMinute()
                    }
                }
            }
        }
    }

    private fun advanceTrainAnimations(speed: Int) {
        val delta = 0.014f * speed.coerceAtMost(4)
        var changed = false
        val updated = _ui.value.trains.map { train ->
            when (train.status) {
                TrainStatus.ENTERING -> {
                    val target = 0.48f
                    val next = if (train.direction == TrainDirection.DOWN) {
                        (train.positionFraction + delta).coerceAtMost(target)
                    } else {
                        (train.positionFraction - delta).coerceAtLeast(target)
                    }
                    changed = true
                    if (next == target) {
                        // Auto restore home signal to red on arrival (safe interlocking)
                        restoreHomeSignalFor(train.direction)
                        showBanner("${train.number} ${train.name} arrived at Platform ${train.assignedPlatform}. Please log arrival.")
                        train.copy(
                            positionFraction = target,
                            status = TrainStatus.ARRIVED,
                            actualArrMin = _ui.value.shiftMinute,
                            homeSignalCleared = false
                        )
                    } else {
                        train.copy(positionFraction = next)
                    }
                }
                TrainStatus.DEPARTING -> {
                    val next = if (train.direction == TrainDirection.DOWN) {
                        train.positionFraction + delta
                    } else {
                        train.positionFraction - delta
                    }
                    changed = true
                    val exited = if (train.direction == TrainDirection.DOWN) next >= 1.32f else next <= -0.32f
                    if (exited) {
                        restoreStarterSignalFor(train.assignedPlatform)
                        showBanner("${train.number} ${train.name} cleared station section.")
                        train.copy(
                            positionFraction = next,
                            status = TrainStatus.DEPARTED,
                            starterSignalCleared = false
                        )
                    } else {
                        train.copy(positionFraction = next)
                    }
                }
                else -> train
            }
        }
        if (changed) {
            _ui.update { it.copy(trains = updated) }
        }
    }

    private fun advanceSimulationMinute() {
        val s = _ui.value
        val nextMin = (s.shiftMinute + 1).coerceAtMost(480)
        val simTime = formatTime(s.startHour, nextMin)

        // Dynamic weather shifts for realism if AUTO
        val nextWeather = if (s.profile.weatherMode == "AUTO") {
            when {
                nextMin in 120..210 -> WeatherCondition.RAIN
                nextMin in 260..320 && s.gameMode == GameMode.NIGHT_SHIFT -> WeatherCondition.FOG
                else -> WeatherCondition.CLEAR
            }
        } else s.weather

        // Update train progression toward outer signal
        val trains = s.trains.map { train ->
            if (train.status == TrainStatus.SCHEDULED) {
                val minsUntil = train.scheduledArrMin - nextMin
                when {
                    minsUntil <= 12 && minsUntil > 4 -> {
                        train.copy(
                            status = TrainStatus.APPROACHING,
                            positionFraction = if (train.direction == TrainDirection.DOWN) -0.18f else 1.18f
                        )
                    }
                    minsUntil <= 4 -> {
                        train.copy(
                            status = TrainStatus.AT_OUTER,
                            positionFraction = if (train.direction == TrainDirection.DOWN) 0.06f else 0.94f
                        )
                    }
                    else -> train
                }
            } else if (train.status == TrainStatus.APPROACHING && (train.scheduledArrMin - nextMin) <= 4) {
                train.copy(
                    status = TrainStatus.AT_OUTER,
                    positionFraction = if (train.direction == TrainDirection.DOWN) 0.06f else 0.94f
                )
            } else if (train.status == TrainStatus.AT_OUTER && nextMin > train.scheduledArrMin + train.delayMinutes + 2) {
                train.copy(delayMinutes = train.delayMinutes + 1)
            } else train
        }

        // Trigger a realistic control phone call mid-shift
        var comms = s.comms
        var ringingId = s.ringingMessageId
        if (!commsSpawnedThisShift && nextMin >= 35) {
            commsSpawnedThisShift = true
            val newMsg = CommMessage(
                id = "c_live_1",
                senderRole = "Guard / Crew",
                senderName = "Guard D. Saha",
                simTime = simTime,
                subject = "Brake Continuity Check",
                body = "Rear brake pressure verified normal. Awaiting Starter signal and departure clearance when boarding concludes.",
                requiresAck = true,
                quickReplies = listOf(
                    "Copy. Starter signal will be cleared once route verified.",
                    "Hold momentarily for senior passenger boarding."
                )
            )
            comms = listOf(newMsg) + comms
            ringingId = newMsg.id
            audio.playPhoneRing()
            showBanner("Incoming Control Call: ${newMsg.senderRole} (${newMsg.subject})")
        }

        // Trigger one educational emergency incident during CAREER / FULL_DUTY / JUNCTION
        var emergencies = s.emergencies
        if (!emergencySpawnedThisShift && s.gameMode != GameMode.FREE_PLAY && nextMin >= 55) {
            emergencySpawnedThisShift = true
            val incident = StationDataCatalog.sampleEmergencyIncidents().first().copy(simTime = simTime)
            emergencies = listOf(incident) + emergencies
            audio.playEmergencyAlert()
            showBanner("ALERT: ${incident.title}! Open Emergency Centre.", isError = true)
            // Force affected signal to red
            val updatedSignals = s.signals.map {
                if (it.id == "S2") it.copy(aspect = SignalAspect.RED, faultActive = true) else it
            }
            _ui.update { it.copy(signals = updatedSignals) }
        }

        _ui.update {
            it.copy(
                shiftMinute = nextMin,
                weather = nextWeather,
                trains = trains,
                comms = comms,
                ringingMessageId = ringingId,
                emergencies = emergencies
            )
        }

        if (nextMin % 5 == 0) {
            persistActiveShift()
        }
        if (nextMin >= 480) {
            _ui.update { it.copy(clockSpeed = 0, activeTab = ControlTab.HANDOVER) }
            showBanner("8-Hour Shift Complete! Please review and sign the Duty Handover.")
        }
    }

    private fun formatTime(startHour: Int, shiftMin: Int): String {
        val total = (startHour * 60 + shiftMin) % (24 * 60)
        return "%02d:%02d".format(total / 60, total % 60)
    }

    private fun restoreHomeSignalFor(direction: TrainDirection) {
        _ui.update { st ->
            st.copy(
                signals = st.signals.map { sig ->
                    if (!sig.isStarter && sig.direction == direction) sig.copy(aspect = SignalAspect.RED) else sig
                }
            )
        }
    }

    private fun restoreStarterSignalFor(platform: Int) {
        _ui.update { st ->
            st.copy(
                signals = st.signals.map { sig ->
                    if (sig.isStarter && sig.platformTarget == platform) sig.copy(aspect = SignalAspect.RED) else sig
                }
            )
        }
    }

    // Navigation
    fun navigate(screen: AppScreen) {
        audio.playPanelClick()
        _ui.update { it.copy(screen = screen) }
    }

    fun selectTab(tab: ControlTab) {
        audio.playPanelClick()
        _ui.update { it.copy(activeTab = tab) }
    }

    fun setLanguage(lang: AppLanguage) {
        audio.playPanelClick()
        _ui.update { it.copy(language = lang, selectedAnnouncementLang = lang) }
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(current.copy(languageCode = lang.code))
        }
    }

    fun updatePlayerName(name: String) {
        val clean = name.trim().take(24).ifEmpty { "A. Banerjee" }
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(current.copy(name = clean))
        }
    }

    fun toggleSound(enabled: Boolean) {
        audio.soundEnabled = enabled
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(current.copy(soundEnabled = enabled))
        }
    }

    fun setWeatherPreference(mode: String) {
        val fixedWeather = when (mode) {
            "RAIN" -> WeatherCondition.RAIN
            "FOG" -> WeatherCondition.FOG
            else -> WeatherCondition.CLEAR
        }
        _ui.update { it.copy(weather = fixedWeather) }
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(current.copy(weatherMode = mode))
        }
    }

    fun setClockSpeed(speed: Int) {
        audio.playPanelClick()
        _ui.update { it.copy(clockSpeed = speed) }
    }

    fun startNewSession(stationId: String, mode: GameMode) {
        audio.playPanelClick()
        val station = StationDataCatalog.stations.firstOrNull { it.id == stationId } ?: StationDataCatalog.stations.first()
        val startHour = if (mode == GameMode.NIGHT_SHIFT) 22 else 6
        val startTimeStr = formatTime(startHour, 0)
        val initialTrains = StationDataCatalog.trainsForStation(station.id)
        val initialEmergencies = if (mode == GameMode.EMERGENCY_TRAINING) {
            StationDataCatalog.sampleEmergencyIncidents()
        } else emptyList()
        val weather = if (mode == GameMode.NIGHT_SHIFT) WeatherCondition.FOG else when (_ui.value.profile.weatherMode) {
            "RAIN" -> WeatherCondition.RAIN
            "FOG" -> WeatherCondition.FOG
            else -> WeatherCondition.CLEAR
        }

        emergencySpawnedThisShift = mode == GameMode.EMERGENCY_TRAINING
        commsSpawnedThisShift = false
        val skipJoining = mode == GameMode.FREE_PLAY || mode == GameMode.EMERGENCY_TRAINING

        _ui.update {
            it.copy(
                screen = AppScreen.CONTROL_ROOM,
                activeTab = if (mode == GameMode.EMERGENCY_TRAINING) ControlTab.EMERGENCIES else ControlTab.DASHBOARD,
                activeStation = station,
                gameMode = mode,
                shiftNumber = it.profile.shiftsCompleted + 1,
                startHour = startHour,
                shiftMinute = 0,
                clockSpeed = 1,
                weather = weather,
                joiningDutyItems = StationDataCatalog.initialJoiningDutyChecklist().map { item ->
                    if (skipJoining) item.copy(completed = true) else item
                },
                dutyStarted = skipJoining,
                showJoiningDialog = !skipJoining,
                trains = initialTrains,
                points = StationDataCatalog.initialPoints(),
                signals = StationDataCatalog.initialSignals(),
                comms = StationDataCatalog.initialComms(startTimeStr),
                passengerRequests = StationDataCatalog.initialPassengerRequests(startTimeStr),
                staff = StationDataCatalog.initialStaff(),
                facilities = StationDataCatalog.initialFacilities(),
                emergencies = initialEmergencies,
                safetyScore = 100,
                taskScore = 0,
                commScore = 0,
                passengerScore = 0,
                recordScore = 0,
                managementScore = 0,
                timeScore = 85,
                announcementsCount = 0,
                announcedLanguages = emptySet(),
                handoverRemarks = "",
                ringingMessageId = null,
                selectedAnnouncementTrainId = initialTrains.firstOrNull()?.id
            )
        }
        persistActiveShift()
        if (!skipJoining) {
            showBanner("Welcome to ${station.name}. Complete Taking Charge checklist to start shift.")
        } else {
            showBanner("${mode.title} started at ${station.name}.")
        }
    }

    fun continueSavedSession() {
        viewModelScope.launch {
            val saved = repository.getActiveShiftOnce()
            if (saved == null) {
                startNewSession("bdgh", GameMode.CAREER)
                return@launch
            }
            val station = StationDataCatalog.stations.firstOrNull { it.id == saved.stationId } ?: StationDataCatalog.stations.first()
            val mode = GameMode.entries.firstOrNull { it.name == saved.gameMode } ?: GameMode.CAREER
            val trains = StationDataCatalog.trainsForStation(station.id)
            val checklist = StationDataCatalog.initialJoiningDutyChecklist().map { item ->
                item.copy(completed = ((saved.joiningDutyDoneMask shr item.bitIndex) and 1) == 1)
            }
            val startTime = formatTime(saved.startHour, saved.shiftMinute)
            _ui.update {
                it.copy(
                    screen = AppScreen.CONTROL_ROOM,
                    activeTab = ControlTab.DASHBOARD,
                    activeStation = station,
                    gameMode = mode,
                    shiftNumber = saved.shiftNumber,
                    startHour = saved.startHour,
                    shiftMinute = saved.shiftMinute,
                    clockSpeed = 1,
                    joiningDutyItems = checklist,
                    dutyStarted = saved.dutyStarted,
                    showJoiningDialog = !saved.dutyStarted,
                    handoverRemarks = saved.handoverRemarks,
                    safetyScore = saved.safetyScore,
                    taskScore = saved.taskScore,
                    commScore = saved.commScore,
                    passengerScore = saved.passengerScore,
                    recordScore = saved.recordScore,
                    managementScore = saved.managementScore,
                    timeScore = saved.timeScore,
                    trains = trains,
                    points = StationDataCatalog.initialPoints(),
                    signals = StationDataCatalog.initialSignals(),
                    comms = StationDataCatalog.initialComms(startTime),
                    passengerRequests = StationDataCatalog.initialPassengerRequests(startTime),
                    staff = StationDataCatalog.initialStaff(),
                    facilities = StationDataCatalog.initialFacilities(),
                    selectedAnnouncementTrainId = trains.firstOrNull()?.id
                )
            }
            showBanner("Resumed Shift #${saved.shiftNumber} at ${station.name} ($startTime).")
        }
    }

    // Joining Duty
    fun openJoiningDialog(show: Boolean) {
        _ui.update { it.copy(showJoiningDialog = show) }
    }

    fun toggleJoiningDutyStep(bitIndex: Int) {
        audio.playPanelClick()
        _ui.update { st ->
            st.copy(
                joiningDutyItems = st.joiningDutyItems.map { item ->
                    if (item.bitIndex == bitIndex) item.copy(completed = true) else item
                }
            )
        }
    }

    fun completeJoiningDuty() {
        val st = _ui.value
        if (!st.allJoiningDutyDone) {
            showBanner("Complete all 8 Taking Charge checks first.", isError = true)
            audio.playSafetyErrorBuzz()
            return
        }
        audio.playSignalClearChime()
        _ui.update {
            it.copy(
                dutyStarted = true,
                showJoiningDialog = false,
                taskScore = (it.taskScore + 20).coerceAtMost(100),
                recordScore = (it.recordScore + 15).coerceAtMost(100)
            )
        }
        logRegister(
            RegisterType.ATTENDANCE,
            "SM Charge Taken",
            "Assumed duty for Shift #${st.shiftNumber} at ${st.activeStation.name}. All roster & equipment checks completed."
        )
        logRegister(
            RegisterType.DIARY,
            "Shift Open — Duty Commenced",
            "Caution order noted. Weather: ${st.weather.label}. Electronic Interlocking normal."
        )
        viewModelScope.launch { repository.unlockAchievement("first_charge") }
        persistActiveShift()
        showBanner("Duty started! Monitor Train 13018 on the Control Room panel.")
    }

    // Points & Interlocking
    fun togglePoint(pointId: String) {
        val st = _ui.value
        val activeMovement = st.trains.any { it.status == TrainStatus.ENTERING || it.status == TrainStatus.DEPARTING }
        if (activeMovement) {
            audio.playSafetyErrorBuzz()
            _ui.update { it.copy(safetyScore = (it.safetyScore - 3).coerceAtLeast(0)) }
            showBanner("INTERLOCK LOCKED: Cannot move $pointId while train is crossing points!", isError = true)
            logRegister(RegisterType.OCCURRENCE, "Interlock Block on $pointId", "Attempted point throw during active train movement.")
            return
        }
        val sigCleared = st.signals.any { it.aspect != SignalAspect.RED }
        if (sigCleared) {
            audio.playSafetyErrorBuzz()
            showBanner("Set all cleared signals back to RED before throwing $pointId.", isError = true)
            return
        }
        audio.playPointLeverClack()
        val updated = st.points.map { p ->
            if (p.id == pointId) {
                val next = if (p.position == PointPosition.NORMAL) PointPosition.REVERSE else PointPosition.NORMAL
                p.copy(position = next)
            } else p
        }
        _ui.update { it.copy(points = updated) }
        val newPos = updated.first { it.id == pointId }.position
        val routeHint = if (newPos == PointPosition.NORMAL) "PF-1 Main Line" else "PF-2 Loop Line"
        showBanner("$pointId set to ${newPos.label} ($routeHint).")
    }

    fun toggleSignal(signalId: String) {
        val st = _ui.value
        val sig = st.signals.firstOrNull { it.id == signalId } ?: return

        // If already cleared, always allow setting back to RED (safe action!)
        if (sig.aspect != SignalAspect.RED) {
            audio.playPanelClick()
            _ui.update { s ->
                s.copy(signals = s.signals.map { if (it.id == signalId) it.copy(aspect = SignalAspect.RED) else it })
            }
            showBanner("${sig.label} restored to RED (Danger).")
            return
        }

        // Check active critical emergency lock
        if (sig.faultActive) {
            audio.playSafetyErrorBuzz()
            _ui.update { it.copy(safetyScore = (it.safetyScore - 4).coerceAtLeast(0)) }
            showBanner("${sig.label} FAULT ACTIVE: Complete emergency protocol first!", isError = true)
            return
        }
        if (st.activeEmergencyCount > 0 && st.emergencies.any { it.active && !it.resolved && it.severity == "CRITICAL" }) {
            audio.playSafetyErrorBuzz()
            _ui.update { it.copy(safetyScore = (it.safetyScore - 5).coerceAtLeast(0)) }
            showBanner("SAFETY HOLD: Critical emergency active. Protect all lines at RED!", isError = true)
            return
        }

        if (!sig.isStarter) {
            // Receiving a train via Home Signal
            val targetTrain = st.trains.firstOrNull {
                it.direction == sig.direction && (it.status == TrainStatus.APPROACHING || it.status == TrainStatus.AT_OUTER)
            }
            if (targetTrain == null) {
                audio.playSafetyErrorBuzz()
                showBanner("No ${sig.direction.name} train waiting for ${sig.label}.", isError = true)
                return
            }
            val occupied = st.trains.any {
                it.id != targetTrain.id &&
                    it.assignedPlatform == targetTrain.assignedPlatform &&
                    (it.status == TrainStatus.ENTERING || it.status == TrainStatus.ARRIVED || it.status == TrainStatus.DEPARTING)
            }
            if (occupied) {
                audio.playSafetyErrorBuzz()
                _ui.update { it.copy(safetyScore = (it.safetyScore - 8).coerceAtLeast(0)) }
                showBanner("CONFLICT PREVENTED: PF-${targetTrain.assignedPlatform} is currently OCCUPIED!", isError = true)
                logRegister(RegisterType.OCCURRENCE, "Signal Conflict Blocked", "Prevented clearing ${sig.label} into occupied PF-${targetTrain.assignedPlatform}.")
                return
            }
            val p101 = st.points.firstOrNull { it.id == "P101" }
            val requiredPos = if (targetTrain.assignedPlatform == 1) PointPosition.NORMAL else PointPosition.REVERSE
            if (p101 != null && p101.position != requiredPos) {
                audio.playSafetyErrorBuzz()
                _ui.update { it.copy(safetyScore = (it.safetyScore - 3).coerceAtLeast(0)) }
                showBanner("POINT MISMATCH: Set Point P101 to ${requiredPos.label} for PF-${targetTrain.assignedPlatform}!", isError = true)
                return
            }
            val aspect = if (st.weather == WeatherCondition.FOG || targetTrain.assignedPlatform == 2) {
                SignalAspect.YELLOW
            } else SignalAspect.GREEN

            audio.playSignalClearChime()
            _ui.update { s ->
                s.copy(
                    signals = s.signals.map { if (it.id == signalId) it.copy(aspect = aspect) else it },
                    trains = s.trains.map {
                        if (it.id == targetTrain.id) it.copy(
                            status = TrainStatus.ENTERING,
                            homeSignalCleared = true,
                            routeLocked = true,
                            positionFraction = if (it.direction == TrainDirection.DOWN) 0.10f else 0.90f
                        ) else it
                    },
                    taskScore = (s.taskScore + 10).coerceAtMost(100)
                )
            }
            logRegister(RegisterType.SIGNAL, "${sig.label} → ${aspect.label}", "Cleared reception route for ${targetTrain.number} to PF-${targetTrain.assignedPlatform}.")
            showBanner("${sig.label} cleared (${aspect.label}). ${targetTrain.number} entering PF-${targetTrain.assignedPlatform}!")
        } else {
            // Starter signal dispatching a train
            val pf = sig.platformTarget ?: 1
            val train = st.trains.firstOrNull { it.assignedPlatform == pf && it.status == TrainStatus.ARRIVED }
            if (train == null) {
                audio.playSafetyErrorBuzz()
                showBanner("No train waiting to depart from PF-$pf.", isError = true)
                return
            }
            val p102 = st.points.firstOrNull { it.id == "P102" }
            val requiredPos = if (pf == 1) PointPosition.NORMAL else PointPosition.REVERSE
            if (p102 != null && p102.position != requiredPos) {
                audio.playSafetyErrorBuzz()
                _ui.update { it.copy(safetyScore = (it.safetyScore - 3).coerceAtLeast(0)) }
                showBanner("POINT MISMATCH: Set Point P102 to ${requiredPos.label} to dispatch from PF-$pf!", isError = true)
                return
            }
            audio.playSignalClearChime()
            val aspect = if (st.weather == WeatherCondition.FOG) SignalAspect.DOUBLE_YELLOW else SignalAspect.GREEN
            _ui.update { s ->
                s.copy(
                    signals = s.signals.map { if (it.id == signalId) it.copy(aspect = aspect) else it },
                    trains = s.trains.map {
                        if (it.id == train.id) it.copy(
                            status = TrainStatus.DEPARTING,
                            starterSignalCleared = true
                        ) else it
                    },
                    taskScore = (s.taskScore + 10).coerceAtMost(100)
                )
            }
            logRegister(RegisterType.SIGNAL, "${sig.label} → ${aspect.label}", "Dispatched ${train.number} ${train.name} from PF-$pf.")
            showBanner("Starter cleared! ${train.number} ${train.name} departing PF-$pf.")
        }
    }

    // Train Operations
    fun assignPlatform(trainId: String, platform: Int) {
        audio.playPanelClick()
        val st = _ui.value
        val train = st.trains.firstOrNull { it.id == trainId } ?: return
        if (train.status != TrainStatus.SCHEDULED && train.status != TrainStatus.APPROACHING && train.status != TrainStatus.AT_OUTER) {
            showBanner("Cannot change platform after train has entered.", isError = true)
            return
        }
        _ui.update { s ->
            s.copy(trains = s.trains.map { if (it.id == trainId) it.copy(assignedPlatform = platform) else it })
        }
        showBanner("${train.number} assigned to Platform $platform. Announce platform change if delayed.")
    }

    fun logTrainArrival(trainId: String) {
        val st = _ui.value
        val train = st.trains.firstOrNull { it.id == trainId } ?: return
        if (train.arrLogged) return
        audio.playPanelClick()
        _ui.update { s ->
            s.copy(
                trains = s.trains.map { if (it.id == trainId) it.copy(arrLogged = true) else it },
                recordScore = (s.recordScore + 14).coerceAtMost(100),
                taskScore = (s.taskScore + 8).coerceAtMost(100)
            )
        }
        logRegister(
            RegisterType.ARRIVAL,
            "${train.number} Arrived PF-${train.assignedPlatform}",
            "${train.name} arrived at ${st.formattedSimTime} (Delay: ${train.delayMinutes}m)."
        )
        showBanner("Arrival logged in Train Arrival Register for ${train.number}.")
    }

    fun logTrainDeparture(trainId: String) {
        val st = _ui.value
        val train = st.trains.firstOrNull { it.id == trainId } ?: return
        if (train.depLogged) return
        audio.playPanelClick()
        _ui.update { s ->
            s.copy(
                trains = s.trains.map {
                    if (it.id == trainId) it.copy(depLogged = true, actualDepMin = st.shiftMinute) else it
                },
                recordScore = (s.recordScore + 14).coerceAtMost(100),
                taskScore = (s.taskScore + 8).coerceAtMost(100)
            )
        }
        logRegister(
            RegisterType.DEPARTURE,
            "${train.number} Departed PF-${train.assignedPlatform}",
            "${train.name} departed at ${st.formattedSimTime}."
        )
        showBanner("Departure logged in Train Departure Register for ${train.number}.")
    }

    // Communication Centre
    fun acknowledgeComm(messageId: String, reply: String) {
        audio.playPanelClick()
        val st = _ui.value
        val msg = st.comms.firstOrNull { it.id == messageId } ?: return
        _ui.update { s ->
            s.copy(
                comms = s.comms.map {
                    if (it.id == messageId) it.copy(acknowledged = true, replySelected = reply) else it
                },
                ringingMessageId = if (s.ringingMessageId == messageId) null else s.ringingMessageId,
                commScore = (s.commScore + 18).coerceAtMost(100)
            )
        }
        logRegister(
            RegisterType.MESSAGE,
            "Reply to ${msg.senderRole}",
            "Subject: ${msg.subject} | Response: $reply"
        )
        showBanner("Message acknowledged and recorded in Message Register.")
    }

    fun dismissRingingBanner() {
        _ui.update { it.copy(ringingMessageId = null, activeTab = ControlTab.COMMS) }
    }

    // Public Announcements (English, Bengali, Hindi + TTS!)
    fun updateAnnouncementDraft(trainId: String?, type: String, lang: AppLanguage) {
        _ui.update {
            it.copy(
                selectedAnnouncementTrainId = trainId,
                selectedAnnouncementType = type,
                selectedAnnouncementLang = lang
            )
        }
    }

    fun broadcastAnnouncement() {
        val st = _ui.value
        val train = st.trains.firstOrNull { it.id == st.selectedAnnouncementTrainId } ?: st.trains.firstOrNull()
        val text = LocalizedStrings.buildAnnouncementText(
            language = st.selectedAnnouncementLang,
            type = st.selectedAnnouncementType,
            trainNumber = train?.number ?: "13018",
            trainName = train?.name ?: "Express Special",
            platform = train?.assignedPlatform ?: 1,
            delayMinutes = train?.delayMinutes ?: 10,
            stationName = st.activeStation.name
        )
        audio.announce(text, st.selectedAnnouncementLang)
        val newCount = st.announcementsCount + 1
        val newLangs = st.announcedLanguages + st.selectedAnnouncementLang.code
        _ui.update { s ->
            s.copy(
                announcementsCount = newCount,
                announcedLanguages = newLangs,
                passengerScore = (s.passengerScore + 16).coerceAtMost(100),
                trains = if (train != null) s.trains.map { t ->
                    if (t.id == train.id) {
                        when (st.selectedAnnouncementType) {
                            "ARRIVAL" -> t.copy(announcedArrival = true)
                            "DEPARTURE" -> t.copy(announcedDeparture = true)
                            else -> t
                        }
                    } else t
                } else s.trains
            )
        }
        logRegister(
            RegisterType.DIARY,
            "PA Broadcast (${st.selectedAnnouncementLang.code}) — ${st.selectedAnnouncementType}",
            text.take(120)
        )
        viewModelScope.launch {
            if (newCount >= 3) repository.unlockAchievement("voice_of_station")
            if (newLangs.size >= 3) repository.unlockAchievement("polyglot")
        }
        showBanner("Broadcasting ${st.selectedAnnouncementLang.nativeLabel} announcement over station PA...")
    }

    // Passenger Services
    fun resolvePassengerRequest(requestId: String, resolution: String) {
        audio.playPanelClick()
        val st = _ui.value
        val req = st.passengerRequests.firstOrNull { it.id == requestId } ?: return
        _ui.update { s ->
            s.copy(
                passengerRequests = s.passengerRequests.map {
                    if (it.id == requestId) it.copy(resolved = true, resolutionNote = resolution) else it
                },
                passengerScore = (s.passengerScore + 22).coerceAtMost(100)
            )
        }
        logRegister(
            RegisterType.COMPLAINT,
            "${req.category}: ${req.title}",
            "Resolved on PF-${req.platform} — $resolution"
        )
        showBanner("Passenger request resolved and logged.")
    }

    // Staff & Facilities
    fun verifyStaffAttendance(staffId: String) {
        audio.playPanelClick()
        val st = _ui.value
        val member = st.staff.firstOrNull { it.id == staffId } ?: return
        _ui.update { s ->
            s.copy(
                staff = s.staff.map {
                    if (it.id == staffId) it.copy(attendanceVerified = true, present = true, status = "Verified On Duty") else it
                },
                managementScore = (s.managementScore + 12).coerceAtMost(100)
            )
        }
        logRegister(RegisterType.ATTENDANCE, "Staff Verified: ${member.name}", "${member.role} verified for watch ${member.shift}.")
    }

    fun requestMaintenance(facilityId: String) {
        audio.playSignalClearChime()
        val st = _ui.value
        val fac = st.facilities.firstOrNull { it.id == facilityId } ?: return
        _ui.update { s ->
            s.copy(
                facilities = s.facilities.map {
                    if (it.id == facilityId) it.copy(
                        maintenanceRequested = true,
                        operational = true,
                        conditionPercent = 96,
                        note = "Maintenance dispatched & restored"
                    ) else it
                },
                managementScore = (s.managementScore + 18).coerceAtMost(100)
            )
        }
        logRegister(RegisterType.EQUIPMENT, "Maint: ${fac.name}", "Inspection raised & service restored to 96%.")
        showBanner("${fac.name} maintenance completed.")
    }

    // Emergencies
    fun completeEmergencyStep(incidentId: String, stepId: String) {
        audio.playPanelClick()
        val st = _ui.value
        val incident = st.emergencies.firstOrNull { it.id == incidentId } ?: return
        val nextSteps = incident.steps.map {
            if (it.id == stepId) it.copy(completed = true) else it
        }
        val allDone = nextSteps.all { it.completed }
        _ui.update { s ->
            s.copy(
                emergencies = s.emergencies.map {
                    if (it.id == incidentId) it.copy(steps = nextSteps, resolved = allDone, active = !allDone) else it
                },
                safetyScore = (s.safetyScore + if (allDone) 6 else 1).coerceAtMost(100),
                taskScore = (s.taskScore + if (allDone) 18 else 4).coerceAtMost(100),
                signals = if (allDone) s.signals.map { it.copy(faultActive = false) } else s.signals
            )
        }
        if (allDone) {
            audio.playSignalClearChime()
            logRegister(RegisterType.OCCURRENCE, "Emergency Resolved: ${incident.code}", "${incident.title} cleared after completing all safety steps.")
            viewModelScope.launch { repository.unlockAchievement("emergency_hero") }
            showBanner("${incident.title} safely resolved! Signals restored to normal.")
        }
    }

    // Manual Register Entry
    fun addManualRegisterEntry(type: RegisterType, summary: String, details: String) {
        if (summary.isBlank()) return
        audio.playPanelClick()
        logRegister(type, summary.trim(), details.trim().ifEmpty { "Manual Station Master entry." })
        _ui.update { it.copy(recordScore = (it.recordScore + 12).coerceAtMost(100)) }
        showBanner("Saved to ${type.displayName} Register.")
    }

    private fun logRegister(type: RegisterType, summary: String, details: String) {
        val st = _ui.value
        viewModelScope.launch {
            repository.addRegisterEntry(
                registerType = type.code,
                stationId = st.activeStation.id,
                simTime = st.formattedSimTime,
                referenceNo = "${st.activeStation.code}-${st.shiftMinute.toString().padStart(3, '0')}",
                summary = summary,
                details = details,
                officerName = st.profile.name
            )
            if (st.registers.size >= 5) {
                repository.unlockAchievement("master_clerk")
            }
        }
    }

    // Handover & Shift Completion
    fun updateHandoverRemarks(text: String) {
        _ui.update { it.copy(handoverRemarks = text) }
    }

    fun completeShiftHandover() {
        val st = _ui.value
        val handoverScore = if (st.handoverRemarks.trim().length >= 10) 95 else 75
        // Safety is weighted highest (35%)!
        val total = (
            st.safetyScore * 0.35f +
            st.taskScore.coerceAtLeast(30) * 0.15f +
            st.commScore.coerceAtLeast(25) * 0.10f +
            st.passengerScore.coerceAtLeast(25) * 0.10f +
            st.recordScore.coerceAtLeast(30) * 0.10f +
            st.managementScore.coerceAtLeast(30) * 0.05f +
            st.timeScore * 0.05f +
            handoverScore * 0.10f
        ).toInt().coerceIn(0, 100)

        val stars = when {
            total >= 88 -> 5
            total >= 75 -> 4
            total >= 62 -> 3
            total >= 48 -> 2
            else -> 1
        }
        val xpEarned = 80 + total * 2 + if (st.safetyScore >= 95) 60 else 0
        val newXp = st.profile.totalXp + xpEarned
        val newRank = StationDataCatalog.rankForXp(newXp)
        val unlockedBefore = st.profile.unlockedStationIds.split(",").filter { it.isNotBlank() }.toMutableSet()
        var newlyUnlockedStation: String? = null
        StationDataCatalog.stations.forEach { station ->
            if (newXp >= station.unlockXp && !unlockedBefore.contains(station.id)) {
                unlockedBefore.add(station.id)
                newlyUnlockedStation = station.name
            }
        }

        val report = DutyReport(
            stationName = st.activeStation.name,
            gameMode = st.gameMode.title,
            safetyScore = st.safetyScore,
            taskScore = st.taskScore.coerceAtLeast(30),
            commScore = st.commScore.coerceAtLeast(25),
            passengerScore = st.passengerScore.coerceAtLeast(25),
            recordScore = st.recordScore.coerceAtLeast(30),
            managementScore = st.managementScore.coerceAtLeast(30),
            timeScore = st.timeScore,
            handoverScore = handoverScore,
            totalScore = total,
            stars = stars,
            xpEarned = xpEarned,
            newRank = newRank.title,
            unlockedStationName = newlyUnlockedStation
        )

        audio.playSignalClearChime()
        viewModelScope.launch {
            repository.addRegisterEntry(
                registerType = RegisterType.HANDOVER.code,
                stationId = st.activeStation.id,
                simTime = st.formattedSimTime,
                referenceNo = "HO-${st.shiftNumber}",
                summary = "Shift #${st.shiftNumber} Handover Signed",
                details = st.handoverRemarks.ifBlank { "All trains accounted for; station handed over safely." },
                officerName = st.profile.name
            )
            repository.addDutyHistory(
                DutyHistoryEntity(
                    stationId = st.activeStation.id,
                    stationName = st.activeStation.name,
                    gameMode = st.gameMode.title,
                    totalScore = total,
                    safetyScore = st.safetyScore,
                    punctualityScore = st.timeScore,
                    commScore = report.commScore,
                    passengerScore = report.passengerScore,
                    recordScore = report.recordScore,
                    handoverScore = handoverScore,
                    stars = stars,
                    xpEarned = xpEarned,
                    rankTitle = newRank.title
                )
            )
            val prevAvg = st.profile.safetyScoreAvg
            val prevCount = st.profile.shiftsCompleted
            val nextAvg = ((prevAvg * prevCount) + st.safetyScore) / (prevCount + 1)
            repository.saveProfile(
                st.profile.copy(
                    totalXp = newXp,
                    shiftsCompleted = prevCount + 1,
                    bestScore = maxOf(st.profile.bestScore, total),
                    safetyScoreAvg = nextAvg,
                    unlockedStationIds = unlockedBefore.joinToString(",")
                )
            )
            repository.unlockAchievement("first_shift")
            if (st.safetyScore >= 95) repository.unlockAchievement("zero_spad")
            repository.clearActiveShift()
        }

        _ui.update {
            it.copy(
                clockSpeed = 0,
                lastReport = report,
                screen = AppScreen.DUTY_REPORT
            )
        }
    }

    // Training Academy
    fun completeTrainingLesson(lesson: TrainingLesson) {
        audio.playSignalClearChime()
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            val done = current.completedLessons.split(",").filter { it.isNotBlank() }.toMutableSet()
            val certs = current.certificatesEarned.split(",").filter { it.isNotBlank() }.toMutableSet()
            val isNew = done.add(lesson.id)
            certs.add(lesson.certificateTitle)
            repository.saveProfile(
                current.copy(
                    totalXp = current.totalXp + if (isNew) 75 else 15,
                    completedLessons = done.joinToString(","),
                    certificatesEarned = certs.joinToString(",")
                )
            )
            if (done.size >= StationDataCatalog.trainingLessons.size) {
                repository.unlockAchievement("academy_grad")
            }
        }
        showBanner("Passed: ${lesson.certificateTitle}! Certificate awarded.")
    }

    private fun persistActiveShift() {
        val st = _ui.value
        val mask = st.joiningDutyItems.fold(0) { acc, item ->
            if (item.completed) acc or (1 shl item.bitIndex) else acc
        }
        viewModelScope.launch {
            repository.saveActiveShift(
                ActiveShiftEntity(
                    stationId = st.activeStation.id,
                    gameMode = st.gameMode.name,
                    shiftNumber = st.shiftNumber,
                    shiftMinute = st.shiftMinute,
                    startHour = st.startHour,
                    joiningDutyDoneMask = mask,
                    dutyStarted = st.dutyStarted,
                    handoverRemarks = st.handoverRemarks,
                    safetyScore = st.safetyScore,
                    taskScore = st.taskScore,
                    commScore = st.commScore,
                    passengerScore = st.passengerScore,
                    recordScore = st.recordScore,
                    managementScore = st.managementScore,
                    timeScore = st.timeScore,
                    savedStateBlob = ""
                )
            )
        }
    }

    fun showBanner(message: String, isError: Boolean = false) {
        bannerJob?.cancel()
        _ui.update { it.copy(bannerMessage = message, bannerIsError = isError) }
        bannerJob = viewModelScope.launch {
            delay(4200L)
            _ui.update { it.copy(bannerMessage = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
