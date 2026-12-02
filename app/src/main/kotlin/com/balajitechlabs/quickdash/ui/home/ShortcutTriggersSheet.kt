package com.balajitechlabs.quickdash.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.sheetLiquidRipple
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.ui.components.kit.AccessibilityDisclosureDialog
import com.balajitechlabs.quickdash.util.PermissionUtils
import dev.chrisbanes.haze.HazeState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShortcutTriggersSheet(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onDismiss: () -> Unit,
    onToggleVolumeUp: (Boolean) -> Unit,
    onToggleVolumeDown: (Boolean) -> Unit,
    onToggleKeepNativeUi: (Boolean) -> Unit,
    onSelectDoublePressWindow: (Int) -> Unit,
    onToggleShake: (Boolean) -> Unit,
    onChangeShakeIntensity: (Float) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accessibilityReady = PermissionUtils.isAccessibilityEnabled(context)

    val speedOptions = listOf(
        220 to stringResource(R.string.triggers_vol_speed_fast),
        320 to stringResource(R.string.triggers_vol_speed_normal),
        440 to stringResource(R.string.triggers_vol_speed_relaxed),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sheetLiquidRipple()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.triggers_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.triggers_sheet_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            if (!accessibilityReady) {
                var showDisclosure by remember { mutableStateOf(false) }
                if (showDisclosure) {
                    AccessibilityDisclosureDialog(
                        onAccept = {
                            showDisclosure = false
                            PermissionUtils.openAccessibilitySettings(context)
                        },
                        onDismiss = { showDisclosure = false },
                    )
                }
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = stringResource(R.string.triggers_accessibility_required),
                        subtitle = stringResource(R.string.triggers_accessibility_required_sub),
                        badgeLabel = "AC",
                        badgeIcon = Icons.Rounded.AccessibilityNew,
                        badgeColors = extras.badgeAmber,
                        trailingText = stringResource(R.string.triggers_accessibility_enable),
                        onClick = { showDisclosure = true },
                    )
                }
            } else {
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = stringResource(R.string.triggers_accessibility_active),
                        subtitle = stringResource(R.string.triggers_sheet_subtitle),
                        badgeLabel = "AC",
                        badgeIcon = Icons.Rounded.CheckCircle,
                        badgeColors = extras.badgeMint,
                        isGranted = true,
                        onClick = { PermissionUtils.openAccessibilitySettings(context) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.triggers_section_volume),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                val anyVolumeEnabled = prefs.volumeUpDoublePressEnabled || prefs.volumeDownDoublePressEnabled
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_vol_up_title),
                        subtitle = stringResource(R.string.triggers_vol_up_sub),
                        badgeIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                        badgeColors = extras.badgeSky,
                        checked = prefs.volumeUpDoublePressEnabled,
                        onCheckedChange = { enabled ->
                            onToggleVolumeUp(enabled)
                            edgeFeedback(
                                context.getString(R.string.triggers_vol_up_title),
                                context.getString(R.string.triggers_vol_up_sub),
                                "V+",
                                enabled,
                            )
                        },
                    )
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_vol_down_title),
                        subtitle = stringResource(R.string.triggers_vol_down_sub),
                        badgeIcon = Icons.AutoMirrored.Rounded.VolumeDown,
                        badgeColors = extras.badgeAmber,
                        checked = prefs.volumeDownDoublePressEnabled,
                        onCheckedChange = { enabled ->
                            onToggleVolumeDown(enabled)
                            edgeFeedback(
                                context.getString(R.string.triggers_vol_down_title),
                                context.getString(R.string.triggers_vol_down_sub),
                                "V-",
                                enabled,
                            )
                        },
                    )
                    if (anyVolumeEnabled) {
                        QuickDashSwitchItemCard(
                            title = stringResource(R.string.triggers_vol_native_ui_title),
                            subtitle = stringResource(R.string.triggers_vol_native_ui_sub),
                            badgeIcon = Icons.Rounded.GraphicEq,
                            badgeColors = extras.badgeMint,
                            checked = prefs.volumeKeepNativeUi,
                            onCheckedChange = { keep ->
                                onToggleKeepNativeUi(keep)
                                edgeFeedback(
                                    context.getString(R.string.triggers_vol_native_ui_title),
                                    context.getString(R.string.triggers_vol_native_ui_sub),
                                    "UI",
                                    keep,
                                )
                            },
                        )
                    }
                }

                AnimatedVisibility(visible = anyVolumeEnabled) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.triggers_vol_speed_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            speedOptions.forEachIndexed { index, (ms, label) ->
                                SegmentedButton(
                                    selected = prefs.volumeDoublePressWindowMs == ms,
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSelectDoublePressWindow(ms)
                                        edgeFeedback(
                                            context.getString(R.string.triggers_vol_speed_label),
                                            label,
                                            "MS",
                                            true,
                                        )
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = speedOptions.size,
                                    ),
                                ) {
                                    Text(label)
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.triggers_section_motion),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_shake_title),
                        subtitle = stringResource(R.string.triggers_shake_sub),
                        badgeIcon = Icons.Rounded.Vibration,
                        badgeColors = extras.badgeMint,
                        checked = prefs.shakeTriggerEnabled,
                        onCheckedChange = { enabled ->
                            onToggleShake(enabled)
                            edgeFeedback(
                                context.getString(R.string.triggers_shake_title),
                                context.getString(R.string.triggers_shake_sub),
                                "SH",
                                enabled,
                            )
                        },
                    )
                }
                AnimatedVisibility(visible = prefs.shakeTriggerEnabled) {
                    SegmentedCardGroup(hazeState = hazeState) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val intensityLabel = when {
                                prefs.shakeIntensity < 0.33f -> stringResource(R.string.triggers_shake_light)
                                prefs.shakeIntensity < 0.67f -> stringResource(R.string.triggers_shake_medium)
                                else -> stringResource(R.string.triggers_shake_firm)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stringResource(R.string.triggers_shake_intensity),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurface,
                                )
                                Text(
                                    text = intensityLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scheme.primary,
                                )
                            }
                            Slider(
                                value = prefs.shakeIntensity,
                                onValueChange = onChangeShakeIntensity,
                            )
                        }
                    }
                }
            }
        }
    }
}
