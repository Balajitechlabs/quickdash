package com.balajitechlabs.quickdash.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.sheetLiquidRipple
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextMenuSettingsSheet(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onDismiss: () -> Unit,
    onToggleQuickChat: (Boolean) -> Unit,
    onToggleQuickPay: (Boolean) -> Unit,
    onToggleWebSearch: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.text_menu_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.text_menu_sheet_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            SegmentedCardGroup(hazeState = hazeState) {
                QuickDashSwitchItemCard(
                    title = stringResource(R.string.text_menu_quick_chat_title),
                    subtitle = stringResource(R.string.text_menu_quick_chat_sub),
                    badgeIcon = Icons.AutoMirrored.Rounded.Chat,
                    badgeColors = extras.badgeSky,
                    checked = prefs.textMenuShowQuickChat,
                    onCheckedChange = { enabled ->
                        onToggleQuickChat(enabled)
                        edgeFeedback(
                            context.getString(R.string.text_menu_quick_chat_title),
                            context.getString(R.string.text_menu_quick_chat_sub),
                            "QC",
                            enabled,
                        )
                    },
                )
                QuickDashSwitchItemCard(
                    title = stringResource(R.string.text_menu_quick_pay_title),
                    subtitle = stringResource(R.string.text_menu_quick_pay_sub),
                    badgeIcon = Icons.Rounded.QrCode2,
                    badgeColors = extras.badgeMint,
                    checked = prefs.textMenuShowQuickPay,
                    onCheckedChange = { enabled ->
                        onToggleQuickPay(enabled)
                        edgeFeedback(
                            context.getString(R.string.text_menu_quick_pay_title),
                            context.getString(R.string.text_menu_quick_pay_sub),
                            "QP",
                            enabled,
                        )
                    },
                )
                QuickDashSwitchItemCard(
                    title = stringResource(R.string.text_menu_web_search_title),
                    subtitle = stringResource(R.string.text_menu_web_search_sub),
                    badgeIcon = Icons.Rounded.Search,
                    badgeColors = extras.badgeAmber,
                    checked = prefs.textMenuShowWebSearch,
                    onCheckedChange = { enabled ->
                        onToggleWebSearch(enabled)
                        edgeFeedback(
                            context.getString(R.string.text_menu_web_search_title),
                            context.getString(R.string.text_menu_web_search_sub),
                            "WS",
                            enabled,
                        )
                    },
                )
            }
        }
    }
}
