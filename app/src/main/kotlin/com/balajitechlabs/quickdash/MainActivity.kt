package com.balajitechlabs.quickdash

import android.graphics.Color as AndroidColor
import android.os.Bundle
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import com.balajitechlabs.quickdash.ui.components.AppRipple
import com.balajitechlabs.quickdash.ui.components.EdgeEffectStyle
import com.balajitechlabs.quickdash.ui.components.EdgeNotificationBanner
import com.balajitechlabs.quickdash.ui.components.EdgeNotificationOverlay
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashAnimatedBackground
import com.balajitechlabs.quickdash.ui.components.QuickDashTopTabBar
import com.balajitechlabs.quickdash.ui.components.liquidRipple
import com.balajitechlabs.quickdash.ui.home.HomeScreen
import com.balajitechlabs.quickdash.ui.onboarding.OnboardingFlow
import com.balajitechlabs.quickdash.ui.settings.AppearanceScreen
import com.balajitechlabs.quickdash.ui.settings.SettingsScreen
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import kotlin.math.abs
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SmoothEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

private enum class AppDestination {
    SETTINGS,
    APPEARANCE,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val store = ThemeSettingsStore(applicationContext)

        enableEdgeToEdge()
        setContent {
            val prefs by store.prefsFlow.collectAsStateWithLifecycle(initialValue = QuickDashPrefs())
            val scope = rememberCoroutineScope()
            var destination by remember { mutableStateOf(AppDestination.SETTINGS) }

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
                                    AppRipple.fire()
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
                            LaunchedEffect(pagerState.currentPage, destination) {
                                // Subtle liquid ripple on tab/page change after initial composition
                                if (pagerState.settledPage != pagerState.currentPage || destination == AppDestination.APPEARANCE) {
                                    AppRipple.fire()
                                }
                            }
                            BackHandler(enabled = destination == AppDestination.APPEARANCE || pagerState.currentPage == 1) {
                                if (destination == AppDestination.APPEARANCE) {
                                    destination = AppDestination.SETTINGS
                                    AppRipple.fire()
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
                                    stepIndex = if (destination == AppDestination.APPEARANCE) 2 else pagerState.currentPage,
                                    ambientDrift = true,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .hazeSource(state = hazeState),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .hazeSource(state = navHazeState),
                                ) {
                                    AnimatedContent(
                                        targetState = destination,
                                        transitionSpec = {
                                            if (targetState == AppDestination.APPEARANCE) {
                                                (scaleIn(initialScale = 0.94f, animationSpec = tween(320, easing = SmoothEase)) +
                                                    fadeIn(tween(260, easing = SmoothEase)))
                                                    .togetherWith(
                                                        scaleOut(targetScale = 1.04f, animationSpec = tween(240, easing = SmoothEase)) +
                                                            fadeOut(tween(180)),
                                                    )
                                            } else {
                                                (scaleIn(initialScale = 1.04f, animationSpec = tween(320, easing = SmoothEase)) +
                                                    fadeIn(tween(260, easing = SmoothEase)))
                                                    .togetherWith(
                                                        scaleOut(targetScale = 0.94f, animationSpec = tween(240, easing = SmoothEase)) +
                                                            fadeOut(tween(180)),
                                                    )
                                            }
                                        },
                                        label = "settings_nav",
                                    ) { screen ->
                                        when (screen) {
                                            AppDestination.SETTINGS -> HorizontalPager(
                                                state = pagerState,
                                                modifier = Modifier.fillMaxSize(),
                                            ) { page ->
                                                val pageDist = abs((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                                                val pageScale = 1f - 0.05f * pageDist
                                                val pageAlpha = 1f - 0.35f * pageDist
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer {
                                                            scaleX = pageScale
                                                            scaleY = pageScale
                                                            alpha = pageAlpha
                                                        },
                                                ) {
                                                    when (page) {
                                                        0 -> HomeScreen(
                                                            prefs = prefs,
                                                            hazeState = hazeState,
                                                        )
                                                        else -> SettingsScreen(
                                                            prefs = prefs,
                                                            hazeState = hazeState,
                                                            onOpenAppearance = {
                                                                destination = AppDestination.APPEARANCE
                                                            },
                                                            onToggleTrigger = onToggleTrigger,
                                                            onReplayOnboarding = {
                                                                scope.launch {
                                                                    destination = AppDestination.SETTINGS
                                                                    store.resetToDefaults()
                                                                }
                                                            },
                                                        )
                                                    }
                                                }
                                            }
                                            AppDestination.APPEARANCE -> AppearanceScreen(
                                                prefs = prefs,
                                                hazeState = hazeState,
                                                onBack = {
                                                    destination = AppDestination.SETTINGS
                                                    AppRipple.fire()
                                                },
                                                onSelectThemeMode = { mode -> scope.launch { store.setThemeMode(mode) } },
                                                onToggleAmoled = { enabled -> scope.launch { store.setAmoledMode(enabled) } },
                                                onSelectSeed = { seed -> scope.launch { store.setThemeColorSeed(seed) } },
                                            )
                                        }
                                    }
                                }

                                // Smooth top-edge fade so scrolled titles softly fade behind the status bar with zero hard line
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(116.dp)
                                        .align(Alignment.TopCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                0.0f to scheme.background,
                                                0.38f to scheme.background.copy(alpha = 0.88f),
                                                0.72f to scheme.background.copy(alpha = 0.35f),
                                                1.0f to Color.Transparent,
                                            ),
                                        ),
                                )

                                QuickDashTopTabBar(
                                    pageOffset = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f),
                                    onSelectPage = { page ->
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    },
                                    hazeState = navHazeState,
                                    isDeepPage = destination == AppDestination.APPEARANCE,
                                    deepTitle = "Appearance",
                                    onBack = { destination = AppDestination.SETTINGS },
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
}
