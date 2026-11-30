package com.balajitechlabs.quickdash.ui.home

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState

@Composable
fun HomeScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
) {
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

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
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredRiseIn(index = 0),
                shape = RoundedCornerShape(28.dp),
                color = scheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_background),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = "QuickDash",
                            modifier = Modifier.size(62.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "QuickDash",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = "${prefs.selectedTriggers.size} triggers configured · Swipe for Settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 1)) {
                Text(
                    text = "QUICK TOOLS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                SegmentedItemCard(
                    title = "Power Tools",
                    subtitle = "App controls and background cleanup",
                    badgeLabel = "PW",
                    badgeColors = extras.badgeSky,
                    badgeIcon = Icons.Rounded.Bolt,
                    trailingText = "Soon",
                )
                SegmentedItemCard(
                    title = "Text Helper",
                    subtitle = "Clean tracking links from any selection",
                    badgeLabel = "TX",
                    badgeColors = extras.badgeLavender,
                    badgeIcon = Icons.Rounded.TextFields,
                    trailingText = "Soon",
                )
                SegmentedItemCard(
                    title = "Quick Collect",
                    subtitle = "Show your UPI QR over any app",
                    badgeLabel = "QR",
                    badgeColors = extras.badgeMint,
                    badgeIcon = Icons.Rounded.QrCode2,
                    trailingText = "Soon",
                )
            }
            }
        }
    }
}
