package com.balajitechlabs.quickdash.ui.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState

class ProcessTextActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val selectedText = intent
            ?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
            ?.toString()
            ?.trim()
            .orEmpty()
        if (selectedText.isBlank()) {
            finish()
            return
        }

        val store = ThemeSettingsStore(applicationContext)
        setContent {
            val prefs by store.prefsFlow.collectAsStateWithLifecycle(initialValue = QuickDashPrefs())
            QuickDashTheme(prefs = prefs) {
                ProcessTextChooserSheet(
                    selectedText = selectedText,
                    prefs = prefs,
                    onDismiss = { finish() },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProcessTextChooserSheet(
    selectedText: String,
    prefs: QuickDashPrefs,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val hazeState = remember { HazeState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isUpiCandidate = remember(selectedText) {
        selectedText.startsWith("upi://", ignoreCase = true) ||
            Regex("^[a-zA-Z0-9.\\-_]+@[a-zA-Z0-9]+$").matches(selectedText)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.process_text_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = selectedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            SegmentedCardGroup(hazeState = hazeState) {
                if (prefs.textMenuShowQuickChat) {
                    SegmentedItemCard(
                        title = stringResource(R.string.text_menu_quick_chat_title),
                        subtitle = stringResource(R.string.process_text_quick_chat_sub),
                        badgeLabel = "QC",
                        badgeIcon = Icons.AutoMirrored.Rounded.Chat,
                        badgeColors = extras.badgeSky,
                        onClick = {
                            QuickDashOverlayController.showQuickChat(context, selectedText)
                            onDismiss()
                        },
                    )
                }
                if (prefs.textMenuShowQuickPay) {
                    SegmentedItemCard(
                        title = stringResource(R.string.text_menu_quick_pay_title),
                        subtitle = stringResource(R.string.process_text_quick_pay_sub),
                        badgeLabel = "QP",
                        badgeIcon = Icons.Rounded.QrCode2,
                        badgeColors = extras.badgeMint,
                        onClick = {
                            if (isUpiCandidate) {
                                val uri = if (selectedText.startsWith("upi://", ignoreCase = true)) {
                                    Uri.parse(selectedText)
                                } else {
                                    Uri.parse("upi://pay?pa=${Uri.encode(selectedText)}")
                                }
                                val chooser = Intent.createChooser(
                                    Intent(Intent.ACTION_VIEW, uri),
                                    context.getString(R.string.scan_qr_pay_upi),
                                )
                                runCatching { context.startActivity(chooser) }
                            } else {
                                QuickDashOverlayController.showFloatingPills(context)
                            }
                            onDismiss()
                        },
                    )
                }
                if (prefs.textMenuShowWebSearch) {
                    SegmentedItemCard(
                        title = stringResource(R.string.text_menu_web_search_title),
                        subtitle = stringResource(R.string.process_text_web_search_sub),
                        badgeLabel = "WS",
                        badgeIcon = Icons.Rounded.Search,
                        badgeColors = extras.badgeAmber,
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://duckduckgo.com/?q=${Uri.encode(selectedText)}"),
                                    ),
                                )
                            }
                            onDismiss()
                        },
                    )
                }
                SegmentedItemCard(
                    title = stringResource(R.string.process_text_copy_title),
                    subtitle = stringResource(R.string.process_text_copy_sub),
                    badgeLabel = "CP",
                    badgeIcon = Icons.Rounded.ContentCopy,
                    badgeColors = extras.badgeLavender,
                    onClick = {
                        val cm = context.getSystemService(ClipboardManager::class.java)
                        cm?.setPrimaryClip(ClipData.newPlainText("QuickDash", selectedText))
                        Toast.makeText(
                            context,
                            context.getString(R.string.scan_qr_copied),
                            Toast.LENGTH_SHORT,
                        ).show()
                        onDismiss()
                    },
                )
            }
        }
    }
}
