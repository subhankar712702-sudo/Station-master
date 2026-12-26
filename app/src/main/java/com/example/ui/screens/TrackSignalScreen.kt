package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.StationUiState
import com.example.model.PointPosition
import com.example.model.SignalAspect
import com.example.model.TrainStatus
import com.example.ui.components.SignalAspectLamp
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun TrackSignalScreen(
    ui: StationUiState,
    onTogglePoint: (String) -> Unit,
    onToggleSignal: (String) -> Unit
) {
    val p101 = ui.points.firstOrNull { it.id == "P101" }
    val p102 = ui.points.firstOrNull { it.id == "P102" }
    val pf1Occupied = ui.trains.any { it.assignedPlatform == 1 && (it.status == TrainStatus.ENTERING || it.status == TrainStatus.ARRIVED || it.status == TrainStatus.DEPARTING) }
    val pf2Occupied = ui.trains.any { it.assignedPlatform == 2 && (it.status == TrainStatus.ENTERING || it.status == TrainStatus.ARRIVED || it.status == TrainStatus.DEPARTING) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyVoid)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Electronic Interlocking Panel (VDU)", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text(
                    "Points P101 (Entry) & P102 (Exit): NORMAL → PF-1 Main Line · REVERSE → PF-2 Loop Line",
                    style = MaterialTheme.typography.labelMedium,
                    color = RailMutedText
                )
            }
            StatusBadge(
                text = "SAFETY ${ui.safetyScore}%",
                color = if (ui.safetyScore >= 90) SignalGreen else SignalAmber
            )
        }

        // INTERACTIVE TRACK CIRCUIT SCHEMATIC
        Surface(
            color = Color(0xFF060B12),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.5.dp, RailNavyBorder, RoundedCornerShape(14.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val mainY = h * 0.42f
                    val loopY = h * 0.72f
                    val p101X = w * 0.25f
                    val p102X = w * 0.75f

                    val p101Rev = p101?.position == PointPosition.REVERSE
                    val p102Rev = p102?.position == PointPosition.REVERSE

                    // Approach & Exit Main Line
                    drawLine(
                        color = TelemetryCyan.copy(alpha = 0.65f),
                        start = Offset(0f, mainY),
                        end = Offset(p101X, mainY),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = TelemetryCyan.copy(alpha = 0.65f),
                        start = Offset(p102X, mainY),
                        end = Offset(w, mainY),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )

                    // PF-1 Main Line Track Circuit
                    drawLine(
                        color = if (pf1Occupied) SignalRed else SignalGreen.copy(alpha = 0.85f),
                        start = Offset(p101X, mainY),
                        end = Offset(p102X, mainY),
                        strokeWidth = 9f,
                        cap = StrokeCap.Round
                    )

                    // PF-2 Loop Track Circuit
                    drawLine(
                        color = if (pf2Occupied) SignalRed else if (p101Rev || p102Rev) SignalYellow else Color(0xFF334155),
                        start = Offset(p101X + 44f, loopY),
                        end = Offset(p102X - 44f, loopY),
                        strokeWidth = 9f,
                        cap = StrokeCap.Round
                    )

                    // West Turnout (P101)
                    drawLine(
                        color = if (p101Rev) SignalYellow else Color(0xFF334155),
                        start = Offset(p101X, mainY),
                        end = Offset(p101X + 44f, loopY),
                        strokeWidth = if (p101Rev) 8f else 5f,
                        cap = StrokeCap.Round
                    )
                    // East Turnout (P102)
                    drawLine(
                        color = if (p102Rev) SignalYellow else Color(0xFF334155),
                        start = Offset(p102X - 44f, loopY),
                        end = Offset(p102X, mainY),
                        strokeWidth = if (p102Rev) 8f else 5f,
                        cap = StrokeCap.Round
                    )

                    // Draw live trains as glowing occupied blocks
                    ui.trains.filter {
                        it.status == TrainStatus.AT_OUTER ||
                            it.status == TrainStatus.ENTERING ||
                            it.status == TrainStatus.ARRIVED ||
                            it.status == TrainStatus.DEPARTING
                    }.forEach { train ->
                        val tx = (train.positionFraction.coerceIn(0.05f, 0.95f)) * w
                        val ty = if (train.status == TrainStatus.AT_OUTER) mainY else if (train.assignedPlatform == 1) mainY else loopY
                        drawRect(
                            color = Color(train.locoColorHex),
                            topLeft = Offset(tx - 46f, ty - 16f),
                            size = androidx.compose.ui.geometry.Size(92f, 32f)
                        )
                    }
                }

                // Labels overlaid on track diagram
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("WEST APPROACH (DOWN) →", style = MaterialTheme.typography.labelSmall, color = TelemetryCyan)
                    Text("INTERLOCKING STATUS: ACTIVE", style = MaterialTheme.typography.labelSmall, color = SignalGreen)
                    Text("← EAST APPROACH (UP)", style = MaterialTheme.typography.labelSmall, color = TelemetryCyan)
                }

                Column(
                    modifier = Modifier.align(Alignment.Center).offset(y = (-24).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatusBadge(
                        text = if (pf1Occupied) "PF-1 MAIN · OCCUPIED" else "PF-1 MAIN · CLEAR",
                        color = if (pf1Occupied) SignalRed else SignalGreen
                    )
                }
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-14).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatusBadge(
                        text = if (pf2Occupied) "PF-2 LOOP · OCCUPIED" else "PF-2 LOOP · CLEAR",
                        color = if (pf2Occupied) SignalRed else SignalGreen
                    )
                }
            }
        }

        // CONTROLS ROW: Points Switches + 4-Aspect Signals
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Points Switches
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.38f)
                    .border(1.dp, RailNavyBorder, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("POINT SWITCHES", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                    ui.points.forEach { pt ->
                        val isNormal = pt.position == PointPosition.NORMAL
                        Surface(
                            color = if (isNormal) SignalGreen.copy(alpha = 0.14f) else SignalYellow.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, if (isNormal) SignalGreen else SignalYellow, RoundedCornerShape(10.dp))
                                .clickable { onTogglePoint(pt.id) }
                                .testTag("point_toggle_${pt.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pt.label, style = MaterialTheme.typography.titleSmall, color = RailCreamText)
                                Text(
                                    text = if (isNormal) "NORMAL (PF-1)" else "REVERSE (PF-2)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isNormal) SignalGreen else SignalYellow
                                )
                            }
                        }
                    }
                }
            }

            // Signal Controls
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.62f)
                    .border(1.dp, RailNavyBorder, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("COLOUR LIGHT SIGNALS (TAP TO CLEAR / RESTORE RED)", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ui.signals.forEach { sig ->
                            val isClear = sig.aspect != SignalAspect.RED
                            Surface(
                                color = if (sig.faultActive) SignalRedDark.copy(alpha = 0.6f) else RailNavyElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        1.5.dp,
                                        when {
                                            sig.faultActive -> SignalRed
                                            isClear -> SignalGreen
                                            else -> PanelDivider
                                        },
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onToggleSignal(sig.id) }
                                    .testTag("signal_toggle_${sig.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SignalAspectLamp(aspect = sig.aspect, lampSize = 8.dp)
                                    Text(
                                        text = sig.id,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = RailCreamText
                                    )
                                    Text(
                                        text = if (sig.faultActive) "FAULT" else if (isClear) "CLEAR" else "RED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sig.faultActive) SignalRed else if (isClear) SignalGreen else RailMutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
