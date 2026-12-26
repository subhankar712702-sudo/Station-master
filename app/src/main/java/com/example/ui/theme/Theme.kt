package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ControlRoomColorScheme = darkColorScheme(
    primary = RailBrassGold,
    onPrimary = RailNavyVoid,
    primaryContainer = RailBrassDeep,
    onPrimaryContainer = RailCreamText,
    secondary = TelemetryCyan,
    onSecondary = RailNavyVoid,
    secondaryContainer = RailNavyElevated,
    onSecondaryContainer = RailCreamText,
    tertiary = SignalGreen,
    onTertiary = RailNavyVoid,
    background = RailNavyVoid,
    onBackground = RailCreamText,
    surface = RailNavyDark,
    onSurface = RailCreamText,
    surfaceVariant = RailNavySurface,
    onSurfaceVariant = RailMutedText,
    outline = RailNavyBorder,
    outlineVariant = PanelDivider,
    error = SignalRed,
    onError = RailCreamText,
    errorContainer = SignalRedDark,
    onErrorContainer = RailCreamText
)

private val RailShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun StationMasterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ControlRoomColorScheme,
        typography = Typography,
        shapes = RailShapes,
        content = content
    )
}
