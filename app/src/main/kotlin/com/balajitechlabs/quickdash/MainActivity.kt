package com.balajitechlabs.quickdash

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.ui.components.AppRipple
import com.balajitechlabs.quickdash.ui.components.EdgeEffectStyle
import com.balajitechlabs.quickdash.ui.components.EdgeNotificationBanner
import com.balajitechlabs.quickdash.ui.components.EdgeNotificationOverlay
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashAnimatedBackground
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashTopStatusFade
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashTopTabBar
import com.balajitechlabs.quickdash.ui.components.kit.topEdgeFadeMask
import com.balajitechlabs.quickdash.ui.components.liquidRipple
import com.balajitechlabs.quickdash.ui.home.HomeScreen
import com.balajitechlabs.quickdash.ui.onboarding.OnboardingFlow
import com.balajitechlabs.quickdash.ui.settings.AppearanceScreen
import com.balajitechlabs.quickdash.ui.settings.QuickTileScreen
import com.balajitechlabs.quickdash.data.AppUpdater
import com.balajitechlabs.quickdash.data.CrashLogStore
import com.balajitechlabs.quickdash.data.UpdateInfo
import com.balajitechlabs.quickdash.platform.StoreServices
import com.balajitechlabs.quickdash.services.UpdateCheckJobService
import com.balajitechlabs.quickdash.ui.settings.SettingsScreen
import com.balajitechlabs.quickdash.ui.settings.UpdateSheet
import com.balajitechlabs.quickdash.utils.UpdateNotificationHelper
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import com.balajitechlabs.quickdash.ui.tools.QuickChatScreen
import com.balajitechlabs.quickdash.ui.tools.QuickPayScreen
import kotlin.math.abs
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SmoothEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

private enum class AppDestination {
    MAIN,
    APPEARANCE,
    QUICK_PAY,
    QUICK_CHAT,
    QUICK_TILE,
}

class MainActivity : ComponentActivity() {
    private var pendingUpdateSheetFromIntent by mutableStateOf(false)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(com.balajitechlabs.quickdash.data.AppLanguageManager.wrapContext(newBase))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(UpdateNotificationHelper.EXTRA_SHOW_UPDATE_SHEET, false)) {
            pendingUpdateSheetFromIntent = true
        }
    }

    override fun onResume() {
        super.onResume()
        if (StoreServices.isPlayStoreBuild) {
            StoreServices.resumePendingPlayUpdateIfDownloaded(this)
        }
    }

    override fun onDestroy() {
        StoreServices.unregisterUpdateListener()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashLogStore.install(applicationContext)
        if (intent?.getBooleanExtra(UpdateNotificationHelper.EXTRA_SHOW_UPDATE_SHEET, false) == true) {
            pendingUpdateSheetFromIntent = true
        }

        val store = ThemeSettingsStore(applicationContext)

        enableEdgeToEdge()
        setContent {
            val prefs by store.prefsFlow.collectAsStateWithLifecycle(initialValue = QuickDashPrefs())
            val scope = rememberCoroutineScope()
            var destination by remember { mutableStateOf(AppDestination.MAIN) }
            var showLaunchReveal by remember { mutableStateOf(true) }
            var showUpdateSheet by remember { mutableStateOf(false) }
            var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
            var hasPlayUpdateAvailable by remember { mutableStateOf(false) }
            var isCheckingUpdate by remember { mutableStateOf(false) }
            var preReleaseEnabled by remember {
                mutableStateOf(AppUpdater.isPreReleaseEnabled(this@MainActivity))
            }

            fun runUpdateCheck(manual: Boolean, includePre: Boolean = preReleaseEnabled) {
                if (StoreServices.isPlayStoreBuild) {
                    if (manual) {
                        StoreServices.openStoreUpdate(this@MainActivity)
                    } else {
                        StoreServices.checkForPlayUpdate(this@MainActivity)
                    }
                    return
                }
                if (isCheckingUpdate) return
                isCheckingUpdate = true
                scope.launch {
                    val result = AppUpdater.checkForUpdates(includePreReleases = includePre)
                    updateInfo = result
                    isCheckingUpdate = false
                    if (!manual && result?.isUpdateAvailable == true &&
                        AppUpdater.shouldNotifyForVersion(this@MainActivity, result.versionName)
                    ) {
                        AppUpdater.markVersionNotified(this@MainActivity, result.versionName)
                        UpdateNotificationHelper.showUpdateNotification(this@MainActivity, result.versionName)
                    }
                }
            }

            LaunchedEffect(prefs.onboardingCompleted) {
                if (prefs.onboardingCompleted) {
                    if (StoreServices.isPlayStoreBuild) {
                        StoreServices.checkForPlayUpdate(this@MainActivity) { available ->
                            hasPlayUpdateAvailable = available
                        }
                        StoreServices.maybePromptInAppReview(this@MainActivity)
                    } else {
                        UpdateCheckJobService.schedule(this@MainActivity)
                        runUpdateCheck(manual = false)
                    }
                }
            }

            LaunchedEffect(pendingUpdateSheetFromIntent) {
                if (pendingUpdateSheetFromIntent) {
                    pendingUpdateSheetFromIntent = false
                    if (StoreServices.isPlayStoreBuild) {
                        StoreServices.openStoreUpdate(this@MainActivity)
                    } else {
                        showUpdateSheet = true
                        runUpdateCheck(manual = true)
                    }
                }
            }

            QuickDashTheme(prefs = prefs) {
                val isDark = com.balajitechlabs.quickdash.ui.theme.isQuickDashDarkTheme()
                val scheme = MaterialTheme.colorScheme
                var activeBanner by remember { mutableStateOf<EdgeNotificationBanner?>(null) }

                LaunchedEffect(activeBanner?.id) {
                    if (activeBanner != null) {
                        delay(2200)
                        activeBanner = null
                    }
                }

                val triggerEdgeFeedback: (String, String, String, Boolean) -> Unit = { title, subtitle, badge, enabled ->
                    activeBanner = EdgeNotificationBanner(
                        id = System.nanoTime(),
                        title = title,
                        subtitle = subtitle,
                        badge = badge,
                        style = if (enabled) EdgeEffectStyle.SWEEP else EdgeEffectStyle.GLOW,
                        accentColor = if (enabled) scheme.primary else scheme.outline,
                        isOffState = !enabled,
                    )
                }

                LaunchedEffect(isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        },
                    )
                }
                CompositionLocalProvider(LocalEdgeFeedback provides triggerEdgeFeedback) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .liquidRipple(trigger = AppRipple.trigger, origin = AppRipple.origin),
                    ) {
                        if (!prefs.onboardingCompleted) {
                            OnboardingFlow(
                                prefs = prefs,
                                onSelectThemeMode = { mode -> scope.launch { store.setThemeMode(mode) } },
                                onToggleAmoled = { enabled -> scope.launch { store.setAmoledMode(enabled) } },
                                onSelectSeed = { seed -> scope.launch { store.setThemeColorSeed(seed) } },
                                onFinished = { triggers, pills ->
                                    scope.launch {
                                        store.setTriggers(triggers)
                                        store.setPills(pills)
                                        store.setOnboardingCompleted(true)
                                    }
                                },
                            )
                        } else {
                            val hazeState = remember { HazeState() }
                            val navHazeState = remember { HazeState() }
                            val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
                            val onToggleTrigger: (String) -> Unit = { trigger ->
                                val current = prefs.selectedTriggers.toMutableSet()
                                if (trigger == "Search" || trigger == "Float") {
                                    current.remove("Search")
                                    current.remove("Float")
                                    current.add(trigger)
                                    scope.launch { store.setTriggers(current) }
                                } else {
                                    val added = trigger !in current
                                    if (added) current.add(trigger) else current.remove(trigger)
                                    scope.launch { store.setTriggers(current) }
                                    triggerEdgeFeedback(
                                        if (added) "$trigger Shortcut On" else "$trigger Shortcut Off",
                                        if (added) "QuickDash shortcut enabled" else "QuickDash shortcut disabled",
                                        trigger.take(2).uppercase(),
                                        added,
                                    )
                                }
                            }
                            BackHandler(enabled = destination != AppDestination.MAIN || pagerState.currentPage == 1) {
                                if (destination != AppDestination.MAIN) {
                                    destination = AppDestination.MAIN
                                } else {
                                    scope.launch { pagerState.animateScrollToPage(0) }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background),
                            ) {
                                QuickDashAnimatedBackground(
                                    stepIndex = if (destination != AppDestination.MAIN) 2 else pagerState.currentPage,
                                    ambientDrift = true,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .hazeSource(state = hazeState),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .topEdgeFadeMask()
                                        .hazeSource(state = navHazeState),
                                ) {
                                    AnimatedContent(
                                        targetState = destination,
                                        transitionSpec = {
                                            if (targetState != AppDestination.MAIN) {
                                                (slideInHorizontally(tween(320, easing = SmoothEase)) { it / 4 } +
                                                    fadeIn(tween(260, easing = SmoothEase)))
                                                    .togetherWith(
                                                        slideOutHorizontally(tween(240, easing = SmoothEase)) { -it / 4 } +
                                                            fadeOut(tween(180)),
                                                    )
                                            } else {
                                                (slideInHorizontally(tween(320, easing = SmoothEase)) { -it / 4 } +
                                                    fadeIn(tween(260, easing = SmoothEase)))
                                                    .togetherWith(
                                                        slideOutHorizontally(tween(240, easing = SmoothEase)) { it / 4 } +
                                                            fadeOut(tween(180)),
                                                    )
                                            }
                                        },
                                        label = "settings_nav",
                                    ) { screen ->
                                        when (screen) {
                                            AppDestination.MAIN -> HorizontalPager(
                                                state = pagerState,
                                                modifier = Modifier.fillMaxSize(),
                                            ) { page ->
                                                when (page) {
                                                    0 -> HomeScreen(
                                                        prefs = prefs,
                                                        hazeState = hazeState,
                                                        onOpenQuickPay = {
                                                            destination = AppDestination.QUICK_PAY
                                                        },
                                                        onToggleQuickPay = { enabled ->
                                                            scope.launch { store.setQuickPayEnabled(enabled) }
                                                        },
                                                        onOpenQuickChat = {
                                                            destination = AppDestination.QUICK_CHAT
                                                        },
                                                        onToggleQuickChat = { enabled ->
                                                            scope.launch { store.setQuickChatEnabled(enabled) }
                                                        },
                                                        onToggleVolumeUpDoublePress = { enabled ->
                                                            scope.launch { store.setVolumeUpDoublePressEnabled(enabled) }
                                                        },
                                                        onToggleVolumeDownDoublePress = { enabled ->
                                                            scope.launch { store.setVolumeDownDoublePressEnabled(enabled) }
                                                        },
                                                        onToggleVolumeKeepNativeUi = { keep ->
                                                            scope.launch { store.setVolumeKeepNativeUi(keep) }
                                                        },
                                                        onSelectVolumeDoublePressWindow = { ms ->
                                                            scope.launch { store.setVolumeDoublePressWindowMs(ms) }
                                                        },
                                                        onToggleShakeTrigger = { enabled ->
                                                            scope.launch { store.setShakeTriggerEnabled(enabled) }
                                                        },
                                                        onChangeShakeIntensity = { intensity ->
                                                            scope.launch { store.setShakeIntensity(intensity) }
                                                        },
                                                        hasUpdateAvailable = if (StoreServices.isPlayStoreBuild) {
                                                            hasPlayUpdateAvailable
                                                        } else {
                                                            updateInfo?.isUpdateAvailable == true
                                                        },
                                                        isDevBuild = updateInfo?.isDevBuild == true,
                                                        onOpenUpdateSheet = {
                                                            if (StoreServices.isPlayStoreBuild) {
                                                                StoreServices.openStoreUpdate(this@MainActivity)
                                                            } else {
                                                                showUpdateSheet = true
                                                                runUpdateCheck(manual = true)
                                                            }
                                                        },
                                                    )
                                                    else -> SettingsScreen(
                                                        prefs = prefs,
                                                        hazeState = hazeState,
                                                        onOpenAppearance = {
                                                            destination = AppDestination.APPEARANCE
                                                        },
                                                        onOpenQuickTile = {
                                                            destination = AppDestination.QUICK_TILE
                                                        },
                                                        onToggleTrigger = onToggleTrigger,
                                                        onReplayOnboarding = {
                                                            scope.launch {
                                                                destination = AppDestination.MAIN
                                                                store.resetToDefaults()
                                                            }
                                                        },
                                                    )
                                                }
                                            }
                                            AppDestination.APPEARANCE -> AppearanceScreen(
                                                prefs = prefs,
                                                hazeState = hazeState,
                                                onBack = {
                                                    destination = AppDestination.MAIN
                                                },
                                                onSelectThemeMode = { mode -> scope.launch { store.setThemeMode(mode) } },
                                                onToggleAmoled = { enabled -> scope.launch { store.setAmoledMode(enabled) } },
                                                onSelectSeed = { seed -> scope.launch { store.setThemeColorSeed(seed) } },
                                            )
                                            AppDestination.QUICK_PAY -> QuickPayScreen(
                                                prefs = prefs,
                                                hazeState = hazeState,
                                                onToggleEnabled = { enabled -> scope.launch { store.setQuickPayEnabled(enabled) } },
                                                onToggleRequireAmount = { req -> scope.launch { store.setQuickPayRequireAmount(req) } },
                                                onToggleAutoBrightness = { auto -> scope.launch { store.setQuickPayAutoBrightness(auto) } },
                                                onSavePresets = { csv -> scope.launch { store.setQuickPayPresets(csv) } },
                                                onSaveProfile = { profile ->
                                                    scope.launch { store.upsertQuickPayProfile(profile, setActive = true) }
                                                },
                                                onSelectProfile = { id ->
                                                    scope.launch { store.setActiveQuickPayProfile(id) }
                                                },
                                                onDeleteProfile = { id ->
                                                    scope.launch { store.deleteQuickPayProfile(id) }
                                                },
                                            )
                                            AppDestination.QUICK_CHAT -> QuickChatScreen(
                                                prefs = prefs,
                                                hazeState = hazeState,
                                                onToggleEnabled = { enabled -> scope.launch { store.setQuickChatEnabled(enabled) } },
                                                onSelectDefaultApp = { app -> scope.launch { store.setQuickChatDefaultApp(app) } },
                                                onSaveCountryCode = { code -> scope.launch { store.setQuickChatCountryCode(code) } },
                                                onSaveContact = { contact -> scope.launch { store.upsertQuickChatContact(contact) } },
                                                onDeleteContact = { id -> scope.launch { store.deleteQuickChatContact(id) } },
                                            )
                                            AppDestination.QUICK_TILE -> QuickTileScreen(
                                                prefs = prefs,
                                                hazeState = hazeState,
                                                onTileAddedChanged = { added ->
                                                    scope.launch { store.setFloatTileAdded(added) }
                                                },
                                            )
                                        }
                                    }
                                }

                                // Shared top status-bar progressive blur + feather-soft fade
                                QuickDashTopStatusFade(
                                    hazeState = navHazeState,
                                    modifier = Modifier.align(Alignment.TopCenter),
                                )

                                if (showUpdateSheet) {
                                    UpdateSheet(
                                        updateInfo = updateInfo,
                                        isChecking = isCheckingUpdate,
                                        preReleaseEnabled = preReleaseEnabled,
                                        onTogglePreRelease = { enabled ->
                                            preReleaseEnabled = enabled
                                            AppUpdater.setPreReleaseEnabled(this@MainActivity, enabled)
                                            runUpdateCheck(manual = true, includePre = enabled)
                                        },
                                        onCheckAgain = { runUpdateCheck(manual = true) },
                                        onDismiss = { showUpdateSheet = false },
                                    )
                                }

                                QuickDashTopTabBar(
                                    pageOffset = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f),
                                    onSelectPage = { page ->
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    },
                                    hazeState = navHazeState,
                                    isDeepPage = destination != AppDestination.MAIN,
                                    deepTitle = when (destination) {
                                        AppDestination.APPEARANCE -> "Appearance"
                                        AppDestination.QUICK_PAY -> "Quick Pay"
                                        AppDestination.QUICK_CHAT -> "Quick Chat"
                                        AppDestination.QUICK_TILE -> "Quick Tile"
                                        AppDestination.MAIN -> ""
                                    },
                                    onBack = { destination = AppDestination.MAIN },
                                    modifier = Modifier.align(Alignment.TopCenter),
                                )
                            }
                        }

                        EdgeNotificationOverlay(banner = activeBanner)

                        if (prefs.onboardingCompleted && showLaunchReveal) {
                            LaunchIconReveal(
                                onFinished = { showLaunchReveal = false },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaunchIconReveal(
    onFinished: () -> Unit,
) {
    val iconScale = remember { Animatable(0.65f) }
    val overlayAlpha = remember { Animatable(1f) }
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(Unit) {
        iconScale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    LaunchedEffect(Unit) {
        delay(170)
        AppRipple.fire()
        delay(80)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 280, easing = SmoothEase),
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(scheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    scaleX = iconScale.value
                    scaleY = iconScale.value
                }
                .clip(RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_background),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(116.dp),
            )
        }
    }
}
