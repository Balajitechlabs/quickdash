package com.balajitechlabs.quickdash.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SmoothEaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

/**
 * Shared top status-bar blur + soft vertical fade overlay so scrolled content
 * smoothly blurs and fades behind the status bar across Onboarding and Main screens.
 */
@Composable
fun QuickDashTopStatusFade(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    height: Dp = 116.dp,
) {
    val bg = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeMaterials.ultraThin(),
                    )
                } else {
                    Modifier
                },
            )
            .background(
                Brush.verticalGradient(
                    0.0f to bg,
                    0.38f to bg.copy(alpha = 0.88f),
                    0.72f to bg.copy(alpha = 0.35f),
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
