package com.balajitechlabs.quickdash.ui.tools

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickChatApp
import com.balajitechlabs.quickdash.data.QuickChatContact
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState
import java.util.UUID

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QuickChatScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectDefaultApp: (QuickChatApp) -> Unit,
    onSaveCountryCode: (String) -> Unit,
    onSaveContact: (QuickChatContact) -> Unit,
    onDeleteContact: (String) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current

    var selectedFilterApp by remember(prefs.quickChatDefaultApp) { mutableStateOf(prefs.quickChatDefaultApp) }
    var showContactSheet by remember { mutableStateOf(false) }
    var isNewContact by remember { mutableStateOf(true) }
    var editingId by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var contactName by remember { mutableStateOf("") }
    var contactHandle by remember { mutableStateOf("") }
    var contactApp by remember { mutableStateOf(prefs.quickChatDefaultApp) }

    var showCountrySheet by remember { mutableStateOf(false) }
    var countryInput by remember(prefs.quickChatCountryCode) { mutableStateOf(prefs.quickChatCountryCode) }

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
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 0)) {
                Text(
                    text = stringResource(R.string.quick_chat_control_header),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = stringResource(R.string.quick_chat_enable_title),
                        subtitle = stringResource(R.string.quick_chat_enable_sub),
                        badgeIcon = Icons.AutoMirrored.Rounded.Chat,
                        badgeColors = extras.badgeSky,
                        checked = prefs.quickChatEnabled,
                        onCheckedChange = { enabled ->
                            onToggleEnabled(enabled)
                            edgeFeedback(
                                context.getString(R.string.quick_chat_enable_title),
                                context.getString(R.string.quick_chat_enable_sub),
                                "QC",
                                enabled,
                            )
                        },
                    )
                }
            }
        }

        if (prefs.quickChatEnabled) {
            item {
                val filteredContacts = prefs.quickChatContacts.filter { it.app == selectedFilterApp }
                Column(modifier = Modifier.staggeredRiseIn(index = 1)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.quick_chat_contacts_header, filteredContacts.size),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = scheme.primary,
                        )
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    isNewContact = true
                                    editingId = UUID.randomUUID().toString()
                                    contactName = ""
                                    contactHandle = ""
                                    contactApp = selectedFilterApp
                                    showContactSheet = true
                                },
                            shape = CircleShape,
                            color = scheme.primaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = scheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(R.string.quick_chat_add_new),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        QuickChatApp.entries.forEachIndexed { index, app ->
                            SegmentedButton(
                                selected = selectedFilterApp == app,
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    selectedFilterApp = app
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = QuickChatApp.entries.size,
                                ),
                            ) {
                                Text(
                                    text = app.label,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (filteredContacts.isEmpty()) {
                        SegmentedCardGroup(hazeState = hazeState) {
                            SegmentedItemCard(
                                title = stringResource(R.string.quick_chat_empty_title),
                                subtitle = stringResource(R.string.quick_chat_empty_sub),
                                badgeLabel = "+",
                                badgeIcon = Icons.Rounded.Add,
                                badgeColors = extras.badgeSky,
                                onClick = {
                                    isNewContact = true
                                    editingId = UUID.randomUUID().toString()
                                    contactName = ""
                                    contactHandle = ""
                                    contactApp = selectedFilterApp
                                    showContactSheet = true
                                },
                            )
                        }
                    } else {
                        SegmentedCardGroup(hazeState = hazeState) {
                            filteredContacts.forEach { contact ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                            openQuickChat(
                                                context = context,
                                                app = contact.app,
                                                handle = contact.handle,
                                                defaultCountryCode = prefs.quickChatCountryCode,
                                            )
                                        },
                                    color = scheme.surfaceContainerHigh,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = contact.name.ifBlank { contact.handle },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = scheme.onSurface,
                                            )
                                            Text(
                                                text = "${contact.app.label} · ${contact.handle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = scheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                isNewContact = false
                                                editingId = contact.id
                                                contactName = contact.name
                                                contactHandle = contact.handle
                                                contactApp = contact.app
                                                showContactSheet = true
                                            },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = scheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                onDeleteContact(contact.id)
                                            },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = scheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.staggeredRiseIn(index = 2)) {
                    Text(
                        text = stringResource(R.string.quick_chat_defaults_header),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = scheme.primary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.quick_chat_default_app),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        QuickChatApp.entries.forEachIndexed { index, app ->
                            SegmentedButton(
                                selected = prefs.quickChatDefaultApp == app,
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    onSelectDefaultApp(app)
                                    edgeFeedback(
                                        context.getString(R.string.quick_chat_default_app),
                                        app.label,
                                        "QC",
                                        true,
                                    )
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = QuickChatApp.entries.size,
                                ),
                            ) {
                                Text(
                                    text = app.label,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                    if (!isQuickChatAppInstalled(context, prefs.quickChatDefaultApp)) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.quick_chat_not_installed, prefs.quickChatDefaultApp.label),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.error,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SegmentedCardGroup(hazeState = hazeState) {
                        SegmentedItemCard(
                            title = stringResource(R.string.quick_chat_country_code),
                            subtitle = prefs.quickChatCountryCode,
                            badgeLabel = prefs.quickChatCountryCode,
                            badgeIcon = Icons.Rounded.Public,
                            badgeColors = extras.badgeAmber,
                            onClick = {
                                countryInput = prefs.quickChatCountryCode
                                showCountrySheet = true
                            },
                        )
                    }
                }
            }
        }
    }

    if (showContactSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showContactSheet = false },
            sheetState = sheetState,
            containerColor = scheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isNewContact) R.string.quick_chat_sheet_add else R.string.quick_chat_sheet_edit,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    QuickChatApp.entries.forEach { app ->
                        FilterChip(
                            selected = contactApp == app,
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                contactApp = app
                                contactHandle = filterQuickChatHandleInput(app, contactHandle)
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = scheme.primary,
                                selectedLabelColor = scheme.onPrimary,
                            ),
                            label = { Text(app.label, fontSize = 11.sp) },
                        )
                    }
                }
                OutlinedTextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    label = { Text(stringResource(R.string.quick_chat_name_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                val isPhoneContact = contactApp != QuickChatApp.TELEGRAM
                OutlinedTextField(
                    value = contactHandle,
                    onValueChange = { contactHandle = filterQuickChatHandleInput(contactApp, it) },
                    label = {
                        Text(
                            stringResource(
                                if (isPhoneContact) R.string.quick_chat_float_hint_phone else R.string.quick_chat_float_hint_telegram,
                            ),
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isPhoneContact) KeyboardType.Phone else KeyboardType.Ascii,
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        if (contactHandle.isBlank()) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.quick_chat_enter_handle),
                                Toast.LENGTH_SHORT,
                            ).show()
                            return@Button
                        }
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onSaveContact(
                            QuickChatContact(
                                id = editingId,
                                name = contactName,
                                handle = contactHandle,
                                app = contactApp,
                            ),
                        )
                        showContactSheet = false
                        edgeFeedback(
                            contactName.ifBlank { contactHandle.trim() },
                            contactApp.label,
                            "QC",
                            true,
                        )
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (isNewContact) R.string.quick_chat_save_contact else R.string.quick_chat_update_contact,
                        ),
                    )
                }
            }
        }
    }

    if (showCountrySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCountrySheet = false },
            sheetState = sheetState,
            containerColor = scheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.quick_chat_country_code),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("+91", "+1", "+44", "+61", "+971").forEach { preset ->
                        FilterChip(
                            selected = countryInput.trim() == preset,
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                countryInput = preset
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = scheme.primary,
                                selectedLabelColor = scheme.onPrimary,
                            ),
                            label = { Text(preset) },
                        )
                    }
                }
                OutlinedTextField(
                    value = countryInput,
                    onValueChange = { countryInput = it },
                    label = { Text(stringResource(R.string.quick_chat_country_code)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSaveCountryCode(countryInput)
                        showCountrySheet = false
                        edgeFeedback(
                            context.getString(R.string.quick_chat_country_code),
                            countryInput.trim(),
                            "CC",
                            true,
                        )
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.quick_chat_save_country_code))
                }
            }
        }
    }
}
