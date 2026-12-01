package com.balajitechlabs.quickdash.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.launch

private val SmoothEaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

/**
 * Shared top status-bar progressive blur + feather-soft fade overlay so scrolled content
 * smoothly blurs and dissolves behind the status bar with zero sharp bottom edge or dark band.
 */
@Composable
fun QuickDashTopStatusFade(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    extraHeight: Dp = 54.dp,
) {
    val bg = MaterialTheme.colorScheme.background
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val totalHeight = statusTop + extraHeight
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeBlurStyle {
                            blurRadius(18.dp)
                            backgroundColor(Color.Transparent)
                            progressive(
                                HazeProgressive.verticalGradient(
                                    startIntensity = 1f,
                                    endIntensity = 0f,
                                ),
                            )
                        },
                    )
                } else {
                    Modifier
                },
            )
            .background(
                Brush.verticalGradient(
                    0.0f to bg.copy(alpha = 0.65f),
                    0.45f to bg.copy(alpha = 0.22f),
                    1.0f to Color.Transparent,
                ),
            ),
    )
}

/**
 * Subtle top-edge tinted glow wave that sweeps downward from the top nav bar
 * whenever [trigger] increments (used on Home / Settings tab change).
 */
@Composable
fun QuickDashTopGlowWave(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 520, easing = SmoothEaseOut))
        }
    }

    val p = progress.value
    if (p > 0f && p < 1f) {
        val alpha = (1f - p) * 0.24f
        val sweepHeight = (120f + 140f * p).dp
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(sweepHeight)
                .background(
                    Brush.verticalGradient(
                        0.0f to primary.copy(alpha = alpha),
                        0.45f to primary.copy(alpha = alpha * 0.45f),
                        1.0f to Color.Transparent,
                    ),
                ),
        )
    }
}

private data class NeuralParticleSeed(
    val angle: Float,
    val radialNorm: Float,
    val phase: Float,
    val speedMul: Float,
    val sizeNorm: Float,
    val isAccent: Boolean,
)

/**
 * Neural Expressive Particle Field (inspired by Essentials' GeminiParticlePill):
 * sparkling micro-dots that drift, swirl, and fade smoothly around the top nav pill
 * whenever [trigger] increments on tab/page change.
 */
@Composable
fun QuickDashNeuralParticles(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val progress = remember { Animatable(0f) }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val seeds = remember {
        List(110) { idx ->
            val golden = (idx * 2.3999632f) % (2f * PI.toFloat())
            val r = sqrt((idx + 0.5f) / 110f)
            NeuralParticleSeed(
                angle = golden,
                radialNorm = r,
                phase = (idx * 0.618034f) * 2f * PI.toFloat(),
                speedMul = 0.7f + 0.6f * ((idx * 37 % 100) / 100f),
                sizeNorm = 0.45f + 0.55f * ((idx * 53 % 100) / 100f),
                isAccent = idx % 3 == 0,
            )
        }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 1250, easing = LinearEasing))
        }
    }

    val p = progress.value
    if (p > 0f && p < 1f) {
        val envelope = if (p < 0.2f) {
            SmoothEaseOut.transform(p / 0.2f)
        } else {
            1f - SmoothEaseOut.transform((p - 0.2f) / 0.8f)
        }

        Canvas(modifier = modifier.fillMaxSize()) {
            val pillCenterX = size.width / 2f
            val pillCenterY = statusTop.toPx() + 8.dp.toPx() + 23.dp.toPx()
            val halfPillW = 98.dp.toPx()
            val halfPillH = 23.dp.toPx()
            val outerBand = 66.dp.toPx()
            val driftAmp = 14.dp.toPx()
            val time = p * 4.2f

            seeds.forEach { s ->
                val bandOffset = s.radialNorm * outerBand
                val rx = halfPillW + bandOffset
                val ry = halfPillH + bandOffset * 0.85f
                val theta = s.angle + time * 0.18f * s.speedMul
                val swirlX = cos(time * s.speedMul + s.phase) * driftAmp * (0.4f + 0.6f * s.radialNorm)
                val swirlY = sin(time * 1.15f * s.speedMul + s.phase) * driftAmp * (0.4f + 0.6f * s.radialNorm)

                val x = pillCenterX + cos(theta) * rx + swirlX
                val y = pillCenterY + sin(theta) * ry + swirlY

                val falloff = (1f - s.radialNorm).pow(2.2f)
                val twinkle = 0.55f + 0.45f * sin(time * 3.1f + s.phase)
                val dotAlpha = (envelope * falloff * twinkle * 0.85f).coerceIn(0f, 1f)
                if (dotAlpha > 0.02f) {
                    val dotRadius = (0.7f + 1.3f * s.sizeNorm * twinkle).dp.toPx()
                    val dotColor = if (s.isAccent) scheme.tertiary else scheme.primary
                    drawCircle(
                        color = dotColor.copy(alpha = dotAlpha),
                        radius = dotRadius,
                        center = Offset(x, y),
                    )
                }
            }
        }
    }
}

/**
 * Smoothly masks scrolled content near the top status bar & nav bar using [BlendMode.DstIn]
 * so titles and cards dissolve cleanly to 0% opacity without darkening the background.
 */
fun Modifier.topEdgeFadeMask(
    extraFadeHeight: Dp = 78.dp,
): Modifier = composed {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val fadeEndPx = with(androidx.compose.ui.platform.LocalDensity.current) {
        (statusTop + extraFadeHeight).toPx()
    }
    val fadeStartPx = with(androidx.compose.ui.platform.LocalDensity.current) {
        (statusTop + 14.dp).toPx()
    }
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    (fadeStartPx / fadeEndPx).coerceIn(0.05f, 0.45f) to Color.Transparent,
                    1.0f to Color.Black,
                    startY = 0f,
                    endY = fadeEndPx,
                ),
                size = androidx.compose.ui.geometry.Size(size.width, fadeEndPx),
                blendMode = BlendMode.DstIn,
            )
        }
}

/**
 * Staggered rise-and-fade landing modifier: gently slides up 16.dp and fades in
 * one by one as a page or screen lands.
 */
fun Modifier.staggeredRiseIn(
    index: Int,
    key: Any? = Unit,
    staggerMs: Int = 45,
): Modifier = composed {
    val reveal = remember(key, index) { Animatable(0f) }
    LaunchedEffect(key, index) {
        delay((index * staggerMs).toLong())
        reveal.animateTo(1f, tween(durationMillis = 320, easing = SmoothEaseOut))
    }
    graphicsLayer {
        val v = reveal.value
        alpha = v
        translationY = (1f - v) * 16.dp.toPx()
    }
}
