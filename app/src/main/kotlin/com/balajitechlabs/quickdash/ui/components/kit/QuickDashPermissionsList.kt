package com.balajitechlabs.quickdash.ui.components.kit

import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.platform.StoreServices
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.util.PermissionUtils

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
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }

    if (showAccessibilityDisclosure) {
        AccessibilityDisclosureDialog(
            onAccept = {
                showAccessibilityDisclosure = false
                PermissionUtils.openAccessibilitySettings(context)
            },
            onDismiss = { showAccessibilityDisclosure = false },
        )
    }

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
        if (!StoreServices.isPlayStoreBuild) {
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
        }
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
                if (hasAccessibility) {
                    PermissionUtils.openAccessibilitySettings(context)
                } else {
                    showAccessibilityDisclosure = true
                }
            },
        )
    }
}
