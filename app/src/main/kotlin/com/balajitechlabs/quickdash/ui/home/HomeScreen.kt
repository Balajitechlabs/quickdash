package com.balajitechlabs.quickdash.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
import com.balajitechlabs.quickdash.ui.components.AppRipple
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.rememberRippleOrigin
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.util.PermissionUtils
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onOpenQuickPay: () -> Unit,
    onToggleQuickPay: (Boolean) -> Unit,
    onOpenQuickChat: () -> Unit,
    onToggleQuickChat: (Boolean) -> Unit,
    onToggleVolumeUpDoublePress: (Boolean) -> Unit,
    onToggleVolumeDownDoublePress: (Boolean) -> Unit,
    onToggleVolumeKeepNativeUi: (Boolean) -> Unit,
    onSelectVolumeDoublePressWindow: (Int) -> Unit,
    onToggleShakeTrigger: (Boolean) -> Unit,
    onChangeShakeIntensity: (Float) -> Unit,
    hasUpdateAvailable: Boolean = false,
    isDevBuild: Boolean = false,
    onOpenUpdateSheet: () -> Unit = {},
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current
    val isFloatMode = "Float" in prefs.selectedTriggers && "Search" !in prefs.selectedTriggers
    var showOverlaySheet by remember { mutableStateOf(false) }
    var showTriggersSheet by remember { mutableStateOf(false) }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = statusTop + 68.dp,
            bottom = navBottom + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredRiseIn(index = 0)
                    .clip(RoundedCornerShape(28.dp))
                    .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.ultraThin()),
                shape = RoundedCornerShape(28.dp),
                color = scheme.surfaceContainerHigh.copy(alpha = 0.84f),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_background),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_foreground),
                                contentDescription = "QuickDash",
                                modifier = Modifier.size(62.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "QuickDash",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                            )
                            val modeLabel = stringResource(
                                if (isFloatMode) R.string.home_mode_float else R.string.home_mode_search,
                            )
                            Text(
                                text = stringResource(R.string.home_subtitle_format, modeLabel),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        val (getUpdateOrigin, updateOriginTracker) = rememberRippleOrigin()
                        val updateShape = if (hasUpdateAvailable) {
                            MaterialShapes.SoftBurst.toShape()
                        } else {
                            MaterialShapes.Cookie9Sided.toShape()
                        }
                        val updateBg = when {
                            hasUpdateAvailable -> scheme.primary
                            isDevBuild -> scheme.errorContainer
                            else -> scheme.surfaceContainerHighest
                        }
                        val updateFg = when {
                            hasUpdateAvailable -> scheme.onPrimary
                            isDevBuild -> scheme.onErrorContainer
                            else -> scheme.onSurfaceVariant
                        }
                        val updateTransition = rememberInfiniteTransition(label = "update_badge")
                        val badgeRotation by updateTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = if (hasUpdateAvailable) 360f else 0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart,
                            ),
                            label = "update_spin",
                        )
                        val badgePulse by updateTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = if (hasUpdateAvailable) 1.07f else 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 1100),
                                repeatMode = RepeatMode.Reverse,
                            ),
                            label = "update_pulse",
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .then(updateOriginTracker)
                                .graphicsLayer {
                                    scaleX = badgePulse
                                    scaleY = badgePulse
                                }
                                .clickable(
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        AppRipple.fire(getUpdateOrigin())
                                        onOpenUpdateSheet()
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer { rotationZ = badgeRotation }
                                    .clip(updateShape)
                                    .background(updateBg),
                            )
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = stringResource(R.string.update_button_cd),
                                tint = updateFg,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                if (!PermissionUtils.hasOverlayPermission(context)) {
                                    showOverlaySheet = true
                                } else {
                                    QuickDashOverlayController.showFloatingPills(context)
                                }
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (isFloatMode) Icons.Rounded.Layers else Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text(
                                stringResource(
                                    if (isFloatMode) R.string.home_open_float else R.string.home_open_search_soon,
                                ),
                            )
                        }

                        val hasActiveTrigger = prefs.volumeUpDoublePressEnabled ||
                            prefs.volumeDownDoublePressEnabled ||
                            prefs.shakeTriggerEnabled
                        FilledTonalIconButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                showTriggersSheet = true
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (hasActiveTrigger) scheme.primary else scheme.surfaceContainerHighest,
                                contentColor = if (hasActiveTrigger) scheme.onPrimary else scheme.onSurface,
                            ),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = stringResource(R.string.home_triggers_cd),
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 1)) {
                Text(
                    text = stringResource(R.string.home_tools_header),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                HomeToolCard(
                    title = stringResource(R.string.home_quick_pay_title),
                    subtitle = stringResource(R.string.home_quick_pay_sub),
                    footerText = if (prefs.quickPayProfiles.isNotEmpty()) {
                        stringResource(R.string.home_quick_pay_manage, prefs.quickPayProfiles.size)
                    } else {
                        stringResource(R.string.home_quick_pay_configure)
                    },
                    icon = Icons.Rounded.QrCode2,
                    badgeContainer = extras.badgeMint.container,
                    badgeContent = extras.badgeMint.content,
                    enabled = prefs.quickPayEnabled,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onOpenQuickPay()
                    },
                    onToggle = { enabled ->
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        AppRipple.fire()
                        onToggleQuickPay(enabled)
                        edgeFeedback(
                            context.getString(R.string.home_quick_pay_title),
                            context.getString(R.string.home_quick_pay_sub),
                            "QP",
                            enabled,
                        )
                    },
                )
                Spacer(Modifier.height(12.dp))
                HomeToolCard(
                    title = stringResource(R.string.home_quick_chat_title),
                    subtitle = stringResource(R.string.home_quick_chat_sub),
                    footerText = if (prefs.quickChatContacts.isNotEmpty()) {
                        stringResource(R.string.home_quick_chat_manage, prefs.quickChatContacts.size)
                    } else {
                        stringResource(R.string.home_quick_chat_configure)
                    },
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    badgeContainer = extras.badgeSky.container,
                    badgeContent = extras.badgeSky.content,
                    enabled = prefs.quickChatEnabled,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onOpenQuickChat()
                    },
                    onToggle = { enabled ->
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        AppRipple.fire()
                        onToggleQuickChat(enabled)
                        edgeFeedback(
                            context.getString(R.string.home_quick_chat_title),
                            context.getString(R.string.home_quick_chat_sub),
                            "QC",
                            enabled,
                        )
                    },
                )
            }
        }

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 2)) {
                Text(
                    text = stringResource(R.string.home_coming_soon_header),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                val soonBadge = stringResource(R.string.home_soon_badge)
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_wifi_title),
                        subtitle = stringResource(R.string.soon_wifi_sub),
                        badgeLabel = "WF",
                        badgeIcon = Icons.Rounded.Wifi,
                        badgeColors = extras.badgeSky,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_wifi_title),
                                context.getString(R.string.soon_wifi_sub),
                                "WF",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_hotspot_title),
                        subtitle = stringResource(R.string.soon_hotspot_sub),
                        badgeLabel = "HS",
                        badgeIcon = Icons.Rounded.WifiTethering,
                        badgeColors = extras.badgeMint,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_hotspot_title),
                                context.getString(R.string.soon_hotspot_sub),
                                "HS",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_shizuku_title),
                        subtitle = stringResource(R.string.soon_shizuku_sub),
                        badgeLabel = "SZ",
                        badgeIcon = Icons.Rounded.Bolt,
                        badgeColors = extras.badgeAmber,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_shizuku_title),
                                context.getString(R.string.soon_shizuku_sub),
                                "SZ",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_raycast_title),
                        subtitle = stringResource(R.string.soon_raycast_sub),
                        badgeLabel = "RC",
                        badgeIcon = Icons.Rounded.Terminal,
                        badgeColors = extras.badgeLavender,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_raycast_title),
                                context.getString(R.string.soon_raycast_sub),
                                "RC",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_url_shortener_title),
                        subtitle = stringResource(R.string.soon_url_shortener_sub),
                        badgeLabel = "US",
                        badgeIcon = Icons.Rounded.Link,
                        badgeColors = extras.badgeSky,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_url_shortener_title),
                                context.getString(R.string.soon_url_shortener_sub),
                                "US",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_downloader_title),
                        subtitle = stringResource(R.string.soon_downloader_sub),
                        badgeLabel = "DL",
                        badgeIcon = Icons.Rounded.Download,
                        badgeColors = extras.badgeMint,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_downloader_title),
                                context.getString(R.string.soon_downloader_sub),
                                "DL",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_clipboard_title),
                        subtitle = stringResource(R.string.soon_clipboard_sub),
                        badgeLabel = "CB",
                        badgeIcon = Icons.Rounded.ContentPaste,
                        badgeColors = extras.badgeAmber,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_clipboard_title),
                                context.getString(R.string.soon_clipboard_sub),
                                "CB",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_applock_title),
                        subtitle = stringResource(R.string.soon_applock_sub),
                        badgeLabel = "AL",
                        badgeIcon = Icons.Rounded.Lock,
                        badgeColors = extras.badgeLavender,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_applock_title),
                                context.getString(R.string.soon_applock_sub),
                                "AL",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_localdrop_title),
                        subtitle = stringResource(R.string.soon_localdrop_sub),
                        badgeLabel = "SD",
                        badgeIcon = Icons.Rounded.Share,
                        badgeColors = extras.badgeSky,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_localdrop_title),
                                context.getString(R.string.soon_localdrop_sub),
                                "SD",
                                true,
                            )
                        },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.soon_macros_title),
                        subtitle = stringResource(R.string.soon_macros_sub),
                        badgeLabel = "AM",
                        badgeIcon = Icons.Rounded.AutoAwesome,
                        badgeColors = extras.badgeMint,
                        trailingText = soonBadge,
                        onClick = {
                            edgeFeedback(
                                context.getString(R.string.soon_macros_title),
                                context.getString(R.string.soon_macros_sub),
                                "AM",
                                true,
                            )
                        },
                    )
                }
            }
        }
    }

    if (showOverlaySheet) {
        ModalBottomSheet(
            onDismissRequest = { showOverlaySheet = false },
            containerColor = scheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_overlay_sheet_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.home_overlay_sheet_msg),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Button(
                    onClick = {
                        showOverlaySheet = false
                        PermissionUtils.openOverlaySettings(context)
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.home_overlay_grant))
                }
            }
        }
    }

    if (showTriggersSheet) {
        ShortcutTriggersSheet(
            prefs = prefs,
            hazeState = hazeState,
            onDismiss = { showTriggersSheet = false },
            onToggleVolumeUp = onToggleVolumeUpDoublePress,
            onToggleVolumeDown = onToggleVolumeDownDoublePress,
            onToggleKeepNativeUi = onToggleVolumeKeepNativeUi,
            onSelectDoublePressWindow = onSelectVolumeDoublePressWindow,
            onToggleShake = onToggleShakeTrigger,
            onChangeShakeIntensity = onChangeShakeIntensity,
        )
    }
}

@Composable
private fun HomeToolCard(
    title: String,
    subtitle: String,
    footerText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeContainer: androidx.compose.ui.graphics.Color,
    badgeContent: androidx.compose.ui.graphics.Color,
    enabled: Boolean,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeContent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                )
            }
            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = footerText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = scheme.primary,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}
