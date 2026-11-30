package com.balajitechlabs.quickdash.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class NeuralParticleDotSeed(
    val xFrac: Float,
    val yFrac: Float,
    val phase: Float,
    val speedMul: Float,
    val sizeNorm: Float,
)

private val NeuralParticleEaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

/**
 * Reusable Neural Expressive sparkling micro-dot overlay for pills, cards, or overlays.
 * Saved in kit/ for future features.
 */
@Composable
fun QuickDashNeuralSparkles(
    trigger: Int,
    modifier: Modifier = Modifier,
    focusStartFrac: Float = 0f,
    focusEndFrac: Float = 1f,
) {
    val scheme = MaterialTheme.colorScheme
    val burst = remember { Animatable(0f) }
    val ambientTransition = rememberInfiniteTransition(label = "neuralAmbient")
    val ambientPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "neuralPhase",
    )

    val seeds = remember {
        List(72) { idx ->
            NeuralParticleDotSeed(
                xFrac = ((idx * 0.618034f) % 1f),
                yFrac = ((idx * 0.381966f + 0.13f) % 1f),
                phase = idx * 0.83f,
                speedMul = 0.75f + 0.55f * ((idx * 29 % 100) / 100f),
                sizeNorm = 0.45f + 0.55f * ((idx * 47 % 100) / 100f),
            )
        }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            burst.snapTo(0f)
            burst.animateTo(1f, tween(durationMillis = 1400, easing = LinearEasing))
        }
    }

    val p = burst.value
    val burstEnvelope = if (p > 0f && p < 1f) {
        if (p < 0.18f) {
            NeuralParticleEaseOut.transform(p / 0.18f)
        } else {
            1f - NeuralParticleEaseOut.transform((p - 0.18f) / 0.82f)
        }
    } else {
        0f
    }

    val intensity = maxOf(0.22f, burstEnvelope)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val time = ambientPhase + p * 5.2f

        seeds.forEach { s ->
            val driftScale = 1f + burstEnvelope * 1.4f
            val driftX = cos(time * s.speedMul + s.phase) * 5.5.dp.toPx() * driftScale
            val driftY = sin(time * 1.35f * s.speedMul + s.phase) * 3.5.dp.toPx() * driftScale
            val x = (s.xFrac * w + driftX).coerceIn(4f, w - 4f)
            val y = (s.yFrac * h + driftY).coerceIn(4f, h - 4f)

            val xNorm = x / w
            val inFocus = xNorm in focusStartFrac..focusEndFrac
            val twinkle = 0.45f + 0.55f * sin(time * 2.8f + s.phase)
            val baseAlpha = if (inFocus) 0.92f else (0.18f + 0.52f * burstEnvelope)
            val alpha = (intensity * twinkle * baseAlpha).coerceIn(0f, 1f)
            if (alpha > 0.03f) {
                val coreRadius = (0.75f + 1.15f * s.sizeNorm * twinkle).dp.toPx()
                val dotColor = if (inFocus) scheme.onPrimary else scheme.primary
                drawCircle(
                    color = dotColor.copy(alpha = alpha * 0.28f),
                    radius = coreRadius * 2.2f,
                    center = Offset(x, y),
                )
                drawCircle(
                    color = dotColor.copy(alpha = alpha),
                    radius = coreRadius,
                    center = Offset(x, y),
                )
            }
        }
    }
}
