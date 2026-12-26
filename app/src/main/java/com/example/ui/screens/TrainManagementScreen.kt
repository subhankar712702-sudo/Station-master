package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.StationUiState
import com.example.model.ControlTab
import com.example.model.TrainStatus
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun TrainManagementScreen(
    ui: StationUiState,
    onAssignPlatform: (String, Int) -> Unit,
    onLogArrival: (String) -> Unit,
    onLogDeparture: (String) -> Unit,
    onOpenTrackPanel: () -> Unit,
    onOpenAnnounce: (String) -> Unit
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
                Text("Digital Train Timetable", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text(
                    "${ui.activeStation.name} (${ui.activeStation.code}) · ${ui.trains.size} Scheduled Movements · Clock ${ui.formattedSimTime}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RailMutedText
                )
            }
            OutlinedButton(
                onClick = onOpenTrackPanel,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.AltRoute, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Track Panel")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ui.trains, key = { it.id }) { train ->
                val statusColor = when (train.status) {
                    TrainStatus.ARRIVED -> SignalGreen
                    TrainStatus.ENTERING, TrainStatus.DEPARTING -> TelemetryCyan
                    TrainStatus.AT_OUTER, TrainStatus.APPROACHING -> SignalYellow
                    TrainStatus.DEPARTED -> RailSubtleText
                    TrainStatus.CANCELLED -> SignalRed
                    TrainStatus.SCHEDULED -> RailMutedText
                }
                val schArr = "%02d:%02d".format(((ui.startHour * 60 + train.scheduledArrMin) / 60) % 24, (ui.startHour * 60 + train.scheduledArrMin) % 60)
                val schDep = "%02d:%02d".format(((ui.startHour * 60 + train.scheduledDepMin) / 60) % 24, (ui.startHour * 60 + train.scheduledDepMin) % 60)

                Surface(
                    color = RailNavySurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (train.status == TrainStatus.AT_OUTER || train.status == TrainStatus.ARRIVED) statusColor.copy(alpha = 0.6f) else PanelDivider, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(46.dp)
                                .background(Color(train.locoColorHex), RoundedCornerShape(3.dp))
                        )
                        Column(modifier = Modifier.weight(1.2f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(train.number, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = RailBrassGold)
                                Text(train.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = RailCreamText)
                            }
                            Text(
                                "${train.origin} → ${train.destination} · ${train.type.label} (${train.direction.name})",
                                style = MaterialTheme.typography.bodySmall,
                                color = RailMutedText
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(86.dp)) {
                            Text("ARR $schArr", style = MaterialTheme.typography.labelSmall, color = RailCreamText)
                            Text("DEP $schDep", style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                            if (train.delayMinutes > 0) {
                                Text("+${train.delayMinutes}m late", style = MaterialTheme.typography.labelSmall, color = SignalAmber)
                            }
                        }

                        // Platform Toggle (PF 1 / PF 2)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..minOf(ui.activeStation.platforms, 2)).forEach { pf ->
                                val selected = train.assignedPlatform == pf
                                FilterChip(
                                    selected = selected,
                                    onClick = { onAssignPlatform(train.id, pf) },
                                    label = { Text("PF-$pf", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        StatusBadge(train.status.label, statusColor)

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (train.status == TrainStatus.ARRIVED && !train.arrLogged) {
                                Button(
                                    onClick = { onLogArrival(train.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SignalGreen, contentColor = RailNavyVoid),
                                    modifier = Modifier.height(48.dp).testTag("log_arr_${train.number}")
                                ) { Text("Log Arr", style = MaterialTheme.typography.labelLarge) }
                            } else if ((train.status == TrainStatus.DEPARTING || train.status == TrainStatus.DEPARTED) && !train.depLogged) {
                                Button(
                                    onClick = { onLogDeparture(train.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryCyan, contentColor = RailNavyVoid),
                                    modifier = Modifier.height(48.dp).testTag("log_dep_${train.number}")
                                ) { Text("Log Dep", style = MaterialTheme.typography.labelLarge) }
                            }
                            IconButton(onClick = { onOpenAnnounce(train.id) }) {
                                Icon(Icons.Rounded.Campaign, contentDescription = "Announce ${train.number}", tint = RailBrassGold)
                            }
                        }
                    }
                }
            }
        }
    }
}
