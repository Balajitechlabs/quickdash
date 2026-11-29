package com.balajitechlabs.quickdash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.ui.onboarding.OnboardingFlow
import com.balajitechlabs.quickdash.ui.settings.AppearanceScreen
import com.balajitechlabs.quickdash.ui.settings.SettingsScreen
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import kotlinx.coroutines.launch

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
                if (!prefs.onboardingCompleted) {
                    OnboardingFlow(
                        prefs = prefs,
                        onSelectThemeMode = { mode -> scope.launch { store.setThemeMode(mode) } },
                        onToggleAmoled = { enabled -> scope.launch { store.setAmoledMode(enabled) } },
                        onFinished = { triggers, pills ->
                            scope.launch {
                                store.setTriggers(triggers)
                                store.setPills(pills)
                                store.setOnboardingCompleted(true)
                            }
                        },
                    )
                } else {
                    BackHandler(enabled = destination == AppDestination.APPEARANCE) {
                        destination = AppDestination.SETTINGS
                    }
                    AnimatedContent(
                        targetState = destination,
                        transitionSpec = {
                            if (targetState == AppDestination.APPEARANCE) {
                                (slideInHorizontally(tween(280)) { it / 4 } + fadeIn(tween(240)))
                                    .togetherWith(slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(160)))
                            } else {
                                (slideInHorizontally(tween(280)) { -it / 4 } + fadeIn(tween(240)))
                                    .togetherWith(slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(160)))
                            }
                        },
                        label = "settings_nav",
                    ) { screen ->
                        when (screen) {
                            AppDestination.SETTINGS -> SettingsScreen(
                                prefs = prefs,
                                onOpenAppearance = { destination = AppDestination.APPEARANCE },
                                onReplayOnboarding = {
                                    scope.launch { store.setOnboardingCompleted(false) }
                                },
                            )
                            AppDestination.APPEARANCE -> AppearanceScreen(
                                prefs = prefs,
                                onBack = { destination = AppDestination.SETTINGS },
                                onSelectThemeMode = { mode -> scope.launch { store.setThemeMode(mode) } },
                                onToggleAmoled = { enabled -> scope.launch { store.setAmoledMode(enabled) } },
                                onSelectSeed = { seed -> scope.launch { store.setThemeColorSeed(seed) } },
                            )
                        }
                    }
                }
            }
        }
    }
}
