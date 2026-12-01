package com.balajitechlabs.quickdash.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.balajitechlabs.quickdash.BuildConfig
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.SheetRipple
import com.balajitechlabs.quickdash.ui.components.rememberRippleOrigin
import com.balajitechlabs.quickdash.ui.components.sheetLiquidRipple

private const val GITHUB_NEW_ISSUE_URL = "https://github.com/Balajitechlabs/quickdash/issues/new"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedbackSheet(
    initialIsBug: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val edgeFeedback = LocalEdgeFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isBug by remember(initialIsBug) { mutableStateOf(initialIsBug) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val deviceSummary = remember {
        "QuickDash v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · " +
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · " +
            "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sheetLiquidRipple()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(if (isBug) R.string.feedback_sheet_bug else R.string.feedback_sheet_feature),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(
                    true to stringResource(R.string.feedback_type_bug),
                    false to stringResource(R.string.feedback_type_feature),
                )
                options.forEachIndexed { index, (bugFlag, label) ->
                    val (getOrigin, originTracker) = rememberRippleOrigin()
                    SegmentedButton(
                        selected = isBug == bugFlag,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            SheetRipple.fire(getOrigin())
                            isBug = bugFlag
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        modifier = originTracker,
                    ) {
                        Text(label)
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.feedback_title_label)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.feedback_desc_label)) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = deviceSummary,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isEmpty()) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.feedback_enter_title),
                            Toast.LENGTH_SHORT,
                        ).show()
                        return@Button
                    }
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    val label = if (isBug) "bug" else "enhancement"
                    val prefix = if (isBug) "[Bug] " else "[Feature] "
                    val body = buildString {
                        if (description.isNotBlank()) {
                            appendLine(description.trim())
                            appendLine()
                        }
                        appendLine("---")
                        appendLine("**Environment:** $deviceSummary")
                    }
                    val issueUri = Uri.parse(GITHUB_NEW_ISSUE_URL).buildUpon()
                        .appendQueryParameter("title", "$prefix$cleanTitle")
                        .appendQueryParameter("body", body)
                        .appendQueryParameter("labels", label)
                        .build()
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, issueUri))
                    }
                    edgeFeedback(
                        context.getString(if (isBug) R.string.feedback_bug_title else R.string.feedback_feature_title),
                        context.getString(R.string.feedback_opening),
                        if (isBug) "BG" else "FR",
                        true,
                    )
                    onDismiss()
                },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.feedback_submit))
            }
        }
    }
}
