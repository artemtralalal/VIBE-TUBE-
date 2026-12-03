package com.vibetube.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VibeBg = Color(0xFF080412)
val VibeBg2 = Color(0xFF140B2E)
val VibePurple = Color(0xFF7B61FF)
val VibeBlue = Color(0xFF4FD1FF)
val VibePink = Color(0xFFB06CFF)
val GlassWhite = Color(0x1AFFFFFF)
val GlassBorder = Color(0x33FFFFFF)
val TextPrimary = Color(0xFFF4F1FF)
val TextSecondary = Color(0xB3D9D2F2)

private val DarkScheme = darkColorScheme(
    primary = VibePurple,
    secondary = VibeBlue,
    background = VibeBg,
    surface = Color(0xFF120A24),
    onPrimary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

private val LightScheme = lightColorScheme(
    primary = VibePurple,
    secondary = VibeBlue,
    background = Color(0xFFF6F2FF),
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = Color(0xFF1A1330),
    onSurface = Color(0xFF1A1330),
)

@Composable
fun VibeTubeTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkScheme else LightScheme, content = content)
}
