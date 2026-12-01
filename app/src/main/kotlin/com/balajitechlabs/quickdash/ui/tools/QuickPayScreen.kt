package com.balajitechlabs.quickdash.ui.tools

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.QrCode2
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.QuickPayProfile
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.util.UUID

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun QuickPayScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleRequireAmount: (Boolean) -> Unit,
    onToggleAutoBrightness: (Boolean) -> Unit,
    onSavePresets: (String) -> Unit,
    onSaveProfile: (QuickPayProfile) -> Unit,
    onSelectProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current

    var editingId by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var isNewProfile by remember { mutableStateOf(true) }
    var upiId by remember { mutableStateOf("") }
    var payeeName by remember { mutableStateOf("") }
    var defaultNote by remember { mutableStateOf("") }
    var defaultAmount by remember { mutableStateOf("") }
    var showProfileSheet by remember { mutableStateOf(false) }
    var presetsInput by remember(prefs.quickPayPresetAmounts) { mutableStateOf(prefs.quickPayPresetAmounts) }
    var showPresetsSheet by remember { mutableStateOf(false) }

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
                    text = "FLOAT & SEARCH CONTROL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = "Enable Quick Pay",
                        subtitle = "Show Quick Pay in Floating Pills & Quick Search",
                        badgeIcon = Icons.Rounded.QrCode2,
                        badgeColors = extras.badgeMint,
                        checked = prefs.quickPayEnabled,
                        onCheckedChange = { enabled ->
                            onToggleEnabled(enabled)
                            edgeFeedback(
                                if (enabled) "Quick Pay On" else "Quick Pay Off",
                                if (enabled) "Available in Float & Search" else "Hidden from Float & Search",
                                "QP",
                                enabled,
                            )
                        },
                    )
                }
            }
        }

        if (prefs.quickPayEnabled) {
            item {
                Column(modifier = Modifier.staggeredRiseIn(index = 1)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SAVED UPI PROFILES (${prefs.quickPayProfiles.size})",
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
                                isNewProfile = true
                                editingId = UUID.randomUUID().toString()
                                upiId = ""
                                payeeName = ""
                                defaultNote = ""
                                defaultAmount = ""
                                showProfileSheet = true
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
                                text = "Add New",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (prefs.quickPayProfiles.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                isNewProfile = true
                                editingId = UUID.randomUUID().toString()
                                upiId = ""
                                payeeName = ""
                                defaultNote = ""
                                defaultAmount = ""
                                showProfileSheet = true
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = scheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "No UPI profiles yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scheme.onSurface,
                                )
                                Text(
                                    text = "Tap to add your first UPI ID",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add UPI",
                                tint = scheme.primary,
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        prefs.quickPayProfiles.forEach { profile ->
                            val isSelected = profile.id == prefs.activeQuickPayId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSelectProfile(profile.id)
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Active",
                                            tint = scheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = profile.name.ifBlank { profile.upiId },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface,
                                            )
                                            if (isSelected) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = scheme.primary,
                                                ) {
                                                    Text(
                                                        text = "Default",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = scheme.onPrimary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                        }
                                        val amtPart = profile.defaultAmount.takeIf { it.isNotBlank() }?.let { " · ₹$it" } ?: ""
                                        Text(
                                            text = "${profile.upiId}$amtPart",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isSelected) scheme.onPrimaryContainer.copy(alpha = 0.8f) else scheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            isNewProfile = false
                                            editingId = profile.id
                                            upiId = profile.upiId
                                            payeeName = profile.name
                                            defaultNote = profile.note
                                            defaultAmount = profile.defaultAmount
                                            showProfileSheet = true
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit",
                                            tint = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            onDeleteProfile(profile.id)
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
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
                    text = "CUSTOMIZATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    QuickDashSwitchItemCard(
                        title = "Require Amount First",
                        subtitle = "Keep QR hidden behind aurora until an amount is entered",
                        badgeIcon = Icons.Rounded.CurrencyRupee,
                        badgeColors = extras.badgeAmber,
                        checked = prefs.quickPayRequireAmount,
                        onCheckedChange = onToggleRequireAmount,
                    )
                    QuickDashSwitchItemCard(
                        title = "Auto 100% Brightness",
                        subtitle = "Boost screen brightness when QR is revealed",
                        badgeIcon = Icons.Rounded.BrightnessHigh,
                        badgeColors = extras.badgeSky,
                        checked = prefs.quickPayAutoBrightness,
                        onCheckedChange = onToggleAutoBrightness,
                    )
                }
                Spacer(Modifier.height(10.dp))
                val chipSummary = prefs.quickPayPresetAmounts
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .joinToString(" · ") { "₹$it" }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            presetsInput = prefs.quickPayPresetAmounts
                            showPresetsSheet = true
                        },
                    shape = RoundedCornerShape(24.dp),
                    color = scheme.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Quick Amount Chips",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = chipSummary.ifBlank { "Tap to set preset amounts" },
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = "Edit Quick Amount Chips",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
        }
    }

    if (showProfileSheet) {
        val profileSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            sheetState = profileSheetState,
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
                    text = if (isNewProfile) "Add UPI Profile" else "Edit UPI Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID (e.g. name@bank)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = payeeName,
                    onValueChange = { payeeName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = defaultAmount,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' }
                        if (filtered.count { it == '.' } <= 1) {
                            defaultAmount = filtered
                        }
                    },
                    label = { Text("Custom Default Amount (optional)") },
                    prefix = { Text("₹ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = defaultNote,
                    onValueChange = { defaultNote = it },
                    label = { Text("Default Note (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        if (upiId.isBlank()) {
                            Toast.makeText(context, "Enter a UPI ID first", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onSaveProfile(
                            QuickPayProfile(
                                id = editingId,
                                upiId = upiId,
                                name = payeeName,
                                note = defaultNote,
                                defaultAmount = defaultAmount,
                            ),
                        )
                        showProfileSheet = false
                        Toast.makeText(context, "Saved ${upiId.trim()}", Toast.LENGTH_SHORT).show()
                        edgeFeedback("Quick Pay Saved", upiId.trim(), "QP", true)
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isNewProfile) "Save UPI Profile" else "Update UPI Profile")
                }
            }
        }
    }

    if (showPresetsSheet) {
        val presetsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPresetsSheet = false },
            sheetState = presetsSheetState,
            containerColor = scheme.surfaceContainerHigh,
        ) {
            val previewChips = presetsInput
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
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
                    text = "Quick Amount Chips",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                if (previewChips.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        previewChips.forEach { amt ->
                            FilterChip(
                                selected = true,
                                onClick = {},
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = scheme.primaryContainer,
                                    selectedLabelColor = scheme.onPrimaryContainer,
                                ),
                                label = { Text("₹$amt") },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = presetsInput,
                    onValueChange = { presetsInput = it },
                    label = { Text("Amounts (comma separated, e.g. 10, 20, 50, 100)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSavePresets(presetsInput)
                        showPresetsSheet = false
                        edgeFeedback("Presets Saved", presetsInput.trim(), "₹", true)
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save Quick Chips")
                }
            }
        }
    }
}
