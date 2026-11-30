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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import kotlinx.coroutines.delay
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

/**
 * Gemini-style Neural Edge Aurora: an animated multi-color iridescent halo
 * that sweeps along the screen perimeter and top nav bar, breathes in, and fades out.
 */
@Composable
fun QuickDashNeuralEdgeAurora(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 950, easing = LinearEasing))
        }
    }

    val p = progress.value
    if (p > 0f && p < 1f) {
        // Fast smooth rise (0..0.25), graceful decay (0.25..1.0)
        val envelope = if (p < 0.25f) {
            SmoothEaseOut.transform(p / 0.25f)
        } else {
            1f - SmoothEaseOut.transform((p - 0.25f) / 0.75f)
        }
        val sweepAngle = p * 220f
        val auroraColors = listOf(
            scheme.primary,
            Color(0xFF4FC3F7),
            Color(0xFFB388FF),
            scheme.tertiary,
            Color(0xFFFF80AB),
            scheme.secondary,
            scheme.primary,
        )

        Canvas(modifier = modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val corner = 34.dp.toPx()

            // Top-edge luminous neural bloom under the nav bar
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color(0xFF4FC3F7).copy(alpha = 0.24f * envelope),
                    0.35f to Color(0xFFB388FF).copy(alpha = 0.14f * envelope),
                    1.0f to Color.Transparent,
                    startY = 0f,
                    endY = 190.dp.toPx(),
                ),
                size = Size(w, 190.dp.toPx()),
            )

            // Rotating multi-color neural edge aurora around the screen perimeter
            rotate(degrees = sweepAngle, pivot = center) {
                val sweepBrush = Brush.sweepGradient(
                    colors = auroraColors.map { it.copy(alpha = 0.42f * envelope) },
                    center = center,
                )
                // Soft outer glow stroke
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 22.dp.toPx()),
                )
                // Crisp inner neural highlight
                drawRoundRect(
                    brush = Brush.sweepGradient(
                        colors = auroraColors.map { it.copy(alpha = 0.75f * envelope) },
                        center = center,
                    ),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 3.5.dp.toPx()),
                )
            }
        }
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
