package com.vibetube.app.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vibetube.app.ui.theme.*

@Composable
fun VibeBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(VibeBg, VibeBg2, Color(0xFF09051A)))
        )
    ) {
        Box(Modifier.matchParentSize().background(Brush.radialGradient(listOf(VibePurple.copy(alpha = 0.18f), Color.Transparent), radius = 900f)))
        Box(Modifier.matchParentSize().background(Brush.radialGradient(listOf(VibeBlue.copy(alpha = 0.12f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(900f, 300f), radius = 800f)))
        content()
    }
}

@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    alpha: Float = 0.10f,
    borderAlpha: Float = 0.18f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = alpha + 0.06f), Color.White.copy(alpha = alpha))
                )
            )
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = borderAlpha), VibePurple.copy(alpha = 0.18f))), shape)
    , content = content)
}

@Composable
fun GlassButtonBg(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(18.dp), highlight: Boolean = false, content: @Composable BoxScope.() -> Unit) {
    val colors = if (highlight) listOf(VibePurple.copy(alpha = 0.55f), VibeBlue.copy(alpha = 0.35f))
    else listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f))
    Box(
        modifier = modifier.clip(shape)
            .background(Brush.linearGradient(colors))
            .border(1.dp, Color.White.copy(alpha = if (highlight) 0.28f else 0.14f), shape),
        content = content
    )
}
