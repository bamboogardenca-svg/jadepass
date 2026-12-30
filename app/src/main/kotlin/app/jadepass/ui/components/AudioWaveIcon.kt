package app.jadepass.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * 3-bar soundwave icon that animates ONLY while isPlaying is true (zero idle GPU work).
 */
@Composable
fun AudioWaveIcon(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val heights = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "wave")
        listOf(0, 140, 280).map { delay ->
            transition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480, delayMillis = delay, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$delay"
            ).value
        }
    } else {
        listOf(0.55f, 0.95f, 0.65f)
    }

    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEach { scale ->
            Box(
                modifier = Modifier
                    .width(2.2.dp)
                    .height(12.dp)
                    .graphicsLayer { scaleY = scale }
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun JadePassLogoBadge(
    backgroundColor: Color = Color(0xFF1B6B55),
    modifier: Modifier = Modifier
) {
    // Always use deep brand jade (#1B6B55) so cream (#F6F3EC) & amber (#E2A856) strokes
    // satisfy non-text WCAG contrast in BOTH Night Market and Paper Tea themes.
    val badgeBg = if (backgroundColor == Color(0xFF3CB592)) Color(0xFF1B6B55) else backgroundColor
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(badgeBg),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            drawLine(
                color = Color(0xFFF6F3EC),
                start = androidx.compose.ui.geometry.Offset(w * 0.12f, h * 0.34f),
                end = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.34f),
                strokeWidth = 3.2.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFF6F3EC),
                start = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.66f),
                end = androidx.compose.ui.geometry.Offset(w * 0.88f, h * 0.66f),
                strokeWidth = 3.2.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE2A856),
                start = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.34f),
                end = androidx.compose.ui.geometry.Offset(w * 0.60f, h * 0.66f),
                strokeWidth = 3.0.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}
