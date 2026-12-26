package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.StationUiState
import com.example.localization.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.ui.components.LanguagePillRow
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.SignalAspectLamp
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

private data class MenuActionItem(
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun MainMenuScreen(
    ui: StationUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onStartCareer: () -> Unit,
    onContinue: () -> Unit,
    onOpenMode: (GameMode) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    val strings = LocalizedStrings.forLanguage(ui.language)

    val secondaryActions = listOf(
        MenuActionItem(strings.trainingAcademy, Icons.Rounded.School, TelemetryCyan, "menu_training") {
            onNavigate(AppScreen.TRAINING_ACADEMY)
        },
        MenuActionItem(strings.freePlay, Icons.Rounded.Explore, SignalGreen, "menu_free_play") {
            onOpenMode(GameMode.FREE_PLAY)
        },
        MenuActionItem(strings.emergencyTraining, Icons.Rounded.WarningAmber, SignalRed, "menu_emergency_drill") {
            onOpenMode(GameMode.EMERGENCY_TRAINING)
        },
        MenuActionItem(strings.stationSelection, Icons.Rounded.Train, RailBrassGold, "menu_stations") {
            onNavigate(AppScreen.STATION_SELECTION)
        },
        MenuActionItem(strings.careerProfile, Icons.Rounded.Badge, TelemetryIndigo, "menu_profile") {
            onNavigate(AppScreen.CAREER_PROFILE)
        },
        MenuActionItem(strings.achievements, Icons.Rounded.EmojiEvents, SignalYellow, "menu_achievements") {
            onNavigate(AppScreen.ACHIEVEMENTS)
        },
        MenuActionItem(strings.settings, Icons.Rounded.Settings, RailMutedText, "menu_settings") {
            onNavigate(AppScreen.SETTINGS)
        },
        MenuActionItem(strings.about, Icons.Rounded.Info, RailMutedText, "menu_about") {
            onNavigate(AppScreen.ABOUT)
        }
    )

    Box(modifier = Modifier.fillMaxSize().background(RailNavyVoid)) {
        // Full-bleed twilight Indian Railway hero art
        LocalDrawableImage(
            resId = R.drawable.img_main_menu_hero,
            contentDescription = "Indian Railways twilight station",
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic dark navy directional scrim for effortless legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xF0060D16),
                        0.50f to Color(0xD408121E),
                        1.0f to Color(0x7007101C)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // LEFT: Branding, Rank summary, Primary Play CTAs
            Column(
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LocalDrawableImage(
                        resId = R.drawable.img_launcher_crest,
                        contentDescription = "Station Master crest",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, RailBrassGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    )
                    Column {
                        StatusBadge(strings.offlineBadge, SignalGreen)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp, letterSpacing = 1.6.sp),
                            color = RailBrassGold
                        )
                        Text(
                            text = strings.appSubtitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp, letterSpacing = 1.2.sp),
                            color = RailCreamText
                        )
                    }
                }

                // Officer Status Card
                Surface(
                    color = PanelGlassCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, RailNavyBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ui.profile.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = RailCreamText
                            )
                            Text(
                                text = ui.currentRank.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = RailBrassGold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("XP", style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                                Text("${ui.profile.totalXp}", style = MaterialTheme.typography.labelMedium, color = TelemetryCyan)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("SHIFTS", style = MaterialTheme.typography.labelSmall, color = RailMutedText)
                                Text("${ui.profile.shiftsCompleted}", style = MaterialTheme.typography.labelMedium, color = SignalGreen)
                            }
                            SignalAspectLamp(
                                aspect = com.example.model.SignalAspect.GREEN,
                                lampSize = 6.dp
                            )
                        }
                    }
                }

                // Primary Actions
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onStartCareer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_new_career_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RailBrassGold,
                            contentColor = RailNavyVoid
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.startNewCareer.uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onContinue,
                            enabled = ui.hasSavedShift,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("continue_game_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (ui.hasSavedShift) SignalGreen else RailNavyBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (ui.hasSavedShift) SignalGreen else RailSubtleText
                            )
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.continueGame,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = { onOpenMode(GameMode.NIGHT_SHIFT) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("night_shift_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TelemetryIndigo.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryIndigo)
                        ) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Night", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Text(
                        text = strings.safetyPriorityNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = RailMutedText
                    )
                }
            }

            // RIGHT: Language switcher + 2x4 Grid of Functional Modes & Sections
            Column(
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguagePillRow(
                        selected = ui.language,
                        onSelect = onSelectLanguage
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(secondaryActions) { item ->
                        Surface(
                            color = PanelGlassCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, RailNavyBorder.copy(alpha = 0.9f), RoundedCornerShape(14.dp))
                                .clickable { item.onClick() }
                                .testTag(item.tag)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(item.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = item.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = RailCreamText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = RailBrassGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Phase 1 Complete · Fictional Educational Simulation",
                            style = MaterialTheme.typography.bodySmall,
                            color = RailMutedText
                        )
                    }
                    Text(
                        text = "${ui.activeStation.code} · ${ui.activeStation.platforms} PF",
                        style = MaterialTheme.typography.labelSmall,
                        color = RailBrassGold
                    )
                }
            }
        }
    }
}
