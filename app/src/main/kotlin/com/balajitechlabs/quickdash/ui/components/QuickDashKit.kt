package com.balajitechlabs.quickdash.ui.components

import android.Manifest
import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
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
 * Reusable "Open QuickDash By" trigger chip selector, shared between Onboarding and Settings.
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
    val triggerOptions: List<Triple<String, String, ImageVector>> = listOf(
        Triple("Search", stringResource(R.string.onboarding_trigger_search), Icons.Rounded.Search),
        Triple("Float", stringResource(R.string.onboarding_trigger_float), Icons.Rounded.Layers),
        Triple("Tile", stringResource(R.string.onboarding_trigger_tile), Icons.Rounded.GridView),
        Triple("Native", stringResource(R.string.onboarding_trigger_native), Icons.Rounded.TextFields),
    )

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        triggerOptions.forEach { (key, label, icon) ->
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
