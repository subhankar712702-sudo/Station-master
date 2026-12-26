package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.StationUiState
import com.example.localization.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.model.RegisterType
import com.example.ui.components.LanguagePillRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun CommunicationScreen(
    ui: StationUiState,
    onAcknowledge: (String, String) -> Unit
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
                Text("Railway Communication Centre", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text(
                    "Control Phone · Adjacent Stations · Train Crew · S&T · RPF · Engineering",
                    style = MaterialTheme.typography.labelMedium,
                    color = RailMutedText
                )
            }
            StatusBadge(
                text = if (ui.pendingCommsCount > 0) "${ui.pendingCommsCount} PENDING" else "ALL CLEAR",
                color = if (ui.pendingCommsCount > 0) SignalAmber else SignalGreen
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ui.comms, key = { it.id }) { msg ->
                val isRinging = ui.ringingMessageId == msg.id
                Surface(
                    color = if (isRinging) RailBrassDeep.copy(alpha = 0.25f) else RailNavySurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            when {
                                isRinging -> SignalAmber
                                msg.acknowledged -> SignalGreen.copy(alpha = 0.4f)
                                else -> TelemetryCyan.copy(alpha = 0.65f)
                            },
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = if (isRinging) Icons.Rounded.RingVolume else Icons.Rounded.PhoneInTalk,
                                    contentDescription = null,
                                    tint = if (isRinging) SignalAmber else TelemetryCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "${msg.senderRole} · ${msg.senderName}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RailCreamText
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(msg.simTime, style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                                StatusBadge(
                                    text = if (msg.acknowledged) "ACK" else if (isRinging) "RINGING" else "NEW",
                                    color = if (msg.acknowledged) SignalGreen else if (isRinging) SignalAmber else TelemetryCyan
                                )
                            }
                        }

                        Text(msg.subject, style = MaterialTheme.typography.titleMedium, color = RailBrassGold)
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = RailCreamText)

                        if (msg.acknowledged && msg.replySelected != null) {
                            Text(
                                text = "Your Reply: \"${msg.replySelected}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = SignalGreen
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                msg.quickReplies.forEachIndexed { idx, reply ->
                                    Button(
                                        onClick = { onAcknowledge(msg.id, reply) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RailNavyElevated,
                                            contentColor = TelemetryCyan
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("comm_reply_${msg.id}_$idx")
                                    ) {
                                        Text(reply, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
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
fun AnnouncementScreen(
    ui: StationUiState,
    onUpdateDraft: (String?, String, AppLanguage) -> Unit,
    onBroadcast: () -> Unit
) {
    val selectedTrain = ui.trains.firstOrNull { it.id == ui.selectedAnnouncementTrainId } ?: ui.trains.firstOrNull()
    val types = listOf(
        "ARRIVAL" to "Train Arrival",
        "DEPARTURE" to "Train Departure",
        "PLATFORM_CHANGE" to "Platform Change",
        "DELAY" to "Train Delay",
        "GENERAL" to "General Info",
        "EMERGENCY" to "Emergency Notice"
    )
    val previewText = LocalizedStrings.buildAnnouncementText(
        language = ui.selectedAnnouncementLang,
        type = ui.selectedAnnouncementType,
        trainNumber = selectedTrain?.number ?: "13018",
        trainName = selectedTrain?.name ?: "Express",
        platform = selectedTrain?.assignedPlatform ?: 1,
        delayMinutes = selectedTrain?.delayMinutes?.coerceAtLeast(10) ?: 10,
        stationName = ui.activeStation.name
    )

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
                Text("Public Announcement System (PA)", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text(
                    "Indian Railways 3-Note Chime + Voice Broadcast (English · বাংলা · हिन्दी)",
                    style = MaterialTheme.typography.labelMedium,
                    color = RailMutedText
                )
            }
            LanguagePillRow(
                selected = ui.selectedAnnouncementLang,
                onSelect = { lang -> onUpdateDraft(selectedTrain?.id, ui.selectedAnnouncementType, lang) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Train & Type selectors
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.50f)
                    .fillMaxHeight()
                    .border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("1. SELECT ANNOUNCEMENT TYPE", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        types.forEach { (code, label) ->
                            FilterChip(
                                selected = ui.selectedAnnouncementType == code,
                                onClick = { onUpdateDraft(selectedTrain?.id, code, ui.selectedAnnouncementLang) },
                                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text("2. SELECT TRAIN", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ui.trains, key = { it.id }) { train ->
                            val selected = train.id == selectedTrain?.id
                            Surface(
                                color = if (selected) TelemetryIndigo.copy(alpha = 0.22f) else RailNavyElevated,
                                shape = RoundedCornerShape(10.dp),
                                onClick = { onUpdateDraft(train.id, ui.selectedAnnouncementType, ui.selectedAnnouncementLang) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (selected) TelemetryIndigo else PanelDivider, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${train.number} — ${train.name}", style = MaterialTheme.typography.titleSmall, color = RailCreamText)
                                    Text("PF-${train.assignedPlatform}", style = MaterialTheme.typography.labelSmall, color = RailBrassGold)
                                }
                            }
                        }
                    }
                }
            }

            // Right: Live Script Preview & Broadcast Button
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.50f)
                    .fillMaxHeight()
                    .border(1.dp, TelemetryIndigo.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("3. SCRIPT PREVIEW (${ui.selectedAnnouncementLang.nativeLabel})", style = MaterialTheme.typography.labelLarge, color = TelemetryCyan)
                            StatusBadge("SENT: ${ui.announcementsCount}", SignalGreen)
                        }
                        Surface(
                            color = RailNavyVoid,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, PanelDivider, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = RailCreamText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Text(
                            text = "Languages broadcast this shift: ${if (ui.announcedLanguages.isEmpty()) "None yet" else ui.announcedLanguages.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RailMutedText
                        )
                    }

                    Button(
                        onClick = onBroadcast,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("broadcast_announcement_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RailBrassGold, contentColor = RailNavyVoid)
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = LocalizedStrings.forLanguage(ui.language).broadcastAnnouncement.uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PassengerServicesScreen(
    ui: StationUiState,
    onResolve: (String, String) -> Unit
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
                Text("Passenger Services & Complaints", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text("Senior Citizen Aid · Disability Support · Lost Property · Delay Enquiries", style = MaterialTheme.typography.labelMedium, color = RailMutedText)
            }
            StatusBadge(
                text = "${ui.pendingPassengerCount} OPEN",
                color = if (ui.pendingPassengerCount > 0) SignalAmber else SignalGreen
            )
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ui.passengerRequests, key = { it.id }) { req ->
                Surface(
                    color = RailNavySurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (req.resolved) SignalGreen.copy(alpha = 0.45f) else RailNavyBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(req.category, TelemetryCyan)
                                StatusBadge("PF-${req.platform}", RailBrassGold)
                                Text(req.simTime, style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                            }
                            Text(req.title, style = MaterialTheme.typography.titleMedium, color = RailCreamText)
                            Text(req.description, style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                            if (req.resolved) {
                                Text("Resolved: ${req.resolutionNote}", style = MaterialTheme.typography.bodySmall, color = SignalGreen)
                            }
                        }

                        if (!req.resolved) {
                            Button(
                                onClick = { onResolve(req.id, "Assigned Platform Staff & RPF; passenger assisted.") },
                                colors = ButtonDefaults.buttonColors(containerColor = SignalGreen, contentColor = RailNavyVoid),
                                modifier = Modifier.height(48.dp).testTag("resolve_req_${req.id}")
                            ) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Assist & Resolve", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Resolved", tint = SignalGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RegistersScreen(
    ui: StationUiState,
    onAddManualEntry: (RegisterType, String, String) -> Unit
) {
    var selectedType by remember { mutableStateOf<RegisterType?>(null) }
    var newEntryType by remember { mutableStateOf(RegisterType.DIARY) }
    var summaryText by remember { mutableStateOf("") }
    var detailsText by remember { mutableStateOf("") }

    val filtered = remember(ui.registers, selectedType) {
        if (selectedType == null) ui.registers else ui.registers.filter { it.registerType == selectedType?.code }
    }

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
                Text("Official Station Registers (Offline Saved)", style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text("${ui.registers.size} Persisted Records across 10 Railway Registers", style = MaterialTheme.typography.labelMedium, color = RailMutedText)
            }
        }

        // Filter row for all 10 registers
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedType == null,
                onClick = { selectedType = null },
                label = { Text("All (${ui.registers.size})", style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            RegisterType.entries.forEach { reg ->
                FilterChip(
                    selected = selectedType == reg,
                    onClick = {
                        selectedType = reg
                        newEntryType = reg
                    },
                    label = { Text(reg.displayName, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Entry Log List
            LazyColumn(
                modifier = Modifier.weight(0.62f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            color = RailNavySurface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "No entries recorded in this register yet. Actions taken in the Control Room and manual entries appear here automatically.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RailMutedText,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        Surface(
                            color = RailNavySurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, PanelDivider, RoundedCornerShape(10.dp))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(entry.registerType, RailBrassGold)
                                        Text(entry.referenceNo, style = MaterialTheme.typography.labelSmall, color = TelemetryCyan)
                                    }
                                    Text("${entry.simTime} · ${entry.officerName}", style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                                }
                                Text(entry.summary, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RailCreamText)
                                Text(entry.details, style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                            }
                        }
                    }
                }
            }

            // Right: Manual Entry Form
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
                    .border(1.dp, RailNavyBorder, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("NEW ENTRY: ${newEntryType.displayName.uppercase()}", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                    OutlinedTextField(
                        value = summaryText,
                        onValueChange = { summaryText = it },
                        label = { Text("Entry Subject / Summary") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_summary_input")
                    )
                    OutlinedTextField(
                        value = detailsText,
                        onValueChange = { detailsText = it },
                        label = { Text("Remarks / Details") },
                        modifier = Modifier.fillMaxWidth().weight(1f).testTag("register_details_input")
                    )
                    Button(
                        onClick = {
                            onAddManualEntry(newEntryType, summaryText, detailsText)
                            summaryText = ""
                            detailsText = ""
                        },
                        enabled = summaryText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = RailBrassGold, contentColor = RailNavyVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("register_save_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save to Register", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
