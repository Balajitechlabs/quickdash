package com.balajitechlabs.quickdash.ui.components.kit

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.ui.components.AppRipple
import com.balajitechlabs.quickdash.ui.components.rememberRippleOrigin

/**
 * Reusable single-choice primary launch selector (Quick Search OR Floating Pills)
 * with a live animated mini-preview so users immediately see how each mode looks.
 */
@Composable
fun QuickDashPrimaryModeSelector(
    selectedTriggers: Set<String>,
    onSelectMode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val primaryMode = if ("Float" in selectedTriggers && "Search" !in selectedTriggers) "Float" else "Search"
    val primaryOptions = listOf(
        Triple("Search", stringResource(R.string.onboarding_trigger_search), Icons.Rounded.Search),
        Triple("Float", stringResource(R.string.onboarding_trigger_float), Icons.Rounded.Layers),
    )

    val previewTransition = rememberInfiniteTransition(label = "modePreview")
    val pulse by previewTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "modePreviewPulse",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = scheme.surfaceContainer,
        ) {
            AnimatedContent(
                targetState = primaryMode,
                transitionSpec = {
                    fadeIn(tween(220)).togetherWith(fadeOut(tween(160)))
                },
                label = "primaryModePreview",
            ) { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(scheme.surfaceContainerHighest)
                            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(6.dp),
                    ) {
                        if (mode == "Search") {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                listOf(0.85f, 0.65f, 0.75f).forEachIndexed { idx, fraction ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .height(5.dp)
                                            .graphicsLayer {
                                                translationX = (1f - pulse) * (idx * 1.5f)
                                            }
                                            .clip(CircleShape)
                                            .background(scheme.primary.copy(alpha = 0.40f + 0.25f * pulse)),
                                    )
                                }
                                Spacer(Modifier.height(1.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(17.dp)
                                        .graphicsLayer {
                                            val s = 0.96f + 0.04f * pulse
                                            scaleX = s
                                            scaleY = s
                                        },
                                    shape = CircleShape,
                                    color = scheme.primary,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = scheme.onPrimary,
                                            modifier = Modifier.size(10.dp),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(2.5.dp)
                                                .width((12 + 12 * pulse).dp)
                                                .clip(CircleShape)
                                                .background(scheme.onPrimary.copy(alpha = 0.8f)),
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        val s = 0.96f + 0.04f * pulse
                                        scaleX = s
                                        scaleY = s
                                    },
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                repeat(3) { idx ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(11.dp),
                                        shape = CircleShape,
                                        color = scheme.primary.copy(alpha = if (idx == 0) 0.95f else 0.72f),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(scheme.onPrimary),
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .width(20.dp)
                                                        .height(2.5.dp)
                                                        .clip(CircleShape)
                                                        .background(scheme.onPrimary.copy(alpha = 0.85f)),
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(9.dp)
                                                    .height(4.dp)
                                                    .clip(CircleShape)
                                                    .background(scheme.onPrimary.copy(alpha = 0.65f)),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (mode == "Search") "Quick Search Bar" else "Floating Pills",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = if (mode == "Search") {
                                "Opens a fast search bar over any app"
                            } else {
                                "Opens tool pills on top of any app"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            primaryOptions.forEachIndexed { index, (key, label, icon) ->
                val active = primaryMode == key
                val (getOrigin, trackOrigin) = rememberRippleOrigin()
                SegmentedButton(
                    modifier = trackOrigin,
                    selected = active,
                    onClick = {
                        if (!active) {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            AppRipple.fire(getOrigin())
                            onSelectMode(key)
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = primaryOptions.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = scheme.primary,
                        activeContentColor = scheme.onPrimary,
                        inactiveContainerColor = scheme.surfaceContainer,
                        inactiveContentColor = scheme.onSurface,
                    ),
                    icon = {
                        SegmentedButtonDefaults.Icon(active = active) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }
    }
}
