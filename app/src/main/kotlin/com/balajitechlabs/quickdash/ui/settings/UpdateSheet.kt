package com.balajitechlabs.quickdash.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.BuildConfig
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.AppUpdater
import com.balajitechlabs.quickdash.data.UpdateInfo
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.SheetRipple
import com.balajitechlabs.quickdash.ui.components.rememberRippleOrigin
import com.balajitechlabs.quickdash.ui.components.sheetLiquidRipple
import com.balajitechlabs.quickdash.util.PermissionUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateSheet(
    updateInfo: UpdateInfo?,
    isChecking: Boolean,
    preReleaseEnabled: Boolean,
    onTogglePreRelease: (Boolean) -> Unit,
    onCheckAgain: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val edgeFeedback = LocalEdgeFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sheetLiquidRipple()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = scheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.update_sheet_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.update_sheet_current, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.update_channel_label),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val (getStableOrigin, stableTracker) = rememberRippleOrigin()
                    val (getPreOrigin, preTracker) = rememberRippleOrigin()
                    SegmentedButton(
                        selected = !preReleaseEnabled,
                        onClick = {
                            if (preReleaseEnabled && !isDownloading) {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                SheetRipple.fire(getStableOrigin())
                                onTogglePreRelease(false)
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = stableTracker,
                    ) {
                        Text(stringResource(R.string.update_channel_stable))
                    }
                    SegmentedButton(
                        selected = preReleaseEnabled,
                        onClick = {
                            if (!preReleaseEnabled && !isDownloading) {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                SheetRipple.fire(getPreOrigin())
                                onTogglePreRelease(true)
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = preTracker,
                    ) {
                        Text(stringResource(R.string.update_channel_prerelease))
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (!isChecking && updateInfo?.isDevBuild == true) {
                    scheme.errorContainer
                } else {
                    scheme.surfaceContainerHigh
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when {
                        isChecking -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                )
                                Text(
                                    text = stringResource(R.string.update_checking),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }

                        updateInfo == null -> {
                            Text(
                                text = stringResource(R.string.update_check_failed),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }

                        updateInfo.isUpdateAvailable -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.update_available_title,
                                        updateInfo.versionName,
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary,
                                )
                            }
                            if (updateInfo.releaseNotes.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.update_release_notes),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurfaceVariant,
                                )
                                Text(
                                    text = updateInfo.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 180.dp)
                                        .verticalScroll(rememberScrollState()),
                                )
                            }
                        }

                        updateInfo.isDevBuild -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = scheme.onErrorContainer,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.update_dev_build_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onErrorContainer,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.update_dev_build_sub,
                                            BuildConfig.VERSION_NAME,
                                            updateInfo.versionName,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onErrorContainer.copy(alpha = 0.88f),
                                    )
                                }
                            }
                        }

                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = scheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.update_uptodate_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.update_uptodate_sub,
                                            updateInfo.versionName,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    if (isDownloading) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { downloadProgress / 100f },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = stringResource(R.string.update_downloading_pct, downloadProgress),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.primary,
                            )
                        }
                    }
                }
            }

            if (updateInfo?.isUpdateAvailable == true && updateInfo.downloadUrl.isNotBlank()) {
                Button(
                    onClick = {
                        if (isDownloading) return@Button
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        if (!PermissionUtils.canInstallUpdates(context)) {
                            edgeFeedback(
                                context.getString(R.string.update_sheet_title),
                                context.getString(R.string.update_install_perm_needed),
                                "UP",
                                false,
                            )
                            val permIntent = Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:${context.packageName}"),
                            ).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(permIntent)
                            return@Button
                        }
                        isDownloading = true
                        downloadProgress = 0
                        scope.launch {
                            val result = AppUpdater.downloadAndInstallApk(
                                context = context,
                                downloadUrl = updateInfo.downloadUrl,
                                versionName = updateInfo.versionName,
                                onProgress = { pct -> downloadProgress = pct },
                            )
                            isDownloading = false
                            if (result.isFailure) {
                                edgeFeedback(
                                    context.getString(R.string.update_download_failed),
                                    result.exceptionOrNull()?.localizedMessage.orEmpty(),
                                    "ER",
                                    false,
                                )
                            }
                        }
                    },
                    enabled = !isDownloading,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.update_download_install))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isChecking && !isDownloading) {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onCheckAgain()
                        }
                    },
                    enabled = !isChecking && !isDownloading,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.update_check_again))
                }
                if (updateInfo?.releaseUrl?.isNotBlank() == true) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(updateInfo.releaseUrl)),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.update_view_github))
                    }
                }
            }
        }
    }
}
