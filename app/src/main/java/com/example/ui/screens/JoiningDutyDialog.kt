package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.StationUiState
import com.example.localization.LocalizedStrings
import com.example.ui.theme.*

@Composable
fun JoiningDutyDialog(
    ui: StationUiState,
    onCheckStep: (Int) -> Unit,
    onBeginOperations: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalizedStrings.forLanguage(ui.language)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = RailNavyDark,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .fillMaxHeight(0.88f)
                .border(1.5.dp, RailBrassGold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = RailBrassGold, modifier = Modifier.size(26.dp))
                        Column {
                            Text(strings.joiningDutyTitle, style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                            Text(
                                "${ui.activeStation.name} (${ui.activeStation.code}) · Shift #${ui.shiftNumber} · ${ui.formattedSimTime}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RailMutedText
                            )
                        }
                    }
                    Text(
                        "${ui.joiningDutyCompletedCount} / ${ui.joiningDutyItems.size}",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (ui.allJoiningDutyDone) SignalGreen else TelemetryCyan
                    )
                }

                LinearProgressIndicator(
                    progress = { ui.joiningDutyCompletedCount.toFloat() / ui.joiningDutyItems.size.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (ui.allJoiningDutyDone) SignalGreen else RailBrassGold,
                    trackColor = RailNavySurface
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ui.joiningDutyItems) { item ->
                        Surface(
                            color = if (item.completed) SignalGreen.copy(alpha = 0.12f) else RailNavySurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (item.completed) SignalGreen.copy(alpha = 0.55f) else PanelDivider,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onCheckStep(item.bitIndex) }
                                .testTag("joining_step_${item.bitIndex}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (item.completed) "Completed" else "Pending",
                                    tint = if (item.completed) SignalGreen else RailMutedText,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.bitIndex + 1}. ${item.title}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RailCreamText
                                    )
                                    Text(
                                        text = item.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RailMutedText
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Review Control Room First", color = RailMutedText)
                    }
                    Button(
                        onClick = onBeginOperations,
                        enabled = ui.allJoiningDutyDone,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SignalGreen,
                            contentColor = RailNavyVoid
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("begin_operations_btn")
                    ) {
                        Text(strings.beginOperations.uppercase(), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
