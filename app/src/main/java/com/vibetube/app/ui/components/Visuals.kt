package com.vibetube.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlin.math.*
import java.util.*

/** Режим фона: системный/день/утро/вечер/ночь/зима */
enum class VibeThemeMode { SYSTEM, DAY, MORNING, EVENING, NIGHT, WINTER }

fun themeModeFromString(s: String): VibeThemeMode = when (s) {
    "day" -> VibeThemeMode.DAY
    "morning" -> VibeThemeMode.MORNING
    "evening" -> VibeThemeMode.EVENING
    "night" -> VibeThemeMode.NIGHT
    "winter" -> VibeThemeMode.WINTER
    else -> VibeThemeMode.SYSTEM
}

/** Палитра по времени суток и теме */
data class VibePalette(
    val bg1: Color,
    val bg2: Color,
    val glow1: Color,
    val glow2: Color,
    val snow: Boolean,
    val aurora: Boolean,
    val isDark: Boolean
)

fun paletteFor(mode: VibeThemeMode, hour: Int, auroraAllowed: Boolean, customBg: Color?, accent: Color): VibePalette {
    val resolved = if (mode == VibeThemeMode.SYSTEM) {
        when (hour) {
            in 5..9 -> VibeThemeMode.MORNING
            in 10..16 -> VibeThemeMode.DAY
            in 17..20 -> VibeThemeMode.EVENING
            else -> VibeThemeMode.NIGHT
        }
    } else mode
    return when (resolved) {
        VibeThemeMode.MORNING -> VibePalette(
            bg1 = customBg ?: Color(0xFF1A1030), bg2 = Color(0xFF3A2350),
            glow1 = Color(0xFFFFB87A).copy(alpha = 0.22f), glow2 = accent.copy(alpha = 0.18f),
            snow = false, aurora = false, isDark = false
        )
        VibeThemeMode.DAY -> VibePalette(
            bg1 = customBg ?: Color(0xFF101026), bg2 = Color(0xFF1D1740),
            glow1 = Color(0xFF7B61FF).copy(alpha = 0.18f), glow2 = Color(0xFF4FD1FF).copy(alpha = 0.14f),
            snow = false, aurora = false, isDark = false
        )
        VibeThemeMode.EVENING -> VibePalette(
            bg1 = customBg ?: Color(0xFF140A20), bg2 = Color(0xFF2A1038),
            glow1 = Color(0xFFFF7A59).copy(alpha = 0.24f), glow2 = accent.copy(alpha = 0.2f),
            snow = false, aurora = false, isDark = true
        )
        VibeThemeMode.NIGHT -> VibePalette(
            bg1 = customBg ?: Color(0xFF05030E), bg2 = Color(0xFF0B0620),
            glow1 = accent.copy(alpha = 0.12f), glow2 = Color(0xFF2E4FA0).copy(alpha = 0.14f),
            snow = false, aurora = auroraAllowed && Random().nextDouble() < 0.65, isDark = true
        )
        VibeThemeMode.WINTER -> VibePalette(
            bg1 = customBg ?: Color(0xFF071228), bg2 = Color(0xFF123A5E),
            glow1 = Color(0xFF7FE7FF).copy(alpha = 0.28f), glow2 = Color(0xFFB6E3FF).copy(alpha = 0.2f),
            snow = true, aurora = auroraAllowed && Random().nextDouble() < 0.65, isDark = true
        )
        else -> VibePalette(Color(0xFF080412), Color(0xFF140B2E), accent.copy(alpha = 0.18f), Color(0xFF4FD1FF).copy(alpha = 0.12f), false, false, true)
    }
}

data class Flake(val x: Float, val y: Float, val r: Float, val speed: Float, val drift: Float, val alpha: Float, val seed: Int)

/** Слой снежинок и северного сияния, рисуется поверх фона. */
@Composable
fun SnowOverlay(
    modifier: Modifier = Modifier,
    snow: Boolean,
    aurora: Boolean,
    night: Boolean,
    denseOverride: Int? = null,
    particles: List<Flake>? = null
) {
    val flakes = particles ?: remember(snow, denseOverride, night) {
        if (!snow) emptyList()
        else {
            val rnd = Random()
            val count = denseOverride ?: if (night) 22 else 55
            List(count) {
                Flake(
                    x = rnd.nextFloat(),
                    y = rnd.nextFloat(),
                    r = if (rnd.nextBoolean()) 2f + rnd.nextFloat() * 3f else 6f + rnd.nextFloat() * 8f,
                    speed = 0.00006f + rnd.nextFloat() * 0.00018f,
                    drift = (rnd.nextFloat() - 0.5f) * 0.00008f,
                    alpha = 0.35f + rnd.nextFloat() * 0.55f,
                    seed = rnd.nextInt()
                )
            }
        }
    }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(snow || aurora) {
        while (snow || aurora) {
            t += 16f
            delay(16)
        }
    }
    Canvas(modifier.fillMaxSize()) {
        if (aurora) drawAurora(t)
        flakes.forEach { f ->
            val y = ((f.y + t * f.speed) % 1f) * size.height
            val x = ((f.x + t * f.drift + sin((t * 0.001f) + f.seed) * 0.01f) % 1f) * size.width
            drawSnowflake(Offset(x, y), f.r, Color.White.copy(alpha = f.alpha), f.seed)
        }
    }
}

private fun DrawScope.drawAurora(t: Float) {
    val w = size.width; val h = size.height
    for (band in 0..2) {
        val path = Path()
        val baseY = h * (0.16f + band * 0.09f)
        path.moveTo(0f, baseY)
        var x = 0f
        while (x <= w) {
            val y = baseY + sin(x * 0.006f + t * 0.00035f + band) * (26f + band * 12f)
            path.lineTo(x, y)
            x += 12f
        }
        path.lineTo(w, 0f); path.lineTo(0f, 0f); path.close()
        val c = listOf(Color(0xFF6FFFD4), Color(0xFF7AA8FF), Color(0xFFC08BFF))[band]
        drawPath(path, c.copy(alpha = 0.10f))
    }
}

private fun DrawScope.drawSnowflake(pos: Offset, radius: Float, color: Color, seed: Int) {
    val rnd = java.util.Random(seed.toLong())
    rotate(rnd.nextFloat() * 360f, pos) {
        for (i in 0 until 6) {
            val a = i * 60f
            val end = Offset(pos.x + cos(a * PI.toFloat() / 180f) * radius, pos.y + sin(a * PI.toFloat() / 180f) * radius)
            drawLine(color, pos, end, strokeWidth = maxOf(1f, radius * 0.16f))
            val arm = radius * 0.45f
            val b1 = a + 35f; val b2 = a - 35f
            val mid = Offset(pos.x + cos(a * PI.toFloat() / 180f) * arm, pos.y + sin(a * PI.toFloat() / 180f) * arm)
            drawLine(color, mid, Offset(mid.x + cos(b1 * PI.toFloat() / 180f) * arm * 0.4f, mid.y + sin(b1 * PI.toFloat() / 180f) * arm * 0.4f), strokeWidth = 1f)
            drawLine(color, mid, Offset(mid.x + cos(b2 * PI.toFloat() / 180f) * arm * 0.4f, mid.y + sin(b2 * PI.toFloat() / 180f) * arm * 0.4f), strokeWidth = 1f)
        }
    }
}

/** Снег, осевший на объекте (плеере): тонкая шапка сверху. */
@Composable
fun SnowCap(modifier: Modifier = Modifier, fall: Boolean) {
    Canvas(modifier) {
        val w = size.width
        drawLine(Color.White.copy(alpha = 0.75f), Offset(0f, 2f), Offset(w, 2f), strokeWidth = if (fall) 3f else 6f)
        var x = 0f
        while (x <= w) {
            val r = (x % 7f + 3f)
            drawCircle(Color.White.copy(alpha = 0.55f), radius = r, center = Offset(x, 3f))
            x += 18f
        }
    }
}

@Composable
fun WinterBackdrop(modifier: Modifier = Modifier, onApplied: (() -> Unit)? = null) {
    Box(modifier) { SnowOverlay(Modifier.fillMaxSize(), snow = true, aurora = true, night = false, denseOverride = 70) }
}
