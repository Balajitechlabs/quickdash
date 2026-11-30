package com.balajitechlabs.quickdash.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * Renders an Essentials-inspired neutral & accent edge lighting effect (SWEEP on enable,
 * dashed GLOW on disable) paired with an interactive, tap-to-expand Liquid Island pill at the top.
 */
@Composable
fun EdgeNotificationOverlay(
    banner: EdgeNotificationBanner?,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val isDark = isQuickDashDarkTheme()
    val neutralEdge = if (isDark) Color.White else Color.Black

    val progress = remember { Animatable(0f) }
    var expanded by remember(banner?.id) { mutableStateOf(false) }
    var islandTapPulse by remember { mutableLongStateOf(0L) }

    LaunchedEffect(banner?.id, islandTapPulse) {
        if (banner != null) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = EffectEaseOut),
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (banner != null && progress.value < 1f) {
            val t = progress.value
            val fadeAlpha = when {
                t < 0.14f -> t / 0.14f
                t > 0.70f -> ((1f - t) / 0.30f).coerceIn(0f, 1f)
                else -> 1f
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val accent = banner.accentColor
                val corner = CornerRadius(34.dp.toPx(), 34.dp.toPx())

                when (banner.style) {
                    EdgeEffectStyle.GLOW -> {
                        if (banner.isOffState) {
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
                            val glowStroke = 20.dp.toPx() * (1f - t * 0.35f)
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        neutralEdge.copy(alpha = 0.24f * fadeAlpha),
                                        accent.copy(alpha = 0.32f * fadeAlpha),
                                    ),
                                    center = Offset(w / 2f, h / 2f),
                                    radius = maxOf(w, h) * 0.62f,
                                ),
                                cornerRadius = corner,
                                style = Stroke(width = glowStroke),
                            )
                            drawRoundRect(
                                color = neutralEdge.copy(alpha = 0.65f * fadeAlpha),
                                cornerRadius = corner,
                                style = Stroke(width = 2.5.dp.toPx()),
                            )
                        }
                    }

                    EdgeEffectStyle.SWEEP -> {
                        val angle = t * 360f
                        rotate(degrees = angle, pivot = Offset(w / 2f, h / 2f)) {
                            drawRoundRect(
                                brush = Brush.sweepGradient(
                                    0.0f to Color.Transparent,
                                    0.22f to neutralEdge.copy(alpha = 0.85f * fadeAlpha),
                                    0.32f to accent.copy(alpha = 0.75f * fadeAlpha),
                                    0.48f to Color.Transparent,
                                    0.75f to neutralEdge.copy(alpha = 0.5f * fadeAlpha),
                                    1.0f to Color.Transparent,
                                    center = Offset(w / 2f, h / 2f),
                                ),
                                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                                size = Size(w - 4.dp.toPx(), h - 4.dp.toPx()),
                                cornerRadius = corner,
                                style = Stroke(width = 4.5.dp.toPx()),
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = banner != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { -it * 2 },
            ) + scaleIn(
                initialScale = 0.84f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                animationSpec = tween(220),
                targetOffsetY = { -it * 2 },
            ) + scaleOut(targetScale = 0.90f, animationSpec = tween(180)) + fadeOut(tween(180)),
        ) {
            val active = banner ?: return@AnimatedVisibility
            val scheme = MaterialTheme.colorScheme
            val islandShape = RoundedCornerShape(26.dp)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidTapGlow(
                        pulseTrigger = islandTapPulse,
                        shape = islandShape,
                        glowColor = neutralEdge,
                    )
                    .animateContentSize(spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
                    .clip(islandShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        expanded = !expanded
                        scope.launch { islandTapPulse = System.nanoTime() }
                    },
                shape = islandShape,
                color = scheme.surfaceContainerHighest.copy(alpha = 0.96f),
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, neutralEdge.copy(alpha = 0.22f)),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(active.accentColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = active.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = scheme.surface,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = active.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = active.subtitle,
                                fontSize = 11.sp,
                                color = scheme.onSurfaceVariant,
                                maxLines = if (expanded) 3 else 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (expanded) {
                        Text(
                            text = "Tap island to collapse",
                            fontSize = 10.sp,
                            color = scheme.onSurfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.padding(start = 40.dp, top = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
