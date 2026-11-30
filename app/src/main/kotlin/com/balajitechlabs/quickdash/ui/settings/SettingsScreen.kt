package com.balajitechlabs.quickdash.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.BuildConfig
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.THEME_SEED_NEUTRAL
import com.balajitechlabs.quickdash.data.THEME_SEED_SYSTEM
import com.balajitechlabs.quickdash.ui.components.QuickDashAnimatedBackground
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.ambientFlowGlow
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.ui.theme.presetPalettes
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onOpenAppearance: () -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    val paletteLabel = when (prefs.themeColorSeed) {
        THEME_SEED_SYSTEM -> "Dynamic"
        THEME_SEED_NEUTRAL -> "Neutral"
        else -> presetPalettes.firstOrNull { it.seedHex.equals(prefs.themeColorSeed, ignoreCase = true) }?.name ?: "Custom"
    }
    val appearanceSummary = buildString {
        append(prefs.themeMode.label)
        if (prefs.amoledMode) append(" · OLED")
        append(" · $paletteLabel")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "QuickDash Settings",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onBackground,
                    )
                    Text(
                        text = "Your floating tools open from triggers — this screen keeps everything configured.",
                        fontSize = 13.sp,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionLabel("APPEARANCE")
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = "Theme & Colors",
                        subtitle = appearanceSummary,
                        badgeLabel = "TH",
                        badgeColors = extras.badgeLavender,
                        trailingText = "Edit",
                        onClick = onOpenAppearance,
                    )
                }
            }

            item {
                SectionLabel("TRIGGERS & FLOATING")
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = "Launch Triggers",
                        subtitle = prefs.selectedTriggers.joinToString(" · ").ifEmpty { "None selected" },
                        badgeLabel = "TR",
                        badgeColors = extras.badgeMint,
                        trailingText = "${prefs.selectedTriggers.size} on",
                        isGranted = prefs.selectedTriggers.isNotEmpty(),
                    )
                    SegmentedItemCard(
                        title = "Left-Edge Quick Pills",
                        subtitle = prefs.selectedPills.joinToString(", "),
                        badgeLabel = "PL",
                        badgeColors = extras.badgeSky,
                        trailingText = "${prefs.selectedPills.size} / 5",
                    )
                    SegmentedItemCard(
                        title = "Text Selection Button",
                        subtitle = "QuickDash inside Copy | Cut menu",
                        badgeLabel = "TX",
                        badgeColors = extras.badgeAmber,
                        trailingText = "Ready",
                        isGranted = true,
                    )
                }
            }

            item {
                SectionLabel("ABOUT")
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(
                    hazeState = hazeState,
                    modifier = Modifier.ambientFlowGlow(enabled = true),
                ) {
                    SegmentedItemCard(
                        title = "QuickDash v${BuildConfig.VERSION_NAME}",
                        subtitle = "Flavor: ${BuildConfig.FLAVOR} · Zero trackers · On-device",
                        badgeLabel = "QD",
                        badgeColors = extras.badgeMint,
                        badgeDrawableRes = com.balajitechlabs.quickdash.R.drawable.ic_launcher_monochrome,
                    )
                }
            }

            item {
                FilledTonalButton(
                    onClick = onReplayOnboarding,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.MediumContainerHeight),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(
                        text = "Replay Setup Onboarding",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.primary,
    )
}
