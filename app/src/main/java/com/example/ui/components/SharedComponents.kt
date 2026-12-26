package com.example.ui.components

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.localization.AppLanguage
import com.example.model.SignalAspect
import com.example.model.WeatherCondition
import com.example.ui.theme.*

@Composable
fun LocalDrawableImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun SignalAspectLamp(
    aspect: SignalAspect,
    modifier: Modifier = Modifier,
    vertical: Boolean = true,
    lampSize: Dp = 10.dp
) {
    val containerModifier = modifier
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0xFF0A0F16))
        .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
        .padding(4.dp)

    val lights = @Composable {
        val greenOn = aspect == SignalAspect.GREEN
        val yellowTopOn = aspect == SignalAspect.YELLOW || aspect == SignalAspect.DOUBLE_YELLOW
        val yellowBotOn = aspect == SignalAspect.DOUBLE_YELLOW
        val redOn = aspect == SignalAspect.RED

        LampDot(color = if (greenOn) SignalGreenGlow else Color(0xFF1A2922), glow = greenOn, size = lampSize)
        LampDot(color = if (yellowTopOn) SignalYellow else Color(0xFF2B2714), glow = yellowTopOn, size = lampSize)
        LampDot(color = if (yellowBotOn) SignalYellow else Color(0xFF2B2714), glow = yellowBotOn, size = lampSize)
        LampDot(color = if (redOn) SignalRed else Color(0xFF2B1719), glow = redOn, size = lampSize)
    }

    if (vertical) {
        Column(
            modifier = containerModifier,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { lights() }
    } else {
        Row(
            modifier = containerModifier,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) { lights() }
    }
}

@Composable
private fun LampDot(color: Color, glow: Boolean, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (glow) Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f), color))
                else Brush.radialGradient(listOf(color, color))
            )
    )
}

@Composable
fun LanguagePillRow(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(RailNavySurface.copy(alpha = 0.9f))
            .border(1.dp, RailNavyBorder, RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AppLanguage.entries.forEach { lang ->
            val active = lang == selected
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) RailBrassGold else Color.Transparent)
                    .clickable { onSelect(lang) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.nativeLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (active) RailNavyVoid else RailCreamText
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MetricChip(
    label: String,
    value: String,
    valueColor: Color = RailCreamText,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(RailNavySurface.copy(alpha = 0.85f))
            .border(1.dp, PanelDivider, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = RailMutedText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
            color = valueColor
        )
    }
}

@Composable
fun WeatherOverlayCanvas(
    weather: WeatherCondition,
    daylightFactor: Float,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "weather")
    val rainPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "rainPhase"
    )

    Canvas(modifier = modifier) {
        // Dynamic twilight / night ambient tint
        val nightAlpha = (1f - daylightFactor).coerceIn(0f, 0.58f)
        if (nightAlpha > 0.05f) {
            drawRect(color = Color(0xFF040B16).copy(alpha = nightAlpha))
        }

        if (weather == WeatherCondition.RAIN) {
            val count = 56
            for (i in 0 until count) {
                val baseX = ((i * 73) % 1000) / 1000f * size.width
                val baseY = (((i * 193) % 1000) / 1000f + rainPhase) % 1f * size.height
                drawLine(
                    color = Color(0xFFB3D9FF).copy(alpha = 0.28f),
                    start = Offset(baseX, baseY),
                    end = Offset(baseX - 8f, baseY + 26f),
                    strokeWidth = 1.6f
                )
            }
        } else if (weather == WeatherCondition.FOG) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFB8C7D9).copy(alpha = 0.30f),
                        Color(0xFF8AA0B8).copy(alpha = 0.20f),
                        Color.Transparent
                    )
                )
            )
        }
    }
}
