package com.balajitechlabs.quickdash.ui.components

import android.graphics.Matrix
import android.graphics.SweepGradient as AndroidSweepGradient
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.ui.theme.isQuickDashDarkTheme
import kotlinx.coroutines.launch

enum class EdgeEffectStyle {
    GLOW,
    SWEEP,
}

data class EdgeNotificationBanner(
    val id: Long,
    val title: String,
    val subtitle: String,
    val badge: String,
    val style: EdgeEffectStyle,
    val accentColor: Color,
    val isOffState: Boolean = false,
)

/**
 * App-wide edge feedback callback:
 * (title, subtitle, badge, enabled) -> triggers SWEEP when enabled=true, dashed GLOW when enabled=false.
 */
val LocalEdgeFeedback = staticCompositionLocalOf<(String, String, String, Boolean) -> Unit> {
    { _, _, _, _ -> }
}

private val EffectEaseOut = CubicBezierEasing(0.12f, 0.85f, 0.25f, 1.0f)

/**
 * Adds a sweeping diagonal specular sheen, neutral luminous rim glow, and damped liquid spring
 * wobble whenever the target is tapped.
 */
fun Modifier.liquidTapGlow(
    pulseTrigger: Long,
    shape: Shape = CircleShape,
    glowColor: Color = Color.Unspecified,
): Modifier = composed {
    val isDark = isQuickDashDarkTheme()
    val neutralGlow = if (glowColor != Color.Unspecified) {
        glowColor
    } else if (isDark) {
        Color.White
    } else {
        Color.Black
    }

    val progress = remember { Animatable(1f) }
    val wobbleScaleX = remember { Animatable(1f) }
    val wobbleScaleY = remember { Animatable(1f) }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0L) {
            launch {
                progress.snapTo(0f)
                progress.animateTo(1f, tween(durationMillis = 620, easing = EffectEaseOut))
            }
            launch {
                wobbleScaleX.snapTo(1.045f)
                wobbleScaleX.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 460f))
            }
            launch {
                wobbleScaleY.snapTo(0.96f)
                wobbleScaleY.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 460f))
            }
        }
    }

    this
        .graphicsLayer {
            scaleX = wobbleScaleX.value
            scaleY = wobbleScaleY.value
        }
        .drawWithContent {
            drawContent()
            val p = progress.value
            if (p < 1f) {
                val fade = (1f - p)
                val outline = shape.createOutline(size, layoutDirection, this)
                val path = androidx.compose.ui.graphics.Path().apply {
                    when (outline) {
                        is androidx.compose.ui.graphics.Outline.Generic -> addPath(outline.path)
                        is androidx.compose.ui.graphics.Outline.Rounded -> addRoundRect(outline.roundRect)
                        is androidx.compose.ui.graphics.Outline.Rectangle -> addRect(outline.rect)
                    }
                }

                clipPath(path) {
                    val sweepX = (-0.35f + p * 1.7f) * size.width
                    val beamWidth = size.width * 0.48f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                neutralGlow.copy(alpha = 0.24f * fade),
                                neutralGlow.copy(alpha = 0.42f * fade),
                                neutralGlow.copy(alpha = 0.24f * fade),
                                Color.Transparent,
                            ),
                            start = Offset(sweepX - beamWidth / 2f, 0f),
                            end = Offset(sweepX + beamWidth / 2f, size.height),
                        ),
                    )
                }

                drawOutline(
                    outline = outline,
                    color = neutralGlow.copy(alpha = 0.55f * fade),
                    style = Stroke(width = (2.2.dp.toPx() * (1f - p * 0.45f)).coerceAtLeast(1f)),
                )
            }
        }
}

/**
 * Renders a clean Essentials-inspired edge sweep (on enable/grant) or dashed edge pulse (on disable)
 * around the screen perimeter without popup banners.
 */
@Composable
fun EdgeNotificationOverlay(
    banner: EdgeNotificationBanner?,
    modifier: Modifier = Modifier,
) {
    val isDark = isQuickDashDarkTheme()
    val neutralEdge = if (isDark) Color.White else Color.Black
    val progress = remember { Animatable(1f) }

    LaunchedEffect(banner?.id) {
        if (banner != null) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (banner.isOffState) 1050 else 1650,
                    easing = EffectEaseOut,
                ),
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (banner != null && progress.value < 1f) {
            val t = progress.value
            val fadeAlpha = when {
                t < 0.14f -> t / 0.14f
                t > 0.65f -> ((1f - t) / 0.35f).coerceIn(0f, 1f)
                else -> 1f
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val accent = banner.accentColor
                val corner = CornerRadius(34.dp.toPx(), 34.dp.toPx())

                if (banner.isOffState || banner.style == EdgeEffectStyle.GLOW) {
                    val dashLen = 18.dp.toPx()
                    val gapLen = 12.dp.toPx()
                    drawRoundRect(
                        color = neutralEdge.copy(alpha = 0.72f * fadeAlpha),
                        topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                        size = Size(w - 6.dp.toPx(), h - 6.dp.toPx()),
                        cornerRadius = corner,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(dashLen, gapLen),
                                phase = t * 180f,
                            ),
                        ),
                    )
                } else {
                    // Synchronized soft perimeter edge glow + smooth sweeping beam
                    val glowStroke = 18.dp.toPx() * (1f - t * 0.28f)
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                neutralEdge.copy(alpha = 0.18f * fadeAlpha),
                                accent.copy(alpha = 0.28f * fadeAlpha),
                            ),
                            center = Offset(w / 2f, h / 2f),
                            radius = maxOf(w, h) * 0.62f,
                        ),
                        cornerRadius = corner,
                        style = Stroke(width = glowStroke),
                    )

                    val angle = -t * 320f
                    val shader = AndroidSweepGradient(
                        w / 2f,
                        h / 2f,
                        intArrayOf(
                            Color.Transparent.toArgb(),
                            neutralEdge.copy(alpha = 0.85f * fadeAlpha).toArgb(),
                            accent.copy(alpha = 0.80f * fadeAlpha).toArgb(),
                            Color.Transparent.toArgb(),
                            neutralEdge.copy(alpha = 0.35f * fadeAlpha).toArgb(),
                            Color.Transparent.toArgb(),
                        ),
                        floatArrayOf(0f, 0.20f, 0.34f, 0.50f, 0.78f, 1f),
                    )
                    val matrix = Matrix().apply { setRotate(angle, w / 2f, h / 2f) }
                    shader.setLocalMatrix(matrix)
                    drawRoundRect(
                        brush = ShaderBrush(shader),
                        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                        size = Size(w - 4.dp.toPx(), h - 4.dp.toPx()),
                        cornerRadius = corner,
                        style = Stroke(width = 4.dp.toPx()),
                    )
                }
            }
        }
    }
}
