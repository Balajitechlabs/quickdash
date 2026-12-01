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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val colorKind: Int,
)

private val NeuralParticleEaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

/**
 * ChatGPT-style dreamy aurora veil + soft diagonal shimmer sweep + subtle Neural sparkles
 * designed to sit over a blurred preview (like the hidden Quick Pay QR card).
 */
@Composable
fun QuickDashAuroraVeil(
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "auroraVeil")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "auroraPhase",
    )
    val shimmerProgress by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "auroraShimmer",
    )

    val seeds = remember {
        List(36) { idx ->
            NeuralParticleDotSeed(
                xFrac = ((idx * 0.618034f) % 1f),
                yFrac = ((idx * 0.381966f + 0.13f) % 1f),
                phase = idx * 0.91f,
                speedMul = 0.6f + 0.45f * ((idx * 29 % 100) / 100f),
                sizeNorm = 0.4f + 0.6f * ((idx * 47 % 100) / 100f),
                colorKind = idx % 3,
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Dreamy drifting aurora gradient clouds (ChatGPT image-gen style)
        val c1 = Offset(w * (0.35f + 0.22f * cos(phase)), h * (0.32f + 0.18f * sin(phase)))
        val c2 = Offset(w * (0.68f + 0.20f * sin(phase * 1.3f)), h * (0.65f + 0.20f * cos(phase * 0.9f)))
        val c3 = Offset(w * (0.45f + 0.24f * cos(phase * 0.7f + 1.5f)), h * (0.72f + 0.16f * sin(phase * 1.1f)))

        drawRect(color = scheme.surface.copy(alpha = 0.28f))

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF64B5F6).copy(alpha = 0.45f), Color.Transparent),
                center = c1,
                radius = w * 0.68f,
            ),
            radius = w * 0.68f,
            center = c1,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFB388FF).copy(alpha = 0.42f), Color.Transparent),
                center = c2,
                radius = w * 0.65f,
            ),
            radius = w * 0.65f,
            center = c2,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(scheme.primary.copy(alpha = 0.36f), Color.Transparent),
                center = c3,
                radius = w * 0.62f,
            ),
            radius = w * 0.62f,
            center = c3,
        )

        // Soft diagonal luminous shimmer wave sweeping across the blurred card
        val sweepStart = Offset(w * (shimmerProgress - 0.35f), h * (shimmerProgress - 0.35f))
        val sweepEnd = Offset(w * (shimmerProgress + 0.35f), h * (shimmerProgress + 0.35f))
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                start = sweepStart,
                end = sweepEnd,
            ),
        )

        // Gentle floating star-dots inside the aurora
        seeds.forEach { s ->
            val x = (s.xFrac * w + cos(phase * s.speedMul + s.phase) * 5.dp.toPx()).coerceIn(6f, w - 6f)
            val y = (s.yFrac * h + sin(phase * 1.2f * s.speedMul + s.phase) * 5.dp.toPx()).coerceIn(6f, h - 6f)
            val twinkle = 0.25f + 0.75f * ((sin(phase * 2.2f + s.phase) + 1f) * 0.5f)
            val r = (0.7f + 0.95f * s.sizeNorm * twinkle).dp.toPx()
            drawCircle(
                color = Color.White.copy(alpha = twinkle * 0.7f),
                radius = r,
                center = Offset(x, y),
            )
        }
    }
}

/**
 * Reusable Neural Expressive sparkling micro-dot overlay for cards or overlays.
 */
@Composable
fun QuickDashNeuralSparkles(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val burst = remember { Animatable(0f) }
    val ambientTransition = rememberInfiniteTransition(label = "neuralAmbient")
    val ambientPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "neuralPhase",
    )

    val seeds = remember {
        List(84) { idx ->
            NeuralParticleDotSeed(
                xFrac = ((idx * 0.618034f) % 1f),
                yFrac = ((idx * 0.381966f + 0.13f) % 1f),
                phase = idx * 0.83f,
                speedMul = 0.75f + 0.55f * ((idx * 29 % 100) / 100f),
                sizeNorm = 0.45f + 0.55f * ((idx * 47 % 100) / 100f),
                colorKind = idx % 3,
            )
        }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            burst.snapTo(0f)
            burst.animateTo(1f, tween(durationMillis = 1200, easing = LinearEasing))
        }
    }

    val p = burst.value
    val burstEnvelope = if (p > 0f && p < 1f) {
        if (p < 0.2f) {
            NeuralParticleEaseOut.transform(p / 0.2f)
        } else {
            1f - NeuralParticleEaseOut.transform((p - 0.2f) / 0.8f)
        }
    } else {
        0f
    }

    val intensity = maxOf(0.58f, burstEnvelope)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val time = ambientPhase + p * 4.5f

        seeds.forEach { s ->
            val driftScale = 1f + burstEnvelope * 0.9f
            val driftX = cos(time * s.speedMul + s.phase) * 7.dp.toPx() * driftScale
            val driftY = sin(time * 1.25f * s.speedMul + s.phase) * 7.dp.toPx() * driftScale
            val x = (s.xFrac * w + driftX).coerceIn(6f, w - 6f)
            val y = (s.yFrac * h + driftY).coerceIn(6f, h - 6f)

            val twinkle = 0.35f + 0.65f * ((sin(time * 2.6f + s.phase) + 1f) * 0.5f)
            val alpha = (intensity * twinkle * 0.85f).coerceIn(0f, 1f)
            if (alpha > 0.04f) {
                val coreRadius = (0.85f + 1.25f * s.sizeNorm * twinkle).dp.toPx()
                val dotColor = when (s.colorKind) {
                    0 -> scheme.primary
                    1 -> scheme.tertiary
                    else -> Color.White
                }
                drawCircle(
                    color = dotColor.copy(alpha = alpha * 0.30f),
                    radius = coreRadius * 2.4f,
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
