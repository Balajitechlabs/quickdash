package com.balajitechlabs.quickdash.ui.components.kit

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Context-aware QuickDash top-center floating capsule dock:
 * - Top-level pages (Home / Settings): fixed-size 2-tab dock with live swipe-synced sliding pill
 * - Deep pages (e.g. Appearance): smoothly morphs into a compact Back + Title pill
 */
@Composable
fun QuickDashTopTabBar(
    pageOffset: Float,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    isDeepPage: Boolean = false,
    deepTitle: String = "",
    onBack: () -> Unit = {},
    particleTrigger: Int = 0,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val clamped = pageOffset.coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 8.dp)
            .width(196.dp)
            .height(46.dp)
            .clip(CircleShape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeMaterials.ultraThin(),
                    )
                } else {
                    Modifier
                },
            ),
        shape = CircleShape,
        color = scheme.surfaceContainerHigh.copy(alpha = if (hazeState != null) 0.72f else 0.95f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
            targetState = isDeepPage,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically { if (targetState) it / 3 else -it / 3 })
                    .togetherWith(fadeOut(tween(150)) + slideOutVertically { if (targetState) -it / 3 else it / 3 })
            },
            label = "topBarMode",
        ) { deep ->
            if (deep) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onBack()
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = deepTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                    )
                }
            } else {
                val travelPx = with(LocalDensity.current) { 92.dp.toPx() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Surface(
                        modifier = Modifier
                            .offset { IntOffset((clamped * travelPx).roundToInt(), 0) }
                            .width(92.dp)
                            .height(34.dp),
                        shape = CircleShape,
                        color = scheme.primary,
                    ) {}

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val items = listOf("Home", "Settings")
                        items.forEachIndexed { page, label ->
                            val focus = (1f - abs(clamped - page)).coerceIn(0f, 1f)
                            val tint = lerp(
                                scheme.onSurfaceVariant.copy(alpha = 0.72f),
                                scheme.onPrimary,
                                focus,
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Tab,
                                    ) {
                                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                        onSelectPage(page)
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                if (page == 0) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_launcher_monochrome),
                                        contentDescription = "Home",
                                        tint = tint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        tint = tint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tint,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
            }

            // Neural Expressive micro-sparkles clipped cleanly inside the nav bar capsule
            NavCapsuleNeuralParticles(
                trigger = particleTrigger,
                clampedOffset = if (isDeepPage) 0f else clamped,
                isDeepPage = isDeepPage,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private data class NavDotSeed(
    val xFrac: Float,
    val yFrac: Float,
    val phase: Float,
    val speedMul: Float,
    val sizeNorm: Float,
)

private val NavEaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

@Composable
private fun NavCapsuleNeuralParticles(
    trigger: Int,
    clampedOffset: Float,
    isDeepPage: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val burst = remember { Animatable(0f) }
    val ambientTransition = rememberInfiniteTransition(label = "navNeuralAmbient")
    val ambientPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "navNeuralPhase",
    )

    val seeds = remember {
        List(72) { idx ->
            NavDotSeed(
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
            NavEaseOut.transform(p / 0.18f)
        } else {
            1f - NavEaseOut.transform((p - 0.18f) / 0.82f)
        }
    } else {
        0f
    }

    // Subtle living shimmer while idle, vibrant swirl burst during swipe / tab change
    val swipingBoost = if (!isDeepPage && clampedOffset in 0.02f..0.98f) 0.65f else 0f
    val intensity = maxOf(0.22f, burstEnvelope, swipingBoost)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val time = ambientPhase + p * 5.2f
        val pillStart = if (isDeepPage) 0.04f else 0.03f + clampedOffset * 0.47f
        val pillEnd = if (isDeepPage) 0.24f else pillStart + 0.47f

        seeds.forEach { s ->
            val driftScale = 1f + burstEnvelope * 1.4f
            val driftX = cos(time * s.speedMul + s.phase) * 5.5.dp.toPx() * driftScale
            val driftY = sin(time * 1.35f * s.speedMul + s.phase) * 3.5.dp.toPx() * driftScale
            val x = (s.xFrac * w + driftX).coerceIn(4f, w - 4f)
            val y = (s.yFrac * h + driftY).coerceIn(4f, h - 4f)

            val xNorm = x / w
            val inActivePill = xNorm in pillStart..pillEnd
            val twinkle = 0.45f + 0.55f * sin(time * 2.8f + s.phase)
            val baseAlpha = if (inActivePill) 0.92f else (0.18f + 0.52f * burstEnvelope)
            val alpha = (intensity * twinkle * baseAlpha).coerceIn(0f, 1f)
            if (alpha > 0.03f) {
                val coreRadius = (0.75f + 1.15f * s.sizeNorm * twinkle).dp.toPx()
                val dotColor = if (inActivePill) scheme.onPrimary else scheme.primary
                // Soft outer halo
                drawCircle(
                    color = dotColor.copy(alpha = alpha * 0.28f),
                    radius = coreRadius * 2.2f,
                    center = Offset(x, y),
                )
                // Crisp sparkling dot core
                drawCircle(
                    color = dotColor.copy(alpha = alpha),
                    radius = coreRadius,
                    center = Offset(x, y),
                )
            }
        }
    }
}
