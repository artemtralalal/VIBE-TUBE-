package com.vibetube.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

/**
 * Полноценная кнопка лайка: иконка рисуется вручную (материал-вектор),
 * при нажатии пружинит, вылетают «новогодние игрушки» (конфетти)
 * и рядом появляется подпись счётчика.
 */
@Composable
fun LikeButton(
    liked: Boolean,
    count: Int,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit
) {
    var burst by remember { mutableIntStateOf(0) }
    var labelVisible by remember { mutableStateOf(liked) }
    val scale = remember { Animatable(1f) }
    val interaction = remember { MutableInteractionSource() }

    LaunchedEffect(liked) {
        labelVisible = true
        scale.animateTo(1.45f, spring(dampingRatio = 0.35f, stiffness = 500f))
        scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 300f))
        if (liked) burst++
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (burst > 0) {
            key(burst) {
                ConfettiBurst(Modifier.matchParentSize())
            }
        }
        Row(
            modifier = Modifier
                .clickable(interaction, indication = null) { onToggle() }
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Лайк",
                tint = if (liked) Color(0xFFFF4D7A) else Color.White,
                modifier = Modifier.size(30.dp).graphicsLayerScale(scale.value)
            )
            if (labelVisible) {
                androidx.compose.animation.AnimatedVisibility(visible = true, enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandHorizontally()) {
                    Text(
                        text = if (liked) "один" else "$count",
                        color = if (liked) Color(0xFFFF4D7A) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Modifier.graphicsLayerScale(s: Float): Modifier = this.then(
    graphicsLayer(scaleX = s, scaleY = s)
)

@Composable
private fun ConfettiBurst(modifier: Modifier) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (t < 1f) { t += 0.02f; delay(16) }
    }
    val parts = remember { List(14) { i ->
        val a = (i / 14f) * 2f * PI.toFloat()
        Triple(cos(a), sin(a), Random.nextFloat())
    } }
    Canvas(modifier) {
        val cx = size.width / 2; val cy = size.height / 2
        parts.forEach { (dx, dy, r) ->
            val p = t * (60f + r * 50f)
            val x = cx + dx * p
            val y = cy + dy * p + t * t * 90f
            rotate(t * 720f + r * 360f, Offset(x, y)) {
                val c = listOf(Color(0xFFFF4D7A), Color(0xFF7FE7FF), Color(0xFFFFD166), Color(0xFFB08BFF))[(r * 4).toInt().coerceIn(0, 3)]
                drawCircle(c.copy(alpha = 1f - t), radius = 4f + r * 3f, center = Offset(x, y))
            }
        }
    }
}
