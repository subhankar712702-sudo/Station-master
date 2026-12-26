package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.StationMasterViewModel
import com.example.localization.LocalizedStrings
import com.example.model.AppScreen
import com.example.model.ControlTab
import com.example.model.GameMode
import com.example.ui.screens.*
import com.example.ui.theme.*

private data class RailTabItem(
    val tab: ControlTab,
    val label: String,
    val icon: ImageVector,
    val badge: Int = 0,
    val alertColor: Color = SignalRed
)

@Composable
fun StationMasterApp(viewModel: StationMasterViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val strings = LocalizedStrings.forLanguage(ui.language)

    // Handle Android Back button cleanly across all secondary screens & tabs
    BackHandler(enabled = ui.screen != AppScreen.MAIN_MENU) {
        when {
            ui.showJoiningDialog -> viewModel.openJoiningDialog(false)
            ui.screen == AppScreen.CONTROL_ROOM && ui.activeTab != ControlTab.DASHBOARD ->
                viewModel.selectTab(ControlTab.DASHBOARD)
            else -> viewModel.navigate(AppScreen.MAIN_MENU)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(RailNavyVoid)) {
        when (ui.screen) {
            AppScreen.MAIN_MENU -> MainMenuScreen(
                ui = ui,
                onSelectLanguage = viewModel::setLanguage,
                onStartCareer = { viewModel.startNewSession(ui.activeStation.id, GameMode.CAREER) },
                onContinue = viewModel::continueSavedSession,
                onOpenMode = { mode -> viewModel.startNewSession(ui.activeStation.id, mode) },
                onNavigate = viewModel::navigate
            )

            AppScreen.STATION_SELECTION -> StationSelectionScreen(
                ui = ui,
                onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                onLaunchStation = viewModel::startNewSession
            )

            AppScreen.TRAINING_ACADEMY -> TrainingAcademyScreen(
                ui = ui,
                onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                onCompleteLesson = viewModel::completeTrainingLesson
            )

            AppScreen.CAREER_PROFILE -> CareerProfileScreen(
                ui = ui,
                onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                onUpdateName = viewModel::updatePlayerName
            )

            AppScreen.ACHIEVEMENTS -> AchievementsScreen(
                ui = ui,
                onBack = { viewModel.navigate(AppScreen.MAIN_MENU) }
            )

            AppScreen.SETTINGS -> SettingsScreen(
                ui = ui,
                onBack = { viewModel.navigate(AppScreen.MAIN_MENU) },
                onSelectLanguage = viewModel::setLanguage,
                onToggleSound = viewModel::toggleSound,
                onSelectWeather = viewModel::setWeatherPreference
            )

            AppScreen.ABOUT -> AboutScreen(
                onBack = { viewModel.navigate(AppScreen.MAIN_MENU) }
            )

            AppScreen.DUTY_REPORT -> {
                val report = ui.lastReport
                if (report != null) {
                    DutyReportScreen(
                        report = report,
                        onReturnMenu = { viewModel.navigate(AppScreen.MAIN_MENU) },
                        onStartNextShift = { viewModel.startNewSession(ui.activeStation.id, GameMode.CAREER) }
                    )
                } else {
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        viewModel.navigate(AppScreen.MAIN_MENU)
                    }
                }
            }

            AppScreen.CONTROL_ROOM -> {
                val railItems = listOf(
                    RailTabItem(ControlTab.DASHBOARD, strings.navDashboard, Icons.Rounded.Dashboard),
                    RailTabItem(ControlTab.TRAINS, strings.navTrains, Icons.Rounded.Train),
                    RailTabItem(ControlTab.TRACK_SIGNALS, strings.navTrackSignals, Icons.Rounded.AltRoute),
                    RailTabItem(ControlTab.COMMS, strings.navComms, Icons.Rounded.PhoneInTalk, ui.pendingCommsCount, SignalAmber),
                    RailTabItem(ControlTab.ANNOUNCE, strings.navAnnounce, Icons.Rounded.Campaign),
                    RailTabItem(ControlTab.PASSENGERS, strings.navPassengers, Icons.Rounded.SupportAgent, ui.pendingPassengerCount, TelemetryCyan),
                    RailTabItem(ControlTab.REGISTERS, strings.navRegisters, Icons.Rounded.MenuBook),
                    RailTabItem(ControlTab.STAFF_FACILITIES, strings.navStaffFacilities, Icons.Rounded.Groups),
                    RailTabItem(ControlTab.EMERGENCIES, strings.navEmergencies, Icons.Rounded.WarningAmber, ui.activeEmergencyCount, SignalRed),
                    RailTabItem(ControlTab.HANDOVER, strings.navHandover, Icons.Rounded.AssignmentTurnedIn)
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    // Persistent compact Control Room Navigation Rail
                    Column(
                        modifier = Modifier
                            .width(86.dp)
                            .fillMaxHeight()
                            .background(RailNavyDark)
                            .border(width = 1.dp, color = PanelDivider),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Station code & live LED clock header
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RailNavyVoid)
                                .clickable { viewModel.navigate(AppScreen.MAIN_MENU) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = ui.activeStation.code,
                                style = MaterialTheme.typography.labelLarge,
                                color = RailBrassGold
                            )
                            Text(
                                text = ui.formattedSimTime,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                color = SignalGreen
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(railItems, key = { it.tab.name }) { item ->
                                val selected = ui.activeTab == item.tab
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) RailBrassGold.copy(alpha = 0.2f) else Color.Transparent)
                                        .clickable { viewModel.selectTab(item.tab) }
                                        .padding(vertical = 6.dp, horizontal = 2.dp)
                                        .testTag("rail_tab_${item.tab.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.label,
                                                tint = if (selected) RailBrassGold else if (item.badge > 0 && item.tab == ControlTab.EMERGENCIES) SignalRed else RailMutedText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (item.badge > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = 6.dp, y = (-4).dp)
                                                        .clip(CircleShape)
                                                        .background(item.alertColor),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = item.badge.toString(),
                                                        color = RailNavyVoid,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = if (selected) RailBrassGold else RailMutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Return to Menu button
                        IconButton(
                            onClick = { viewModel.navigate(AppScreen.MAIN_MENU) },
                            modifier = Modifier.testTag("rail_home_btn")
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = strings.mainMenu, tint = RailMutedText)
                        }
                    }

                    // Active Control Room Screen Content
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (ui.activeTab) {
                            ControlTab.DASHBOARD -> ControlRoomDashboardScreen(
                                ui = ui,
                                onSelectTab = viewModel::selectTab,
                                onOpenJoiningDuty = { viewModel.openJoiningDialog(true) },
                                onSetClockSpeed = viewModel::setClockSpeed
                            )
                            ControlTab.TRAINS -> TrainManagementScreen(
                                ui = ui,
                                onAssignPlatform = viewModel::assignPlatform,
                                onLogArrival = viewModel::logTrainArrival,
                                onLogDeparture = viewModel::logTrainDeparture,
                                onOpenTrackPanel = { viewModel.selectTab(ControlTab.TRACK_SIGNALS) },
                                onOpenAnnounce = { trainId ->
                                    viewModel.updateAnnouncementDraft(trainId, "ARRIVAL", ui.language)
                                    viewModel.selectTab(ControlTab.ANNOUNCE)
                                }
                            )
                            ControlTab.TRACK_SIGNALS -> TrackSignalScreen(
                                ui = ui,
                                onTogglePoint = viewModel::togglePoint,
                                onToggleSignal = viewModel::toggleSignal
                            )
                            ControlTab.COMMS -> CommunicationScreen(
                                ui = ui,
                                onAcknowledge = viewModel::acknowledgeComm
                            )
                            ControlTab.ANNOUNCE -> AnnouncementScreen(
                                ui = ui,
                                onUpdateDraft = viewModel::updateAnnouncementDraft,
                                onBroadcast = viewModel::broadcastAnnouncement
                            )
                            ControlTab.PASSENGERS -> PassengerServicesScreen(
                                ui = ui,
                                onResolve = viewModel::resolvePassengerRequest
                            )
                            ControlTab.REGISTERS -> RegistersScreen(
                                ui = ui,
                                onAddManualEntry = viewModel::addManualRegisterEntry
                            )
                            ControlTab.STAFF_FACILITIES -> StaffFacilityScreen(
                                ui = ui,
                                onVerifyStaff = viewModel::verifyStaffAttendance,
                                onRequestMaintenance = viewModel::requestMaintenance
                            )
                            ControlTab.EMERGENCIES -> EmergencyCentreScreen(
                                ui = ui,
                                onCompleteStep = viewModel::completeEmergencyStep
                            )
                            ControlTab.HANDOVER -> DutyHandoverScreen(
                                ui = ui,
                                onUpdateRemarks = viewModel::updateHandoverRemarks,
                                onCompleteHandover = viewModel::completeShiftHandover
                            )
                        }
                    }
                }

                // Joining Duty Modal
                if (ui.showJoiningDialog) {
                    JoiningDutyDialog(
                        ui = ui,
                        onCheckStep = viewModel::toggleJoiningDutyStep,
                        onBeginOperations = viewModel::completeJoiningDuty,
                        onDismiss = { viewModel.openJoiningDialog(false) }
                    )
                }
            }
        }

        // Global Ringing Control Phone quick notification
        AnimatedVisibility(
            visible = ui.ringingMessageId != null && ui.screen == AppScreen.CONTROL_ROOM && ui.activeTab != ControlTab.COMMS,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 60.dp, end = 16.dp)
        ) {
            Surface(
                color = RailBrassGold,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clickable { viewModel.dismissRingingBanner() }
                    .testTag("ringing_phone_toast")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.RingVolume, contentDescription = null, tint = RailNavyVoid)
                    Text("Incoming Call — Tap to Answer", style = MaterialTheme.typography.labelLarge, color = RailNavyVoid)
                }
            }
        }

        // Global Feedback / Safety Banner
        AnimatedVisibility(
            visible = ui.bannerMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 14.dp, start = 100.dp, end = 24.dp)
        ) {
            Surface(
                color = if (ui.bannerIsError) SignalRedDark else RailNavyElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.border(
                    1.dp,
                    if (ui.bannerIsError) SignalRed else RailBrassGold,
                    RoundedCornerShape(10.dp)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (ui.bannerIsError) Icons.Rounded.ErrorOutline else Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (ui.bannerIsError) SignalRed else RailBrassGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = ui.bannerMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = RailCreamText
                    )
                }
            }
        }
    }
}
