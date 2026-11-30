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
    val selectedTriggers: Set<String> = setOf("Search"),
    val selectedPills: Set<String> = setOf("Quick Pay"),
    val quickPayEnabled: Boolean = true,
    val quickPayUpiId: String = "",
    val quickPayName: String = "",
    val quickPayNote: String = "",
    val floatTileAdded: Boolean = false,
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
        val QUICK_PAY_ENABLED = booleanPreferencesKey("quick_pay_enabled")
        val QUICK_PAY_UPI_ID = stringPreferencesKey("quick_pay_upi_id")
        val QUICK_PAY_NAME = stringPreferencesKey("quick_pay_name")
        val QUICK_PAY_NOTE = stringPreferencesKey("quick_pay_note")
        val FLOAT_TILE_ADDED = booleanPreferencesKey("float_tile_added")
    }

    val prefsFlow: Flow<QuickDashPrefs> = context.dataStore.data.map { prefs ->
        QuickDashPrefs(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            amoledMode = prefs[Keys.AMOLED_MODE] ?: true,
            themeColorSeed = prefs[Keys.THEME_COLOR_SEED] ?: THEME_SEED_NEUTRAL,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            selectedTriggers = prefs[Keys.TRIGGERS] ?: setOf("Search"),
            selectedPills = prefs[Keys.PILLS] ?: setOf("Quick Pay"),
            quickPayEnabled = prefs[Keys.QUICK_PAY_ENABLED] ?: true,
            quickPayUpiId = prefs[Keys.QUICK_PAY_UPI_ID] ?: "",
            quickPayName = prefs[Keys.QUICK_PAY_NAME] ?: "",
            quickPayNote = prefs[Keys.QUICK_PAY_NOTE] ?: "",
            floatTileAdded = prefs[Keys.FLOAT_TILE_ADDED] ?: false,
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

    suspend fun setQuickPayEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QUICK_PAY_ENABLED] = enabled }
    }

    suspend fun setQuickPayDetails(upiId: String, name: String, note: String) {
        context.dataStore.edit {
            it[Keys.QUICK_PAY_UPI_ID] = upiId.trim()
            it[Keys.QUICK_PAY_NAME] = name.trim()
            it[Keys.QUICK_PAY_NOTE] = note.trim()
        }
    }

    suspend fun setFloatTileAdded(added: Boolean) {
        context.dataStore.edit { it[Keys.FLOAT_TILE_ADDED] = added }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { it.clear() }
    }
}
