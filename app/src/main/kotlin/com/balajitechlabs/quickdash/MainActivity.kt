package com.balajitechlabs.quickdash

import android.graphics.Color as AndroidColor
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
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
import com.balajitechlabs.quickdash.ui.settings.SettingsScreen
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import com.balajitechlabs.quickdash.ui.tools.QuickChatScreen
import com.balajitechlabs.quickdash.ui.tools.QuickPayScreen
import kotlin.math.abs
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private val SmoothEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

private enum class AppDestination {
    MAIN,
    APPEARANCE,
    QUICK_PAY,
    QUICK_CHAT,
    QUICK_TILE,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val store = ThemeSettingsStore(applicationContext)

        if (handleProcessTextIntent(intent, store)) {
            finish()
            return
        }

        enableEdgeToEdge()
        setContent {
            val prefs by store.prefsFlow.collectAsStateWithLifecycle(initialValue = QuickDashPrefs())
            val scope = rememberCoroutineScope()
            var destination by remember { mutableStateOf(AppDestination.MAIN) }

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
                    }
                }
            }
        }
    }

    private fun handleProcessTextIntent(intent: Intent?, store: ThemeSettingsStore): Boolean {
        if (intent?.action != Intent.ACTION_PROCESS_TEXT) return false
        val text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.trim().orEmpty()
        if (text.isBlank()) return false

        val prefs = runBlocking(Dispatchers.IO) { store.prefsFlow.first() }
        val isUpi = text.startsWith("upi://", ignoreCase = true) ||
            Regex("^[a-zA-Z0-9.\\-_]+@[a-zA-Z0-9]+$").matches(text)
        if (isUpi && prefs.textMenuShowQuickPay) {
            val uri = if (text.startsWith("upi://", ignoreCase = true)) {
                Uri.parse(text)
            } else {
                Uri.parse("upi://pay?pa=${Uri.encode(text)}")
            }
            val chooser = Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), getString(R.string.scan_qr_pay_upi))
            runCatching { startActivity(chooser) }
            return true
        }

        val isPhoneOrAt = text.startsWith("@") || text.count { it.isDigit() } >= 7
        if (isPhoneOrAt && prefs.textMenuShowQuickChat && Settings.canDrawOverlays(this)) {
            QuickDashOverlayController.showQuickChat(this, text)
            return true
        }

        if (prefs.textMenuShowWebSearch) {
            val searchIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://duckduckgo.com/?q=${Uri.encode(text)}"),
            )
            runCatching { startActivity(searchIntent) }
            return true
        }

        return false
    }
}
