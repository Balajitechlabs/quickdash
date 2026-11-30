package com.balajitechlabs.quickdash.ui.tools

import android.view.HapticFeedbackConstants
import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.util.UUID

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

    val active = prefs.activeQuickPayProfile
    var editingId by remember(active?.id) { mutableStateOf(active?.id ?: UUID.randomUUID().toString()) }
    var upiId by remember(active?.id, active?.upiId) { mutableStateOf(active?.upiId.orEmpty()) }
    var payeeName by remember(active?.id, active?.name) { mutableStateOf(active?.name.orEmpty()) }
    var defaultNote by remember(active?.id, active?.note) { mutableStateOf(active?.note.orEmpty()) }
    var defaultAmount by remember(active?.id, active?.defaultAmount) { mutableStateOf(active?.defaultAmount.orEmpty()) }
    var presetsInput by remember(prefs.quickPayPresetAmounts) { mutableStateOf(prefs.quickPayPresetAmounts) }
    var showSavedState by remember { mutableStateOf(false) }

    LaunchedEffect(showSavedState) {
        if (showSavedState) {
            delay(2000)
            showSavedState = false
        }
    }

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

        if (prefs.quickPayProfiles.isNotEmpty()) {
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
                                    editingId = UUID.randomUUID().toString()
                                    upiId = ""
                                    payeeName = ""
                                    defaultNote = ""
                                    defaultAmount = ""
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        prefs.quickPayProfiles.forEach { profile ->
                            val isSelected = profile.id == prefs.activeQuickPayId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        editingId = profile.id
                                        upiId = profile.upiId
                                        payeeName = profile.name
                                        defaultNote = profile.note
                                        defaultAmount = profile.defaultAmount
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
                    text = "UPI & CUSTOM AMOUNT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = scheme.surfaceContainerHigh,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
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
                                showSavedState = true
                                Toast.makeText(context, "Saved ${upiId.trim()}", Toast.LENGTH_SHORT).show()
                                edgeFeedback("Quick Pay Saved", upiId.trim(), "QP", true)
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (showSavedState) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                )
                                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                Text("Saved!")
                            } else {
                                Text("Save UPI Profile")
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 3)) {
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
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = scheme.surfaceContainerHigh,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = presetsInput,
                            onValueChange = { presetsInput = it },
                            label = { Text("Quick Amount Chips (comma separated)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onSavePresets(presetsInput)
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

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredRiseIn(index = 4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        QuickDashOverlayController.showFloatingPills(context)
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Open Float")
                }

                if (upiId.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            shareQuickPayQr(context, upiId, payeeName, defaultAmount, defaultNote)
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Share QR")
                    }
                }
            }
        }
    }
}
