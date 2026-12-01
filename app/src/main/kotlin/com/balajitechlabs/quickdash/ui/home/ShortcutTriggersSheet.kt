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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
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
        containerColor = scheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (accessibilityReady) scheme.primaryContainer.copy(alpha = 0.65f) else scheme.errorContainer.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (accessibilityReady) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (accessibilityReady) scheme.onPrimaryContainer else scheme.onErrorContainer,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                if (accessibilityReady) R.string.triggers_accessibility_active else R.string.triggers_accessibility_required,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (accessibilityReady) scheme.onPrimaryContainer else scheme.onErrorContainer,
                        )
                        if (!accessibilityReady) {
                            Text(
                                text = stringResource(R.string.triggers_accessibility_required_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onErrorContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                    if (!accessibilityReady) {
                        TextButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                PermissionUtils.openAccessibilitySettings(context)
                            },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(stringResource(R.string.triggers_accessibility_enable))
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.triggers_section_volume),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_vol_up_title),
                        subtitle = stringResource(R.string.triggers_vol_up_sub),
                        badgeIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                        badgeColors = extras.badgeSky,
                        checked = prefs.volumeUpDoublePressEnabled,
                        onCheckedChange = onToggleVolumeUp,
                    )
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_vol_down_title),
                        subtitle = stringResource(R.string.triggers_vol_down_sub),
                        badgeIcon = Icons.AutoMirrored.Rounded.VolumeDown,
                        badgeColors = extras.badgeAmber,
                        checked = prefs.volumeDownDoublePressEnabled,
                        onCheckedChange = onToggleVolumeDown,
                    )
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_vol_native_ui_title),
                        subtitle = stringResource(R.string.triggers_vol_native_ui_sub),
                        badgeIcon = Icons.Rounded.GraphicEq,
                        badgeColors = extras.badgeMint,
                        checked = prefs.volumeKeepNativeUi,
                        onCheckedChange = onToggleKeepNativeUi,
                    )
                }
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.triggers_vol_speed_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        speedOptions.forEach { (ms, label) ->
                            val selected = prefs.volumeDoublePressWindowMs == ms
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    onSelectDoublePressWindow(ms)
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = scheme.primary,
                                    selectedLabelColor = scheme.onPrimary,
                                ),
                                label = { Text(label) },
                            )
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
                )
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.triggers_shake_title),
                        subtitle = stringResource(R.string.triggers_shake_sub),
                        badgeIcon = Icons.Rounded.Vibration,
                        badgeColors = extras.badgeMint,
                        checked = prefs.shakeTriggerEnabled,
                        onCheckedChange = onToggleShake,
                    )
                }
                AnimatedVisibility(visible = prefs.shakeTriggerEnabled) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = scheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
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
