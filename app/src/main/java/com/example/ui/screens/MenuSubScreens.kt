package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.StationDataCatalog
import com.example.game.StationUiState
import com.example.localization.AppLanguage
import com.example.model.GameMode
import com.example.model.TrainingLesson
import com.example.ui.components.LanguagePillRow
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.MetricChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
private fun SubScreenScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(RailNavySurface, RoundedCornerShape(10.dp))
                    .border(1.dp, RailNavyBorder, RoundedCornerShape(10.dp))
                    .testTag("subscreen_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RailBrassGold)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = RailMutedText)
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun StationSelectionScreen(
    ui: StationUiState,
    onBack: () -> Unit,
    onLaunchStation: (String, GameMode) -> Unit
) {
    val unlockedIds = ui.profile.unlockedStationIds.split(",").toSet()
    SubScreenScaffold("Station Selection", "Unlock stations across India by earning XP & completing shifts", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(StationDataCatalog.stations, key = { it.id }) { st ->
                val isUnlocked = unlockedIds.contains(st.id) || ui.profile.totalXp >= st.unlockXp
                Surface(
                    color = RailNavySurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (isUnlocked) RailBrassGold.copy(alpha = 0.55f) else PanelDivider, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LocalDrawableImage(
                            resId = R.drawable.img_station_exterior_small,
                            contentDescription = st.name,
                            modifier = Modifier
                                .size(width = 128.dp, height = 84.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge("LVL ${st.level}", RailBrassGold)
                                StatusBadge(st.code, TelemetryCyan)
                                Text(st.name, style = MaterialTheme.typography.titleLarge, color = RailCreamText)
                            }
                            Text("${st.category} · ${st.platforms} Platforms · ${st.trainCount} Trains", style = MaterialTheme.typography.labelSmall, color = SignalGreen)
                            Text(st.description, style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                        }
                        if (isUnlocked) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { onLaunchStation(st.id, GameMode.CAREER) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RailBrassGold, contentColor = RailNavyVoid),
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Start Duty", style = MaterialTheme.typography.labelLarge) }
                            }
                        } else {
                            StatusBadge("LOCKED · ${st.unlockXp} XP", RailMutedText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingAcademyScreen(
    ui: StationUiState,
    onBack: () -> Unit,
    onCompleteLesson: (TrainingLesson) -> Unit
) {
    var activeLesson by remember { mutableStateOf<TrainingLesson?>(StationDataCatalog.trainingLessons.first()) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    val completedSet = ui.profile.completedLessons.split(",").filter { it.isNotBlank() }.toSet()

    SubScreenScaffold("Training Academy", "Interactive modules & in-game officer certificates", onBack) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyColumn(
                modifier = Modifier.weight(0.42f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    LocalDrawableImage(
                        resId = R.drawable.img_training_desk,
                        contentDescription = "Station Master training desk",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                items(StationDataCatalog.trainingLessons, key = { it.id }) { les ->
                    val done = completedSet.contains(les.id)
                    val selected = activeLesson?.id == les.id
                    Surface(
                        color = if (selected) TelemetryCyan.copy(alpha = 0.16f) else RailNavySurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, if (selected) TelemetryCyan else if (done) SignalGreen.copy(alpha = 0.5f) else PanelDivider, RoundedCornerShape(12.dp))
                            .clickable {
                                activeLesson = les
                                selectedAnswer = null
                                resultMessage = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(les.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RailCreamText)
                                Text("${les.category} · ${les.durationMin} min", style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                            }
                            if (done) Icon(Icons.Rounded.WorkspacePremium, contentDescription = "Passed", tint = SignalGreen)
                        }
                    }
                }
            }

            val lesson = activeLesson
            if (lesson != null) {
                Surface(
                    color = RailNavySurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.58f).fillMaxHeight().border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(lesson.category, TelemetryCyan)
                                if (completedSet.contains(lesson.id)) StatusBadge("CERTIFIED", SignalGreen)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(lesson.title, style = MaterialTheme.typography.headlineMedium, color = RailBrassGold)
                            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = RailCreamText)
                        }
                        items(lesson.keyPoints) { pt ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(16.dp))
                                Text(pt, style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                            }
                        }
                        item {
                            HorizontalDivider(color = PanelDivider, modifier = Modifier.padding(vertical = 4.dp))
                            Text("QUICK CERTIFICATION CHECK", style = MaterialTheme.typography.labelLarge, color = TelemetryCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(lesson.quizQuestion, style = MaterialTheme.typography.titleSmall, color = RailCreamText)
                        }
                        items(lesson.quizOptions.indices.toList()) { idx ->
                            val isSelected = selectedAnswer == idx
                            OutlinedButton(
                                onClick = {
                                    selectedAnswer = idx
                                    if (idx == lesson.correctOptionIndex) {
                                        resultMessage = "Correct! Certificate awarded: ${lesson.certificateTitle}"
                                        onCompleteLesson(lesson)
                                    } else {
                                        resultMessage = "Not quite — review the safety key points and try again."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) {
                                        if (idx == lesson.correctOptionIndex) SignalGreen else SignalRed
                                    } else RailNavyBorder
                                )
                            ) {
                                Text(lesson.quizOptions[idx], color = RailCreamText, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        if (resultMessage != null) {
                            item {
                                Text(
                                    text = resultMessage!!,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selectedAnswer == lesson.correctOptionIndex) SignalGreen else SignalAmber
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CareerProfileScreen(
    ui: StationUiState,
    onBack: () -> Unit,
    onUpdateName: (String) -> Unit
) {
    var nameInput by remember(ui.profile.name) { mutableStateOf(ui.profile.name) }
    val certs = ui.profile.certificatesEarned.split(",").filter { it.isNotBlank() }

    SubScreenScaffold("Career Profile", "Offline Station Master Service Record & Duty History", onBack) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                color = RailNavySurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(0.42f).fillMaxHeight().border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("OFFICER SERVICE CARD", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Station Master Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdateName(nameInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = RailBrassGold, contentColor = RailNavyVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Save Name", style = MaterialTheme.typography.labelLarge) }

                    Text(ui.currentRank.title, style = MaterialTheme.typography.titleLarge, color = TelemetryCyan)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetricChip("XP", "${ui.profile.totalXp}", RailBrassGold, Modifier.weight(1f))
                        MetricChip("SHIFTS", "${ui.profile.shiftsCompleted}", SignalGreen, Modifier.weight(1f))
                        MetricChip("BEST", "${ui.profile.bestScore}", TelemetryCyan, Modifier.weight(1f))
                    }
                    Text("Certificates Earned (${certs.size})", style = MaterialTheme.typography.labelLarge, color = SignalGreen)
                    if (certs.isEmpty()) {
                        Text("Complete modules in Training Academy to earn certificates.", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                    } else {
                        certs.forEach { c ->
                            StatusBadge(c, SignalGreen)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(0.58f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("COMPLETED DUTY HISTORY (${ui.dutyHistory.size})", style = MaterialTheme.typography.labelLarge, color = RailBrassGold)
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ui.dutyHistory.isEmpty()) {
                        item {
                            Surface(color = RailNavySurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text("No completed shifts yet. Finish your first shift and sign the handover!", color = RailMutedText, modifier = Modifier.padding(16.dp))
                            }
                        }
                    } else {
                        items(ui.dutyHistory, key = { it.id }) { h ->
                            Surface(
                                color = RailNavySurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, PanelDivider, RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${h.stationName} · ${h.gameMode}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RailCreamText)
                                        Text("Safety ${h.safetyScore}% · ${h.rankTitle}", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${h.totalScore}/100", style = MaterialTheme.typography.titleMedium, color = SignalGreen)
                                        Text("+${h.xpEarned} XP", style = MaterialTheme.typography.labelSmall, color = RailBrassGold)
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
fun AchievementsScreen(ui: StationUiState, onBack: () -> Unit) {
    SubScreenScaffold("Achievements", "${ui.unlockedAchievementIds.size} / ${StationDataCatalog.achievementDefs.size} Unlocked", onBack) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(StationDataCatalog.achievementDefs, key = { it.id }) { ach ->
                val unlocked = ui.unlockedAchievementIds.contains(ach.id)
                Surface(
                    color = if (unlocked) RailBrassDeep.copy(alpha = 0.2f) else RailNavySurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(1.dp, if (unlocked) RailBrassGold else PanelDivider, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (unlocked) SignalYellow else RailSubtleText,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ach.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (unlocked) RailCreamText else RailMutedText)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                        }
                        StatusBadge("+${ach.xpReward} XP", if (unlocked) SignalGreen else RailSubtleText)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    ui: StationUiState,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectWeather: (String) -> Unit
) {
    SubScreenScaffold("Settings", "Language, Audio, Weather & Offline Storage", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = RailNavySurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Interface & PA Language", style = MaterialTheme.typography.titleMedium, color = RailCreamText)
                        Text("Switches menus and Text-to-Speech announcements.", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                    }
                    LanguagePillRow(selected = ui.language, onSelect = onSelectLanguage)
                }
            }

            Surface(color = RailNavySurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Sound Effects & PA Voice", style = MaterialTheme.typography.titleMedium, color = RailCreamText)
                        Text("Relay clicks, telephone bell, emergency buzz, and PA chimes.", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                    }
                    Switch(checked = ui.profile.soundEnabled, onCheckedChange = onToggleSound)
                }
            }

            Surface(color = RailNavySurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Weather Simulation", style = MaterialTheme.typography.titleMedium, color = RailCreamText)
                        Text("Choose automatic shift cycle or fixed weather condition.", style = MaterialTheme.typography.bodySmall, color = RailMutedText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("AUTO", "CLEAR", "RAIN", "FOG").forEach { mode ->
                            FilterChip(
                                selected = ui.profile.weatherMode == mode,
                                onClick = { onSelectWeather(mode) },
                                label = { Text(mode, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    SubScreenScaffold("About", "Indian Railway – Station Master Simulator", onBack) {
        Surface(
            color = RailNavySurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Fictional Educational Simulation", style = MaterialTheme.typography.titleLarge, color = RailBrassGold)
                Text(
                    "Indian Railway – Station Master Simulator is a 100% offline, single-player job simulation game designed for learning railway station duties, signal aspects, interlocking logic, communication discipline, passenger assistance, and emergency escalation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RailCreamText
                )
                Text(
                    "• No internet, no login, no server charges, no paid APIs, and no advertisements.\n• All station names, trains, staff, and messages are fictional educational scenarios.\n• Does not connect to real railway signalling or communication networks and does not replace official Indian Railways training.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RailMutedText
                )
                StatusBadge("OFFLINE LOCAL SAVE: ROOM SQLITE DATABASE", SignalGreen)
            }
        }
    }
}
