package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.StationUiState
import com.example.model.ControlTab
import com.example.model.SignalAspect
import com.example.model.TrainStatus
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.MetricChip
import com.example.ui.components.SignalAspectLamp
import com.example.ui.components.WeatherOverlayCanvas
import com.example.ui.theme.*

@Composable
fun ControlRoomDashboardScreen(
    ui: StationUiState,
    onSelectTab: (ControlTab) -> Unit,
    onOpenJoiningDuty: () -> Unit,
    onSetClockSpeed: (Int) -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 1. Full-bleed 3D-perspective Indian Railway Station Master Control Room interior
        LocalDrawableImage(
            resId = R.drawable.img_control_room_bg,
            contentDescription = "Station Master Control Room overlooking platforms",
            modifier = Modifier.fillMaxSize()
        )

        // 2. Animated Trains visible outside the Control Room observation windows
        AnimatedTrainsWindowLayer(
            ui = ui,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.56f)
                .align(Alignment.TopCenter)
        )

        // 3. Weather + Day/Night cycle tint
        WeatherOverlayCanvas(
            weather = ui.weather,
            daylightFactor = ui.daylightFactor,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.60f)
                .align(Alignment.TopCenter)
        )

        // 4. Subtle gradient scrim on top & bottom for ultra-crisp legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color(0xDD060D17), Color.Transparent)))
        )

        // 5. TOP HUD BAR: Clock, Speed controls, Safety, Active Objective
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Next objective action pill
            Surface(
                color = if (ui.activeEmergencyCount > 0) SignalRedDark.copy(alpha = 0.92f) else PanelGlassDark,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        1.dp,
                        if (ui.activeEmergencyCount > 0) SignalRed else RailBrassGold.copy(alpha = 0.65f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        when {
                            !ui.dutyStarted -> onOpenJoiningDuty()
                            ui.activeEmergencyCount > 0 -> onSelectTab(ControlTab.EMERGENCIES)
                            ui.trains.any { it.status == TrainStatus.AT_OUTER || it.status == TrainStatus.APPROACHING } ->
                                onSelectTab(ControlTab.TRACK_SIGNALS)
                            else -> onSelectTab(ControlTab.TRAINS)
                        }
                    }
                    .testTag("objective_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (ui.activeEmergencyCount > 0) Icons.Rounded.Warning else Icons.Rounded.AssignmentTurnedIn,
                        contentDescription = null,
                        tint = if (ui.activeEmergencyCount > 0) SignalRed else RailBrassGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!ui.dutyStarted) "ACTION REQUIRED" else "CURRENT DUTY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ui.activeEmergencyCount > 0) Color(0xFFFCA5A5) else RailBrassGold
                        )
                        Text(
                            text = ui.nextObjectiveText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = RailCreamText,
                            maxLines = 1
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = RailMutedText, modifier = Modifier.size(18.dp))
                }
            }

            // Live Station Metrics
            MetricChip("PF 1–${ui.activeStation.platforms}", "${ui.trains.count { it.status == TrainStatus.ARRIVED }} OCC", SignalYellow)
            MetricChip("SAFETY", "${ui.safetyScore}%", if (ui.safetyScore >= 90) SignalGreen else SignalAmber)

            // Dynamic Game Clock Speed Strip
            Surface(
                color = PanelGlassDark,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.border(1.dp, RailNavyBorder, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(0 to "❚❚", 1 to "1×", 4 to "4×", 10 to "10×").forEach { (spd, label) ->
                        val active = ui.clockSpeed == spd
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) RailBrassGold else Color.Transparent)
                                .clickable { onSetClockSpeed(spd) }
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) RailNavyVoid else RailCreamText
                            )
                        }
                    }
                }
            }
        }

        // 6. Live Signal Aspects floating neatly beside the two visible platforms
        val homeS2 = ui.signals.firstOrNull { it.id == "S2" }
        val starterSt1 = ui.signals.firstOrNull { it.id == "ST1" }
        val starterSt2 = ui.signals.firstOrNull { it.id == "ST2" }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .offset(y = (-22).dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("HOME S2", style = MaterialTheme.typography.labelSmall, color = RailCreamText)
                SignalAspectLamp(aspect = homeS2?.aspect ?: SignalAspect.RED, lampSize = 8.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PF-1 ST1", style = MaterialTheme.typography.labelSmall, color = RailCreamText)
                    SignalAspectLamp(aspect = starterSt1?.aspect ?: SignalAspect.RED, lampSize = 8.dp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PF-2 ST2", style = MaterialTheme.typography.labelSmall, color = RailCreamText)
                    SignalAspectLamp(aspect = starterSt2?.aspect ?: SignalAspect.RED, lampSize = 8.dp)
                }
            }
        }

        // 7. Interactive Desk Equipment Hotspots aligned with the Control Room furniture
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                DeskHotspot(
                    icon = Icons.Rounded.PhoneInTalk,
                    label = "Control Phone",
                    badgeCount = ui.pendingCommsCount,
                    accent = if (ui.ringingMessageId != null) SignalAmber.copy(alpha = pulse) else TelemetryCyan,
                    tag = "hotspot_phone",
                    onClick = { onSelectTab(ControlTab.COMMS) }
                )
                DeskHotspot(
                    icon = Icons.Rounded.AltRoute,
                    label = "Track Panel",
                    badgeCount = 0,
                    accent = SignalGreen,
                    tag = "hotspot_track",
                    onClick = { onSelectTab(ControlTab.TRACK_SIGNALS) }
                )
                DeskHotspot(
                    icon = Icons.Rounded.MenuBook,
                    label = "Station Diary",
                    badgeCount = 0,
                    accent = RailBrassGold,
                    tag = "hotspot_diary",
                    onClick = { onSelectTab(ControlTab.REGISTERS) }
                )
                DeskHotspot(
                    icon = Icons.Rounded.Campaign,
                    label = "PA Mic (EN/বাংলা/हिं)",
                    badgeCount = 0,
                    accent = TelemetryIndigo,
                    tag = "hotspot_pa",
                    onClick = { onSelectTab(ControlTab.ANNOUNCE) }
                )
                DeskHotspot(
                    icon = Icons.Rounded.Train,
                    label = "Timetable",
                    badgeCount = ui.trains.count { it.status == TrainStatus.AT_OUTER || it.status == TrainStatus.ARRIVED },
                    accent = TelemetryCyan,
                    tag = "hotspot_timetable",
                    onClick = { onSelectTab(ControlTab.TRAINS) }
                )
                DeskHotspot(
                    icon = Icons.Rounded.WarningAmber,
                    label = "Emergency",
                    badgeCount = ui.activeEmergencyCount,
                    accent = if (ui.activeEmergencyCount > 0) SignalRed.copy(alpha = pulse) else SignalRed.copy(alpha = 0.75f),
                    tag = "hotspot_emergency",
                    onClick = { onSelectTab(ControlTab.EMERGENCIES) }
                )
            }
        }
    }
}

@Composable
private fun AnimatedTrainsWindowLayer(
    ui: StationUiState,
    modifier: Modifier = Modifier
) {
    val visibleTrains = ui.trains.filter {
        it.status == TrainStatus.APPROACHING ||
            it.status == TrainStatus.AT_OUTER ||
            it.status == TrainStatus.ENTERING ||
            it.status == TrainStatus.ARRIVED ||
            it.status == TrainStatus.DEPARTING
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pf1Y = h * 0.76f
        val pf2Y = h * 0.68f

        // Subtle animated overhead catenary sheen rails
        drawLine(
            color = Color(0xFF94A3B8).copy(alpha = 0.28f),
            start = Offset(0f, pf1Y + 12f),
            end = Offset(w, pf1Y + 12f),
            strokeWidth = 2f
        )

        visibleTrains.forEach { train ->
            val laneY = if (train.assignedPlatform == 1) pf1Y else pf2Y
            val coachW = w * 0.055f
            val coachH = if (train.assignedPlatform == 1) h * 0.14f else h * 0.115f
            val totalLen = coachW * train.coachCount
            val startX = train.positionFraction * w - totalLen * 0.5f

            val bodyColor = Color(train.locoColorHex)

            for (c in 0 until train.coachCount) {
                val x = startX + c * (coachW + 3f)
                val isLoco = (train.direction == com.example.model.TrainDirection.DOWN && c == train.coachCount - 1) ||
                    (train.direction == com.example.model.TrainDirection.UP && c == 0)

                // Train body silhouette
                drawRoundRect(
                    color = if (isLoco) bodyColor else Color(0xFF1E3A5F),
                    topLeft = Offset(x, laneY - coachH),
                    size = Size(coachW, coachH),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Yellow cream stripe along coach
                drawRect(
                    color = Color(0xFFF5D08A),
                    topLeft = Offset(x, laneY - coachH * 0.35f),
                    size = Size(coachW, 3.5f)
                )
                // Warm lit passenger windows
                if (!isLoco) {
                    for (win in 0 until 3) {
                        val wx = x + 6f + win * (coachW - 14f) / 3f
                        drawRect(
                            color = Color(0xFFFFE599).copy(alpha = 0.92f),
                            topLeft = Offset(wx, laneY - coachH * 0.72f),
                            size = Size((coachW - 22f) / 3f, coachH * 0.28f)
                        )
                    }
                } else {
                    // Locomotive glowing headlight beam
                    val headX = if (train.direction == com.example.model.TrainDirection.DOWN) x + coachW else x
                    val dirSign = if (train.direction == com.example.model.TrainDirection.DOWN) 1f else -1f
                    drawCircle(
                        color = Color(0xFFFFF8DC),
                        radius = 5f,
                        center = Offset(headX, laneY - coachH * 0.45f)
                    )
                    drawLine(
                        color = Color(0xFFFFF3B0).copy(alpha = 0.35f),
                        start = Offset(headX, laneY - coachH * 0.45f),
                        end = Offset(headX + dirSign * 42f, laneY - coachH * 0.35f),
                        strokeWidth = 9f
                    )
                }
            }
        }
    }
}

@Composable
private fun DeskHotspot(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = PanelGlassDark,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(19.dp))
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 5.dp, y = (-5).dp)
                            .clip(CircleShape)
                            .background(SignalRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = RailCreamText,
                maxLines = 1
            )
        }
    }
}
