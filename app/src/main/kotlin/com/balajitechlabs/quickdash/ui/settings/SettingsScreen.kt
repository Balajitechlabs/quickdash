package com.balajitechlabs.quickdash.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.balajitechlabs.quickdash.BuildConfig
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.util.PermissionUtils
import dev.chrisbanes.haze.HazeState

private const val GITHUB_REPO_URL = "https://github.com/Balajitechlabs/quickdash"
private const val GITHUB_RELEASES_URL = "https://github.com/Balajitechlabs/quickdash/releases"

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onOpenAppearance: () -> Unit,
    onToggleTrigger: (String) -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current

    var hasOverlay by remember { mutableStateOf(PermissionUtils.hasOverlayPermission(context)) }
    var hasNotifications by remember { mutableStateOf(PermissionUtils.hasNotificationPermission(context)) }
    var canInstallUpdates by remember { mutableStateOf(PermissionUtils.canInstallUpdates(context)) }
    var hasAccessibility by remember { mutableStateOf(PermissionUtils.isAccessibilityEnabled(context)) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifications = granted
        edgeFeedback(
            if (granted) "Notifications Allowed" else "Notifications Off",
            if (granted) "Status and update alerts enabled" else "Disabled in system settings",
            "NT",
            granted,
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowOverlay = PermissionUtils.hasOverlayPermission(context)
                val nowNotif = PermissionUtils.hasNotificationPermission(context)
                val nowInstall = PermissionUtils.canInstallUpdates(context)
                val nowAccess = PermissionUtils.isAccessibilityEnabled(context)

                when {
                    !hasOverlay && nowOverlay ->
                        edgeFeedback("Overlay Granted", "QuickDash can float over apps", "OV", true)
                    !hasNotifications && nowNotif ->
                        edgeFeedback("Notifications Allowed", "Status and update alerts enabled", "NT", true)
                    !canInstallUpdates && nowInstall ->
                        edgeFeedback("Updates Enabled", "In-app update installs allowed", "UP", true)
                    !hasAccessibility && nowAccess ->
                        edgeFeedback("Accessibility Enabled", "Gesture triggers ready", "AC", true)
                }

                hasOverlay = nowOverlay
                hasNotifications = nowNotif
                canInstallUpdates = nowInstall
                hasAccessibility = nowAccess
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val grantedCount = listOf(hasOverlay, hasNotifications, canInstallUpdates, hasAccessibility).count { it }
    val triggerOptions = listOf(
        Triple("Search", "Quick Search", Icons.Rounded.Search),
        Triple("Float", "Floating Bubble", Icons.Rounded.Layers),
        Triple("Tile", "Quick Tile", Icons.Rounded.GridView),
        Triple("Native", "Text Menu", Icons.Rounded.TextFields),
    )

    val themeSubtitle = buildString {
        append(prefs.themeMode.label)
        if (prefs.amoledMode) append(" · AMOLED Black")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Brand & live status header card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                            .size(54.dp)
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
                            contentDescription = "QuickDash icon",
                            modifier = Modifier.size(64.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "QuickDash",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                            )
                            Surface(
                                shape = CircleShape,
                                color = scheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSecondaryContainer,
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$grantedCount/4 permissions · ${prefs.selectedTriggers.size} triggers active",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Open QuickDash By (Triggers)
        item {
            SectionLabel("OPEN QUICKDASH BY")
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = scheme.surfaceContainerHigh,
            ) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    triggerOptions.forEach { (key, label, icon) ->
                        val active = key in prefs.selectedTriggers
                        FilterChip(
                            selected = active,
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onToggleTrigger(key)
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = scheme.primary,
                                selectedLabelColor = scheme.onPrimary,
                                selectedLeadingIconColor = scheme.onPrimary,
                            ),
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (active) Icons.Rounded.Check else icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                    }
                }
            }
        }

        // Appearance
        item {
            SectionLabel("PERSONALIZE")
            Spacer(Modifier.height(8.dp))
            SegmentedCardGroup(hazeState = hazeState) {
                SegmentedItemCard(
                    title = "Appearance & Theme",
                    subtitle = themeSubtitle,
                    badgeLabel = "TH",
                    badgeColors = extras.badgeLavender,
                    badgeIcon = Icons.Rounded.Palette,
                    onClick = onOpenAppearance,
                )
            }
        }

        // Source Code & About
        item {
            SectionLabel("SOURCE CODE & ABOUT")
            Spacer(Modifier.height(8.dp))
            SegmentedCardGroup(hazeState = hazeState) {
                SegmentedItemCard(
                    title = "Source Code on GitHub",
                    subtitle = "Balajitechlabs/quickdash · Open source",
                    badgeLabel = "GH",
                    badgeColors = extras.badgeSky,
                    badgeIcon = Icons.Rounded.Code,
                    trailingText = "Open",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO_URL)))
                    },
                )
                SegmentedItemCard(
                    title = "Releases & Changelog",
                    subtitle = "Check latest builds and release notes",
                    badgeLabel = "RL",
                    badgeColors = extras.badgeAmber,
                    badgeIcon = Icons.Rounded.NewReleases,
                    trailingText = "View",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_RELEASES_URL)))
                    },
                )
                SegmentedItemCard(
                    title = "QuickDash v${BuildConfig.VERSION_NAME}",
                    subtitle = "Flavor: ${BuildConfig.FLAVOR} · Zero trackers · On-device",
                    badgeLabel = "QD",
                    badgeColors = extras.badgeMint,
                    badgeDrawableRes = R.drawable.ic_launcher_monochrome,
                )
            }
        }

        // Real Permissions (Unified Collapsible Card at Bottom)
        item {
            var permissionsExpanded by remember { mutableStateOf(false) }
            val chevronRotation by animateFloatAsState(
                targetValue = if (permissionsExpanded) 180f else 0f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                label = "permChevron",
            )
            SectionLabel("PERMISSIONS")
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .animateContentSize(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)),
                shape = RoundedCornerShape(24.dp),
                color = scheme.surfaceContainerHigh,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                permissionsExpanded = !permissionsExpanded
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Permissions",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = "$grantedCount of 4 allowed",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (permissionsExpanded) "Collapse" else "Expand",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.rotate(chevronRotation),
                        )
                    }

                    AnimatedVisibility(
                        visible = permissionsExpanded,
                        enter = expandVertically(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 6.dp, bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            SegmentedItemCard(
                                title = "Display Over Other Apps",
                                subtitle = "Float QuickDash tools over any screen",
                                badgeLabel = "OV",
                                badgeColors = extras.badgeMint,
                                badgeIcon = Icons.Rounded.PictureInPictureAlt,
                                trailingText = if (hasOverlay) "Allowed" else "Allow",
                                isGranted = hasOverlay,
                                onClick = { PermissionUtils.openOverlaySettings(context) },
                            )
                            SegmentedItemCard(
                                title = "Notifications",
                                subtitle = "Quick-tile status and update alerts",
                                badgeLabel = "NT",
                                badgeColors = extras.badgeSky,
                                badgeIcon = Icons.Rounded.NotificationsActive,
                                trailingText = if (hasNotifications) "Allowed" else "Allow",
                                isGranted = hasNotifications,
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifications) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        PermissionUtils.openNotificationSettings(context)
                                    }
                                },
                            )
                            SegmentedItemCard(
                                title = "Install Updates",
                                subtitle = "Allow in-app update installation",
                                badgeLabel = "UP",
                                badgeColors = extras.badgeAmber,
                                badgeIcon = Icons.Rounded.SystemUpdate,
                                trailingText = if (canInstallUpdates) "Allowed" else "Allow",
                                isGranted = canInstallUpdates,
                                onClick = { PermissionUtils.openInstallUpdatesSettings(context) },
                            )
                            SegmentedItemCard(
                                title = "Accessibility",
                                subtitle = "Optional — tilt and gesture triggers",
                                badgeLabel = "AC",
                                badgeColors = extras.badgeLavender,
                                badgeIcon = Icons.Rounded.AccessibilityNew,
                                trailingText = if (hasAccessibility) "Enabled" else "Enable",
                                isGranted = hasAccessibility,
                                onClick = { PermissionUtils.openAccessibilitySettings(context) },
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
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
