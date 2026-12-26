package com.example.model

enum class AppScreen {
    MAIN_MENU,
    CONTROL_ROOM,
    STATION_SELECTION,
    TRAINING_ACADEMY,
    CAREER_PROFILE,
    ACHIEVEMENTS,
    SETTINGS,
    ABOUT,
    DUTY_REPORT
}

enum class ControlTab {
    DASHBOARD,
    TRAINS,
    TRACK_SIGNALS,
    COMMS,
    ANNOUNCE,
    PASSENGERS,
    REGISTERS,
    STAFF_FACILITIES,
    EMERGENCIES,
    HANDOVER
}

enum class GameMode(val title: String, val badge: String) {
    CAREER("Career Mode", "CAREER"),
    FULL_DUTY("Full Duty Shift", "8 HR SHIFT"),
    FREE_PLAY("Free Play", "SANDBOX"),
    EMERGENCY_TRAINING("Emergency Drill", "DRILL"),
    NIGHT_SHIFT("Night Shift", "22:00–06:00"),
    JUNCTION_CHALLENGE("Junction Challenge", "ADVANCED")
}

enum class WeatherCondition(val label: String) {
    CLEAR("Clear"),
    RAIN("Monsoon Rain"),
    FOG("Dense Fog")
}

enum class SignalAspect(val label: String) {
    RED("Danger (Red)"),
    YELLOW("Caution (Yellow)"),
    DOUBLE_YELLOW("Attention (2x Yellow)"),
    GREEN("Proceed (Green)")
}

enum class PointPosition(val label: String) {
    NORMAL("NORMAL"),
    REVERSE("REVERSE")
}

enum class TrainDirection { UP, DOWN }

enum class TrainType(val label: String) {
    PASSENGER("Passenger"),
    EMU_LOCAL("EMU Local"),
    EXPRESS("Express"),
    SUPERFAST("Superfast"),
    GOODS("Freight / Goods"),
    PARCEL("Parcel Special")
}

enum class TrainStatus(val label: String) {
    SCHEDULED("Scheduled"),
    APPROACHING("Approaching"),
    AT_OUTER("At Outer Signal"),
    ENTERING("Entering PF"),
    ARRIVED("At Platform"),
    DEPARTING("Departing"),
    DEPARTED("Departed"),
    CANCELLED("Cancelled")
}

data class StationSpec(
    val id: String,
    val code: String,
    val name: String,
    val zone: String,
    val category: String,
    val platforms: Int,
    val trainCount: Int,
    val unlockXp: Int,
    val level: Int,
    val description: String,
    val isNightFriendly: Boolean = true
)

data class CareerRank(
    val level: Int,
    val title: String,
    val minXp: Int
)

data class TrainState(
    val id: String,
    val number: String,
    val name: String,
    val origin: String,
    val destination: String,
    val type: TrainType,
    val direction: TrainDirection,
    val scheduledArrMin: Int, // minutes from shift start
    val scheduledDepMin: Int,
    val assignedPlatform: Int,
    val delayMinutes: Int = 0,
    val status: TrainStatus = TrainStatus.SCHEDULED,
    val actualArrMin: Int? = null,
    val actualDepMin: Int? = null,
    val routeLocked: Boolean = false,
    val homeSignalCleared: Boolean = false,
    val starterSignalCleared: Boolean = false,
    val announcedArrival: Boolean = false,
    val announcedDeparture: Boolean = false,
    val arrLogged: Boolean = false,
    val depLogged: Boolean = false,
    val positionFraction: Float = -0.35f, // -0.35 (left offscreen) .. 0.5 (platform) .. 1.35 (right offscreen)
    val locoColorHex: Long = 0xFF2563EB,
    val coachCount: Int = 6
)

data class TrackPoint(
    val id: String,
    val label: String,
    val position: PointPosition = PointPosition.NORMAL,
    val lockedByRoute: Boolean = false,
    val faultActive: Boolean = false
)

data class RailwaySignal(
    val id: String,
    val label: String,
    val direction: TrainDirection,
    val platformTarget: Int?, // null for main line home
    val aspect: SignalAspect = SignalAspect.RED,
    val isStarter: Boolean = false,
    val faultActive: Boolean = false
)

data class CommMessage(
    val id: String,
    val senderRole: String,
    val senderName: String,
    val simTime: String,
    val subject: String,
    val body: String,
    val isIncoming: Boolean = true,
    val requiresAck: Boolean = true,
    val acknowledged: Boolean = false,
    val quickReplies: List<String> = emptyList(),
    val replySelected: String? = null
)

data class PassengerRequest(
    val id: String,
    val simTime: String,
    val category: String,
    val platform: Int,
    val title: String,
    val description: String,
    val priority: String, // NORMAL, HIGH, URGENT
    val resolved: Boolean = false,
    val resolutionNote: String = ""
)

data class StaffMember(
    val id: String,
    val name: String,
    val role: String,
    val shift: String,
    val present: Boolean = true,
    val attendanceVerified: Boolean = false,
    val status: String = "On Duty"
)

data class FacilityItem(
    val id: String,
    val name: String,
    val category: String,
    val operational: Boolean = true,
    val conditionPercent: Int = 95,
    val maintenanceRequested: Boolean = false,
    val note: String = "Operating normally"
)

data class EmergencyStep(
    val id: String,
    val label: String,
    val instruction: String,
    val completed: Boolean = false,
    val safetyCritical: Boolean = true
)

data class EmergencyIncident(
    val id: String,
    val code: String,
    val title: String,
    val severity: String, // WARNING, CRITICAL
    val description: String,
    val simTime: String,
    val steps: List<EmergencyStep>,
    val active: Boolean = true,
    val resolved: Boolean = false
)

data class JoiningDutyItem(
    val bitIndex: Int,
    val title: String,
    val detail: String,
    val completed: Boolean = false
)

data class TrainingLesson(
    val id: String,
    val title: String,
    val category: String,
    val durationMin: Int,
    val summary: String,
    val keyPoints: List<String>,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val certificateTitle: String
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int
)

data class DutyReport(
    val stationName: String,
    val gameMode: String,
    val safetyScore: Int,
    val taskScore: Int,
    val commScore: Int,
    val passengerScore: Int,
    val recordScore: Int,
    val managementScore: Int,
    val timeScore: Int,
    val handoverScore: Int,
    val totalScore: Int,
    val stars: Int,
    val xpEarned: Int,
    val newRank: String,
    val unlockedStationName: String?
)

enum class RegisterType(val code: String, val displayName: String) {
    DIARY("DIARY", "Station Diary"),
    ARRIVAL("ARRIVAL", "Train Arrival"),
    DEPARTURE("DEPARTURE", "Train Departure"),
    SIGNAL("SIGNAL", "Train Signal"),
    MESSAGE("MESSAGE", "Message"),
    OCCURRENCE("OCCURRENCE", "Occurrence"),
    COMPLAINT("COMPLAINT", "Complaint"),
    EQUIPMENT("EQUIPMENT", "Equipment Failure"),
    HANDOVER("HANDOVER", "Duty Handover"),
    ATTENDANCE("ATTENDANCE", "Staff Attendance")
}
