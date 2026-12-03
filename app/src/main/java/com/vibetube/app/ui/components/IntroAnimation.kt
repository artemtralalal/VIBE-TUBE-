package com.vibetube.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibetube.app.ui.theme.TextPrimary
import com.vibetube.app.ui.theme.VibeBlue
import kotlinx.coroutines.delay

/**
 * Анимация запуска: VIBE появляется, уезжает влево,后出现 tube,
 * из него вылетает красная иконка плеера, моргает два раза,
 * затем всё плавно исчезает, и интерфейс «вырастает» с отскоком.
 */
@Composable
fun VibeIntro(onDone: () -> Unit) {
    var phase by remember { mutableIntStateOf(0) }
    val vibeAlpha = remember { Animatable(0f) }
    val vibeX = remember { Animatable(0f) }
    val tubeAlpha = remember { Animatable(0f) }
    val iconScale = remember { Animatable(0f) }
    val iconAlpha = remember { Animatable(0f) }
    val wholeAlpha = remember { Animatable(1f) }
    val uiScale = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        vibeAlpha.animateTo(1f, tween(420))
        delay(120)
        vibeX.animateTo(-150f, tween(500, easing = FastOutSlowInEasing))
        tubeAlpha.animateTo(1f, tween(420))
        delay(100)
        iconScale.animateTo(1.25f, spring(dampingRatio = 0.4f, stiffness = 420f))
        iconAlpha.animateTo(1f, tween(180))
        iconScale.animateTo(1f, tween(200))
        // два «моргания»
        repeat(2) {
            iconAlpha.animateTo(0.25f, tween(90)); iconAlpha.animateTo(1f, tween(90))
        }
        delay(160)
        wholeAlpha.animateTo(0f, tween(320))
        uiScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 260f))
        delay(120)
        onDone()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF05030E), Color(0xFF120A24))))
            .alpha(wholeAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        SnowOverlay(Modifier.fillMaxSize(), snow = true, aurora = true, night = true, denseOverride = 18)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "VIBE",
                color = TextPrimary,
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.alpha(vibeAlpha.value).offset(x = vibeX.value.dp)
            )
            Text(
                "tube",
                color = VibeBlue,
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.alpha(tubeAlpha.value)
            )
            Icon(
                Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = Color(0xFFFF3A2F),
                modifier = Modifier
                    .size(70.dp)
                    .scale(iconScale.value)
                    .alpha(iconAlpha.value)
            )
        }
    }
}
