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
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.balajitechlabs.quickdash.BuildConfig
import com.balajitechlabs.quickdash.platform.StoreServices
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.ui.components.AppRipple
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashSwitchItemCard
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashCollapsibleCard
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashPermissionsList
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashPrimaryModeSelector
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.util.PermissionUtils
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val GITHUB_REPO_URL = "https://github.com/Balajitechlabs/quickdash"
private const val GITHUB_RELEASES_URL = "https://github.com/Balajitechlabs/quickdash/releases"

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onOpenAppearance: () -> Unit,
    onOpenQuickTile: () -> Unit,
    onToggleTrigger: (String) -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val edgeFeedback = LocalEdgeFeedback.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { ThemeSettingsStore(context.applicationContext) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = store.exportBackupJson()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray())
                        } != null
                    }.getOrDefault(false)
                }
                if (ok) {
                    edgeFeedback(
                        context.getString(R.string.settings_export_title),
                        context.getString(R.string.settings_export_done),
                        "BK",
                        true,
                    )
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                val ok = !raw.isNullOrBlank() && store.importBackupJson(raw)
                edgeFeedback(
                    context.getString(R.string.settings_import_title),
                    context.getString(if (ok) R.string.settings_import_done else R.string.settings_import_failed),
                    "RS",
                    ok,
                )
            }
        }
    }

    var hasOverlay by remember { mutableStateOf(PermissionUtils.hasOverlayPermission(context)) }
    var hasNotifications by remember { mutableStateOf(PermissionUtils.hasNotificationPermission(context)) }
    var canInstallUpdates by remember { mutableStateOf(PermissionUtils.canInstallUpdates(context)) }
    var hasAccessibility by remember { mutableStateOf(PermissionUtils.isAccessibilityEnabled(context)) }
    var showTextMenuSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showAboutMeSheet by remember { mutableStateOf(false) }
    var feedbackSheetIsBug by remember { mutableStateOf<Boolean?>(null) }
    var aboutMeRevealed by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val pullThresholdPx = with(density) { 40.dp.toPx() }
    val overscrollPull = remember { Animatable(0f) }

    val bottomOverscrollConnection = remember(aboutMeRevealed) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f) {
                    scope.launch {
                        val next = (overscrollPull.value + available.y).coerceIn(-pullThresholdPx * 1.6f, 0f)
                        overscrollPull.snapTo(next)
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (overscrollPull.value <= -pullThresholdPx) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    if (!aboutMeRevealed) {
                        aboutMeRevealed = true
                        edgeFeedback(
                            context.getString(R.string.about_me_dev_name),
                            context.getString(R.string.about_me_label),
                            context.getString(R.string.about_me_monogram),
                            true,
                        )
                        scope.launch {
                            delay(420)
                            showAboutMeSheet = true
                        }
                    } else {
                        showAboutMeSheet = true
                    }
                }
                overscrollPull.animateTo(
                    0f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                )
                return Velocity.Zero
            }
        }
    }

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

    val totalPermissions = if (StoreServices.isPlayStoreBuild) 3 else 4
    val grantedCount = if (StoreServices.isPlayStoreBuild) {
        listOf(hasOverlay, hasNotifications, hasAccessibility).count { it }
    } else {
        listOf(hasOverlay, hasNotifications, canInstallUpdates, hasAccessibility).count { it }
    }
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

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()

    LaunchedEffect(listState.firstVisibleItemIndex, aboutMeRevealed) {
        if (aboutMeRevealed && listState.firstVisibleItemIndex <= 2 && !showAboutMeSheet) {
            aboutMeRevealed = false
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(bottomOverscrollConnection),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = statusTop + 68.dp,
            bottom = navBottom + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Brand & live status header card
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
                            text = "$grantedCount/$totalPermissions permissions · ${prefs.selectedTriggers.size} triggers active",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Open QuickDash By (Single-Choice Primary Mode)
        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 1)) {
                SectionLabel("OPEN QUICKDASH BY")
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = scheme.surfaceContainerHigh,
                ) {
                    QuickDashPrimaryModeSelector(
                        selectedTriggers = prefs.selectedTriggers,
                        onSelectMode = onToggleTrigger,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }

        // Customization (Appearance + Quick Tile & Text Menu preferences)
        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 2)) {
                SectionLabel("CUSTOMIZATION")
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
                    SegmentedItemCard(
                        title = stringResource(R.string.settings_language_title),
                        subtitle = com.balajitechlabs.quickdash.data.AppLanguageManager.getCurrentLanguageLabel(
                            context,
                            stringResource(R.string.settings_language_system),
                        ),
                        badgeLabel = "LN",
                        badgeColors = extras.badgeMint,
                        badgeIcon = Icons.Rounded.Language,
                        onClick = { showLanguageSheet = true },
                    )
                    SegmentedItemCard(
                        title = "Quick Tile",
                        subtitle = if (prefs.floatTileAdded) "Float tile added in Control Centre" else "Add Float tile to Control Centre",
                        badgeLabel = "TL",
                        badgeColors = extras.badgeSky,
                        badgeIcon = Icons.Rounded.GridView,
                        trailingText = if (prefs.floatTileAdded) "Added" else "Add",
                        isGranted = prefs.floatTileAdded,
                        onClick = onOpenQuickTile,
                    )
                    QuickDashSwitchItemCard(
                        title = "Text Menu",
                        subtitle = "Show QuickDash in Copy | Cut menu",
                        badgeIcon = Icons.Rounded.TextFields,
                        badgeColors = extras.badgeMint,
                        checked = "Native" in prefs.selectedTriggers,
                        onCheckedChange = {
                            AppRipple.fire()
                            onToggleTrigger("Native")
                        },
                    )
                    if ("Native" in prefs.selectedTriggers) {
                        SegmentedItemCard(
                            title = stringResource(R.string.text_menu_row_title),
                            subtitle = stringResource(R.string.text_menu_row_sub),
                            badgeLabel = "TX",
                            badgeColors = extras.badgeAmber,
                            badgeIcon = Icons.Rounded.TextFields,
                            onClick = { showTextMenuSheet = true },
                        )
                    }
                }
            }
        }

        // Source Code & About
        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 3)) {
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
                    if (StoreServices.isPlayStoreBuild) {
                        SegmentedItemCard(
                            title = "Rate QuickDash on Play Store",
                            subtitle = "Leave a rating & review via Google Play",
                            badgeLabel = "★",
                            badgeColors = extras.badgeAmber,
                            badgeIcon = Icons.Rounded.NewReleases,
                            trailingText = "Rate",
                            onClick = {
                                (context as? android.app.Activity)?.let {
                                    StoreServices.requestInAppReview(it, openStoreFallback = true)
                                }
                            },
                        )
                        SegmentedItemCard(
                            title = "Check for Updates",
                            subtitle = "Update via Google Play Store",
                            badgeLabel = "UP",
                            badgeColors = extras.badgeMint,
                            badgeIcon = Icons.Rounded.NewReleases,
                            trailingText = "Check",
                            onClick = {
                                (context as? android.app.Activity)?.let {
                                    StoreServices.openStoreUpdate(it)
                                }
                            },
                        )
                    } else {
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
                    }
                    SegmentedItemCard(
                        title = "QuickDash v${BuildConfig.VERSION_NAME}",
                        subtitle = "Flavor: ${BuildConfig.FLAVOR} · Zero trackers · On-device",
                        badgeLabel = "QD",
                        badgeColors = extras.badgeMint,
                        badgeDrawableRes = R.drawable.ic_launcher_monochrome,
                    )
                }
            }
        }

        // Real Permissions (Unified Collapsible QuickDashKit Card at Bottom)
        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 4)) {
                SectionLabel("PERMISSIONS")
                Spacer(Modifier.height(8.dp))
                QuickDashCollapsibleCard(
                    title = "App Permissions",
                    subtitle = "$grantedCount of $totalPermissions allowed",
                ) {
                    QuickDashPermissionsList(
                        context = context,
                        hasOverlay = hasOverlay,
                        hasNotifications = hasNotifications,
                        canInstallUpdates = canInstallUpdates,
                        hasAccessibility = hasAccessibility,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 5)) {
                SectionLabel(stringResource(R.string.settings_feedback_header))
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = stringResource(R.string.feedback_bug_title),
                        subtitle = stringResource(R.string.feedback_bug_sub),
                        badgeLabel = "BG",
                        badgeIcon = Icons.Rounded.BugReport,
                        badgeColors = extras.badgeAmber,
                        onClick = { feedbackSheetIsBug = true },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.feedback_feature_title),
                        subtitle = stringResource(R.string.feedback_feature_sub),
                        badgeLabel = "FR",
                        badgeIcon = Icons.Rounded.Lightbulb,
                        badgeColors = extras.badgeMint,
                        onClick = { feedbackSheetIsBug = false },
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.staggeredRiseIn(index = 6)) {
                SectionLabel(stringResource(R.string.settings_backup_header))
                Spacer(Modifier.height(8.dp))
                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = stringResource(R.string.settings_export_title),
                        subtitle = stringResource(R.string.settings_export_sub),
                        badgeLabel = "EX",
                        badgeIcon = Icons.Rounded.FileUpload,
                        badgeColors = extras.badgeSky,
                        onClick = { exportLauncher.launch("quickdash-backup.json") },
                    )
                    SegmentedItemCard(
                        title = stringResource(R.string.settings_import_title),
                        subtitle = stringResource(R.string.settings_import_sub),
                        badgeLabel = "IM",
                        badgeIcon = Icons.Rounded.FileDownload,
                        badgeColors = extras.badgeMint,
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                    )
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
                    .staggeredRiseIn(index = 5)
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

        item {
            AboutMeSettingsFooter(
                revealed = aboutMeRevealed,
                externalPullPx = overscrollPull.value,
                onReveal = { aboutMeRevealed = true },
                onOpenAboutMe = { showAboutMeSheet = true },
                modifier = Modifier.staggeredRiseIn(index = 6),
            )
        }
    }

    if (showTextMenuSheet) {
        TextMenuSettingsSheet(
            prefs = prefs,
            hazeState = hazeState,
            onDismiss = { showTextMenuSheet = false },
            onToggleQuickChat = { enabled -> scope.launch { store.setTextMenuShowQuickChat(enabled) } },
            onToggleQuickPay = { enabled -> scope.launch { store.setTextMenuShowQuickPay(enabled) } },
            onToggleWebSearch = { enabled -> scope.launch { store.setTextMenuShowWebSearch(enabled) } },
        )
    }

    if (showAboutMeSheet) {
        AboutMeSheet(
            hazeState = hazeState,
            onDismiss = {
                showAboutMeSheet = false
                aboutMeRevealed = false
            },
        )
    }

    val activeFeedbackBug = feedbackSheetIsBug
    if (activeFeedbackBug != null) {
        FeedbackSheet(
            initialIsBug = activeFeedbackBug,
            onDismiss = { feedbackSheetIsBug = null },
        )
    }

    if (showLanguageSheet) {
        LanguageSheet(
            onDismiss = { showLanguageSheet = false },
        )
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
