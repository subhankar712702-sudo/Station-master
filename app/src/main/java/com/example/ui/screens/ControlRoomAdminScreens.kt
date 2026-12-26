package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.StationUiState
import com.example.model.DutyReport
import com.example.ui.components.MetricChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun StaffFacilityScreen(
    ui: StationUiState,
    onVerifyStaff: (String) -> Unit,
    onRequestMaintenance: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyVoid)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Staff Attendance & Duty Roster
        Column(modifier = Modifier.weight(0.48f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Staff Attendance & Roster", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ui.staff, key = { it.id }) { member ->
                    Surface(
                        color = RailNavySurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, PanelDivider, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RailCreamText)
                                Text("${member.role} · ${member.shift}", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                                Text(member.status, style = MaterialTheme.typography.labelSmall, color = if (member.present) SignalGreen else SignalAmber)
                            }
                            if (!member.attendanceVerified) {
                                Button(
                                    onClick = { onVerifyStaff(member.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryCyan, contentColor = RailNavyVoid),
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Verify", style = MaterialTheme.typography.labelLarge) }
                            } else {
                                Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = SignalGreen)
                            }
                        }
                    }
                }
            }
        }

        // Right: Station Facilities Monitor
        Column(modifier = Modifier.weight(0.52f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Station Facilities & Equipment", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ui.facilities, key = { it.id }) { fac ->
                    Surface(
                        color = RailNavySurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (!fac.operational) SignalAmber else PanelDivider, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(fac.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RailCreamText)
                                    StatusBadge(
                                        text = "${fac.conditionPercent}%",
                                        color = if (fac.operational) SignalGreen else SignalAmber
                                    )
                                }
                                Text("${fac.category} · ${fac.note}", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                            }
                            if (!fac.operational || fac.conditionPercent < 85) {
                                Button(
                                    onClick = { onRequestMaintenance(fac.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = RailNavyVoid),
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Repair", style = MaterialTheme.typography.labelLarge) }
                            } else {
                                StatusBadge("OK", SignalGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyCentreScreen(
    ui: StationUiState,
    onCompleteStep: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyVoid)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Emergency Response Centre", style = MaterialTheme.typography.headlineMedium, color = SignalRed)
                Text("Educational Simulation Scenarios · Safety ALWAYS Overrides Punctuality", style = MaterialTheme.typography.labelMedium, color = RailMutedText)
            }
            StatusBadge(
                text = if (ui.activeEmergencyCount > 0) "${ui.activeEmergencyCount} ACTIVE" else "ALL CLEAR",
                color = if (ui.activeEmergencyCount > 0) SignalRed else SignalGreen
            )
        }

        if (ui.emergencies.isEmpty()) {
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SignalGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(44.dp))
                    Column {
                        Text("No Active Emergency Incidents", style = MaterialTheme.typography.titleLarge, color = SignalGreen)
                        Text(
                            "All tracks, signalling, and station zones are operating normally. Live incidents may occur during Career/Full Duty shifts, or launch Emergency Training from the Main Menu to practice.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RailMutedText
                        )
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ui.emergencies, key = { it.id }) { incident ->
                    Surface(
                        color = if (incident.resolved) RailNavySurface else SignalRedDark.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.5.dp,
                                if (incident.resolved) SignalGreen.copy(alpha = 0.55f) else SignalRed,
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(incident.code, if (incident.resolved) SignalGreen else SignalRed)
                                    Text(incident.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = RailCreamText)
                                }
                                StatusBadge(
                                    text = if (incident.resolved) "RESOLVED" else incident.severity,
                                    color = if (incident.resolved) SignalGreen else SignalRed
                                )
                            }
                            Text(incident.description, style = MaterialTheme.typography.bodySmall, color = RailMutedText)

                            incident.steps.forEachIndexed { idx, step ->
                                Surface(
                                    color = if (step.completed) SignalGreen.copy(alpha = 0.14f) else RailNavySurface,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, if (step.completed) SignalGreen else PanelDivider, RoundedCornerShape(10.dp))
                                        .clickable(enabled = !step.completed) { onCompleteStep(incident.id, step.id) }
                                        .testTag("em_step_${incident.id}_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (step.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (step.completed) SignalGreen else SignalAmber,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${idx + 1}. ${step.label}", style = MaterialTheme.typography.titleSmall, color = RailCreamText)
                                            Text(step.instruction, style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DutyHandoverScreen(
    ui: StationUiState,
    onUpdateRemarks: (String) -> Unit,
    onCompleteHandover: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyVoid)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Duty Handover & Shift Sign-Off", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricChip("SAFETY", "${ui.safetyScore}%", if (ui.safetyScore >= 90) SignalGreen else SignalAmber, Modifier.weight(1f))
            MetricChip("TASKS", "${ui.taskScore}%", TelemetryCyan, Modifier.weight(1f))
            MetricChip("COMMS", "${ui.commScore}%", TelemetryCyan, Modifier.weight(1f))
            MetricChip("PASSENGERS", "${ui.passengerScore}%", RailBrassGold, Modifier.weight(1f))
            MetricChip("RECORDS", "${ui.recordScore}%", SignalGreen, Modifier.weight(1f))
            MetricChip("SHIFT TIME", ui.formattedSimTime, RailCreamText, Modifier.weight(1f))
        }

        Surface(
            color = RailNavySurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("OUTGOING STATION MASTER HANDOVER REMARKS", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                Text(
                    "Note pending trains, equipment condition, caution orders, or passenger assistance items for the incoming shift.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RailMutedText
                )
                OutlinedTextField(
                    value = ui.handoverRemarks,
                    onValueChange = onUpdateRemarks,
                    placeholder = { Text("Example: All running lines clear. Point P102 checked normal. PF-2 PIDS repaired.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("handover_remarks_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Safety Weight: 35% · Pending Emergencies: ${ui.activeEmergencyCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ui.activeEmergencyCount == 0) SignalGreen else SignalRed
                    )
                    Button(
                        onClick = onCompleteHandover,
                        colors = ButtonDefaults.buttonColors(containerColor = SignalGreen, contentColor = RailNavyVoid),
                        modifier = Modifier.height(52.dp).testTag("sign_handover_btn")
                    ) {
                        Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SIGN & COMPLETE SHIFT", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun DutyReportScreen(
    report: DutyReport,
    onReturnMenu: () -> Unit,
    onStartNextShift: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = RailNavySurface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .border(1.5.dp, RailBrassGold, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("DUTY PERFORMANCE REPORT", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text("${report.stationName} · ${report.gameMode}", style = MaterialTheme.typography.titleSmall, color = RailMutedText)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = if (idx < report.stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = SignalYellow,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    "${report.totalScore} / 100  ·  +${report.xpEarned} XP",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp),
                    color = SignalGreen
                )
                Text("Current Rank: ${report.newRank}", style = MaterialTheme.typography.titleMedium, color = TelemetryCyan)

                if (report.unlockedStationName != null) {
                    StatusBadge("NEW STATION UNLOCKED: ${report.unlockedStationName}", RailBrassGold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("SAFETY", "${report.safetyScore}%", if (report.safetyScore >= 90) SignalGreen else SignalAmber, Modifier.weight(1f))
                    MetricChip("TASKS", "${report.taskScore}%", TelemetryCyan, Modifier.weight(1f))
                    MetricChip("COMMS", "${report.commScore}%", TelemetryCyan, Modifier.weight(1f))
                    MetricChip("SERVICE", "${report.passengerScore}%", RailBrassGold, Modifier.weight(1f))
                    MetricChip("RECORDS", "${report.recordScore}%", SignalGreen, Modifier.weight(1f))
                    MetricChip("HANDOVER", "${report.handoverScore}%", RailCreamText, Modifier.weight(1f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onReturnMenu,
                        modifier = Modifier.height(50.dp)
                    ) { Text("Main Menu") }
                    Button(
                        onClick = onStartNextShift,
                        colors = ButtonDefaults.buttonColors(containerColor = RailBrassGold, contentColor = RailNavyVoid),
                        modifier = Modifier.height(50.dp)
                    ) { Text("Start Next Shift", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }
}
