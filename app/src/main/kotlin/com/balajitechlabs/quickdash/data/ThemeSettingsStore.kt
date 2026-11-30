package com.balajitechlabs.quickdash.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "quickdash_prefs")

enum class ThemeMode(val key: String, val label: String) {
    AUTO("auto", "Auto"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

data class QuickDashPrefs(
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val amoledMode: Boolean = true,
    val themeColorSeed: String = THEME_SEED_NEUTRAL,
    val onboardingCompleted: Boolean = false,
    val selectedTriggers: Set<String> = setOf("Search", "Float"),
    val selectedPills: Set<String> = setOf("Quick Collect", "Power Tools", "Freeze Apps", "Scan QR", "Text Tools"),
)

const val THEME_SEED_SYSTEM = "system"
const val THEME_SEED_NEUTRAL = "neutral"

class ThemeSettingsStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AMOLED_MODE = booleanPreferencesKey("amoled_mode")
        val THEME_COLOR_SEED = stringPreferencesKey("theme_color_seed")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val TRIGGERS = stringSetPreferencesKey("selected_triggers")
        val PILLS = stringSetPreferencesKey("selected_pills")
    }

    val prefsFlow: Flow<QuickDashPrefs> = context.dataStore.data.map { prefs ->
        QuickDashPrefs(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            amoledMode = prefs[Keys.AMOLED_MODE] ?: true,
            themeColorSeed = prefs[Keys.THEME_COLOR_SEED] ?: THEME_SEED_NEUTRAL,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            selectedTriggers = prefs[Keys.TRIGGERS] ?: setOf("Search", "Float"),
            selectedPills = prefs[Keys.PILLS]
                ?: setOf("Quick Collect", "Power Tools", "Freeze Apps", "Scan QR", "Text Tools"),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAmoledMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AMOLED_MODE] = enabled }
    }

    suspend fun setThemeColorSeed(seed: String) {
        context.dataStore.edit { it[Keys.THEME_COLOR_SEED] = seed }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setTriggers(triggers: Set<String>) {
        context.dataStore.edit { it[Keys.TRIGGERS] = triggers }
    }

    suspend fun setPills(pills: Set<String>) {
        context.dataStore.edit { it[Keys.PILLS] = pills }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { it.clear() }
    }
}
