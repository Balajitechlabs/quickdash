package com.balajitechlabs.quickdash.ui.components

import android.Manifest
import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.util.PermissionUtils

/**
 * Reusable unified collapsible Material 3 card where the header and expanded rows
 * merge seamlessly inside a single rounded container.
 */
@Composable
fun QuickDashCollapsibleCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "collapsibleChevron",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .animateContentSize(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        expanded = !expanded
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronRotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = scheme.outlineVariant.copy(alpha = 0.45f),
                    )
                    content()
                }
            }
        }
    }
}

/**
 * Reusable list of QuickDash's 4 real Android permissions, shared between Onboarding and Settings.
 */
@Composable
fun QuickDashPermissionsList(
    context: Context,
    hasOverlay: Boolean,
    hasNotifications: Boolean,
    canInstallUpdates: Boolean,
    hasAccessibility: Boolean,
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val extras = QuickDashThemeExtras.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SegmentedItemCard(
            title = stringResource(R.string.onboarding_perm_overlay_title),
            subtitle = stringResource(R.string.onboarding_perm_overlay_sub),
            badgeLabel = stringResource(R.string.onboarding_perm_overlay_badge),
            badgeColors = extras.badgeMint,
            badgeIcon = Icons.Rounded.PictureInPictureAlt,
            trailingText = stringResource(if (hasOverlay) R.string.onboarding_perm_allowed else R.string.onboarding_perm_allow),
            isGranted = hasOverlay,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                PermissionUtils.openOverlaySettings(context)
            },
        )
        SegmentedItemCard(
            title = stringResource(R.string.onboarding_perm_notif_title),
            subtitle = stringResource(R.string.onboarding_perm_notif_sub),
            badgeLabel = stringResource(R.string.onboarding_perm_notif_badge),
            badgeColors = extras.badgeSky,
            badgeIcon = Icons.Rounded.NotificationsActive,
            trailingText = stringResource(if (hasNotifications) R.string.onboarding_perm_allowed else R.string.onboarding_perm_allow),
            isGranted = hasNotifications,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifications) {
                    onRequestNotificationPermission()
                } else {
                    PermissionUtils.openNotificationSettings(context)
                }
            },
        )
        SegmentedItemCard(
            title = stringResource(R.string.onboarding_perm_install_title),
            subtitle = stringResource(R.string.onboarding_perm_install_sub),
            badgeLabel = stringResource(R.string.onboarding_perm_install_badge),
            badgeColors = extras.badgeAmber,
            badgeIcon = Icons.Rounded.SystemUpdate,
            trailingText = stringResource(if (canInstallUpdates) R.string.onboarding_perm_allowed else R.string.onboarding_perm_allow),
            isGranted = canInstallUpdates,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                PermissionUtils.openInstallUpdatesSettings(context)
            },
        )
        SegmentedItemCard(
            title = stringResource(R.string.onboarding_perm_access_title),
            subtitle = stringResource(R.string.onboarding_perm_access_sub),
            badgeLabel = stringResource(R.string.onboarding_perm_access_badge),
            badgeColors = extras.badgeLavender,
            badgeIcon = Icons.Rounded.AccessibilityNew,
            trailingText = stringResource(if (hasAccessibility) R.string.onboarding_perm_enabled else R.string.onboarding_perm_enable),
            isGranted = hasAccessibility,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                PermissionUtils.openAccessibilitySettings(context)
            },
        )
    }
}

/**
 * Reusable single-choice primary launch selector (Quick Search OR Floating Bubble)
 * with a live animated mini-preview so new users immediately see how each mode looks.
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
        // Animated visual preview of the selected mode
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
                    // Mini phone frame preview
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(scheme.surfaceContainerHighest)
                            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(6.dp),
                    ) {
                        if (mode == "Search") {
                            // 3 suggestion pills above the Search bar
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
                            // Animated centered equal-size floating tool pills (like Home cards)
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
                SegmentedButton(
                    selected = active,
                    onClick = {
                        if (!active) {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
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

/**
 * Reusable "Open QuickDash By" selector for Onboarding:
 * - Single-choice primary mode: Quick Search OR Floating Bubble
 * - Separate independent shortcut pills: Quick Tile & Text Menu
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickDashTriggerChipGroup(
    selectedTriggers: Set<String>,
    onToggleTrigger: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extraOptions = listOf(
        Triple("Tile", stringResource(R.string.onboarding_trigger_tile), Icons.Rounded.GridView),
        Triple("Native", stringResource(R.string.onboarding_trigger_native), Icons.Rounded.TextFields),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickDashPrimaryModeSelector(
            selectedTriggers = selectedTriggers,
            onSelectMode = onToggleTrigger,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            extraOptions.forEach { (key, label, icon) ->
                val active = key in selectedTriggers
                FilterChip(
                    selected = active,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onToggleTrigger(key)
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = scheme.primary,
                        selectedLabelColor = scheme.onPrimary,
                        selectedLeadingIconColor = scheme.onPrimary,
                    ),
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (active) Icons.Rounded.Check else icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
        }
    }
}

/**
 * Unique QuickDash top-center trapezoid tab bar with two interactive circles (0 = Home, 1 = Settings).
 * Syncs with HorizontalPager swipe and supports direct tap on either circle.
 */
/**
 * Context-aware QuickDash top-center floating capsule dock:
 * - Top-level pages (Home / Settings): 2-tab dock with live swipe-synced sliding pill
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
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val clamped = pageOffset.coerceIn(0f, 1f)
    val dockWidth by animateDpAsState(
        targetValue = if (isDeepPage) 196.dp else 132.dp,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "dockWidth",
    )

    Surface(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 8.dp)
            .width(dockWidth)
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
        color = scheme.surfaceContainerHigh.copy(alpha = if (hazeState != null) 0.68f else 0.95f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        AnimatedContent(
            targetState = isDeepPage,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically { if (targetState) it / 3 else -it / 3 })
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
                val travelPx = with(androidx.compose.ui.platform.LocalDensity.current) { 54.dp.toPx() }
                val stretch = 1f + (0.25f * (1f - abs(clamped - 0.5f) * 2f))

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    // Sliding active capsule synced continuously with swipe progress
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Surface(
                            modifier = Modifier
                                .offset { IntOffset((clamped * travelPx).roundToInt(), 0) }
                                .size(width = 46.dp, height = 34.dp)
                                .graphicsLayer { scaleX = stretch },
                            shape = CircleShape,
                            color = scheme.primary,
                        ) {}
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 21.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(2) { page ->
                            val focus = (1f - abs(clamped - page)).coerceIn(0f, 1f)
                            val iconScale = 0.92f + 0.14f * focus
                            val tint = androidx.compose.ui.graphics.lerp(
                                scheme.onSurfaceVariant.copy(alpha = 0.68f),
                                scheme.onPrimary,
                                focus,
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Tab,
                                    ) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSelectPage(page)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (page == 0) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_launcher_monochrome),
                                        contentDescription = "Home",
                                        tint = tint,
                                        modifier = Modifier.size(22.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        tint = tint,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
