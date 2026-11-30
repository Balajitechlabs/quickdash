package com.balajitechlabs.quickdash.ui.tools

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuickPayScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onToggleEnabled: (Boolean) -> Unit,
    onSaveDetails: (upiId: String, name: String, note: String) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current

    var upiId by remember(prefs.quickPayUpiId) { mutableStateOf(prefs.quickPayUpiId) }
    var payeeName by remember(prefs.quickPayName) { mutableStateOf(prefs.quickPayName) }
    var defaultNote by remember(prefs.quickPayNote) { mutableStateOf(prefs.quickPayNote) }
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

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 1)) {
                Text(
                    text = "UPI DETAILS",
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
                            value = defaultNote,
                            onValueChange = { defaultNote = it },
                            label = { Text("Default Note (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                onSaveDetails(upiId, payeeName, defaultNote)
                                showSavedState = true
                                Toast.makeText(
                                    context,
                                    if (upiId.isBlank()) "Quick Pay details cleared" else "Saved ${upiId.trim()}",
                                    Toast.LENGTH_SHORT,
                                ).show()
                                edgeFeedback(
                                    "Quick Pay Saved",
                                    if (upiId.isBlank()) "Cleared UPI details" else upiId.trim(),
                                    "QP",
                                    true,
                                )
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
                                Text("Save Quick Pay Details")
                            }
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.staggeredRiseIn(index = 2)) {
                OutlinedButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        QuickDashOverlayController.showFloatingPills(context)
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Test in Floating Pills")
                }
            }
        }
    }
}
