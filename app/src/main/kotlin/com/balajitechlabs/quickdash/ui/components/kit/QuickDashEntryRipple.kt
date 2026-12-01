package com.balajitechlabs.quickdash.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

private val RippleEase = CubicBezierEasing(0.08f, 0.82f, 0.18f, 1.0f)

/**
 * Full-screen expanding liquid ripple played once when QuickDash Float or Search opens.
 */
@Composable
fun QuickDashEntryRipple(
    modifier: Modifier = Modifier,
    originFromBottom: Boolean = false,
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = RippleEase),
        )
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(
            x = size.width / 2f,
            y = if (originFromBottom) size.height * 0.84f else size.height * 0.5f,
        )
        val maxRadius = hypot(size.width, size.height) * 0.72f
        val radius = maxRadius * p
        val alpha = (1f - p).coerceIn(0f, 1f)

        if (radius > 4f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        primary.copy(alpha = 0.20f * alpha),
                        tertiary.copy(alpha = 0.14f * alpha),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = primary.copy(alpha = 0.48f * alpha),
                radius = radius * 0.92f,
                center = center,
                style = Stroke(width = (3.5f * (1f - p * 0.5f)).dp.toPx()),
            )
        }
    }
}
