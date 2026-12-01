package com.balajitechlabs.quickdash.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "quickdash_prefs")

enum class ThemeMode(val key: String, val label: String) {
    AUTO("auto", "Auto"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

data class QuickPayProfile(
    val id: String = UUID.randomUUID().toString(),
    val upiId: String,
    val name: String = "",
    val note: String = "",
    val defaultAmount: String = "",
)

data class QuickDashPrefs(
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val amoledMode: Boolean = true,
    val themeColorSeed: String = THEME_SEED_NEUTRAL,
    val onboardingCompleted: Boolean = false,
    val selectedTriggers: Set<String> = setOf("Search"),
    val selectedPills: Set<String> = setOf("Quick Pay"),
    val quickPayEnabled: Boolean = true,
    val quickPayProfiles: List<QuickPayProfile> = emptyList(),
    val activeQuickPayId: String = "",
    val quickPayUpiId: String = "",
    val quickPayName: String = "",
    val quickPayNote: String = "",
    val quickPayDefaultAmount: String = "",
    val quickPayPresetAmounts: String = "50,100,200,500",
    val quickPayRequireAmount: Boolean = true,
    val quickPayAutoBrightness: Boolean = true,
    val floatTileAdded: Boolean = false,
    val volumeUpDoublePressEnabled: Boolean = false,
    val volumeDownDoublePressEnabled: Boolean = false,
    val volumeDoublePressWindowMs: Int = 320,
    val volumeKeepNativeUi: Boolean = true,
    val shakeTriggerEnabled: Boolean = false,
    val shakeIntensity: Float = 0.5f,
) {
    val presetAmountList: List<String>
        get() = quickPayPresetAmounts
            .split(",")
            .map { it.trim() }
            .filter { (it.toDoubleOrNull() ?: 0.0) > 0.0 }
            .ifEmpty { listOf("50", "100", "200", "500") }
    val activeQuickPayProfile: QuickPayProfile?
        get() = quickPayProfiles.firstOrNull { it.id == activeQuickPayId }
            ?: quickPayProfiles.firstOrNull()
}

const val THEME_SEED_SYSTEM = "system"
const val THEME_SEED_SYSTEM_KEY = THEME_SEED_SYSTEM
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
        val QUICK_PAY_PROFILES = stringPreferencesKey("quick_pay_profiles_json")
        val QUICK_PAY_ACTIVE_ID = stringPreferencesKey("quick_pay_active_id")
        val QUICK_PAY_UPI_ID = stringPreferencesKey("quick_pay_upi_id")
        val QUICK_PAY_NAME = stringPreferencesKey("quick_pay_name")
        val QUICK_PAY_NOTE = stringPreferencesKey("quick_pay_note")
        val QUICK_PAY_PRESETS = stringPreferencesKey("quick_pay_presets")
        val QUICK_PAY_REQUIRE_AMOUNT = booleanPreferencesKey("quick_pay_require_amount")
        val QUICK_PAY_AUTO_BRIGHTNESS = booleanPreferencesKey("quick_pay_auto_brightness")
        val FLOAT_TILE_ADDED = booleanPreferencesKey("float_tile_added")
        val VOLUME_UP_DOUBLE_PRESS = booleanPreferencesKey("volume_up_double_press_enabled")
        val VOLUME_DOWN_DOUBLE_PRESS = booleanPreferencesKey("volume_down_double_press_enabled")
        val VOLUME_DOUBLE_PRESS_WINDOW_MS = intPreferencesKey("volume_double_press_window_ms")
        val VOLUME_KEEP_NATIVE_UI = booleanPreferencesKey("volume_keep_native_ui")
        val SHAKE_TRIGGER_ENABLED = booleanPreferencesKey("shake_trigger_enabled")
        val SHAKE_INTENSITY = floatPreferencesKey("shake_intensity")
    }

    val prefsFlow: Flow<QuickDashPrefs> = context.dataStore.data.map { prefs ->
        val legacyUpi = prefs[Keys.QUICK_PAY_UPI_ID] ?: ""
        val legacyName = prefs[Keys.QUICK_PAY_NAME] ?: ""
        val legacyNote = prefs[Keys.QUICK_PAY_NOTE] ?: ""
        val rawProfiles = prefs[Keys.QUICK_PAY_PROFILES]
        val profiles = if (!rawProfiles.isNullOrBlank()) {
            decodeProfiles(rawProfiles)
        } else if (legacyUpi.isNotBlank()) {
            listOf(
                QuickPayProfile(
                    id = "default",
                    upiId = legacyUpi,
                    name = legacyName,
                    note = legacyNote,
                ),
            )
        } else {
            emptyList()
        }
        val activeId = prefs[Keys.QUICK_PAY_ACTIVE_ID] ?: profiles.firstOrNull()?.id.orEmpty()
        val activeProfile = profiles.firstOrNull { it.id == activeId } ?: profiles.firstOrNull()

        QuickDashPrefs(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            amoledMode = prefs[Keys.AMOLED_MODE] ?: true,
            themeColorSeed = prefs[Keys.THEME_COLOR_SEED] ?: THEME_SEED_NEUTRAL,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            selectedTriggers = prefs[Keys.TRIGGERS] ?: setOf("Search"),
            selectedPills = prefs[Keys.PILLS] ?: setOf("Quick Pay"),
            quickPayEnabled = prefs[Keys.QUICK_PAY_ENABLED] ?: true,
            quickPayProfiles = profiles,
            activeQuickPayId = activeProfile?.id.orEmpty(),
            quickPayUpiId = activeProfile?.upiId ?: legacyUpi,
            quickPayName = activeProfile?.name ?: legacyName,
            quickPayNote = activeProfile?.note ?: legacyNote,
            quickPayDefaultAmount = activeProfile?.defaultAmount.orEmpty(),
            quickPayPresetAmounts = prefs[Keys.QUICK_PAY_PRESETS] ?: "50,100,200,500",
            quickPayRequireAmount = prefs[Keys.QUICK_PAY_REQUIRE_AMOUNT] ?: true,
            quickPayAutoBrightness = prefs[Keys.QUICK_PAY_AUTO_BRIGHTNESS] ?: true,
            floatTileAdded = prefs[Keys.FLOAT_TILE_ADDED] ?: false,
            volumeUpDoublePressEnabled = prefs[Keys.VOLUME_UP_DOUBLE_PRESS] ?: false,
            volumeDownDoublePressEnabled = prefs[Keys.VOLUME_DOWN_DOUBLE_PRESS] ?: false,
            volumeDoublePressWindowMs = prefs[Keys.VOLUME_DOUBLE_PRESS_WINDOW_MS] ?: 320,
            volumeKeepNativeUi = prefs[Keys.VOLUME_KEEP_NATIVE_UI] ?: true,
            shakeTriggerEnabled = prefs[Keys.SHAKE_TRIGGER_ENABLED] ?: false,
            shakeIntensity = prefs[Keys.SHAKE_INTENSITY] ?: 0.5f,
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

    suspend fun upsertQuickPayProfile(profile: QuickPayProfile, setActive: Boolean = true) {
        context.dataStore.edit { prefs ->
            val current = decodeProfiles(prefs[Keys.QUICK_PAY_PROFILES]).toMutableList()
            val clean = profile.copy(
                upiId = profile.upiId.trim(),
                name = profile.name.trim(),
                note = profile.note.trim(),
                defaultAmount = profile.defaultAmount.trim(),
            )
            val idx = current.indexOfFirst { it.id == clean.id }
            if (idx >= 0) current[idx] = clean else current.add(clean)
            prefs[Keys.QUICK_PAY_PROFILES] = encodeProfiles(current)
            if (setActive || prefs[Keys.QUICK_PAY_ACTIVE_ID].isNullOrBlank()) {
                prefs[Keys.QUICK_PAY_ACTIVE_ID] = clean.id
            }
        }
    }

    suspend fun setActiveQuickPayProfile(id: String) {
        context.dataStore.edit { it[Keys.QUICK_PAY_ACTIVE_ID] = id }
    }

    suspend fun deleteQuickPayProfile(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeProfiles(prefs[Keys.QUICK_PAY_PROFILES]).filterNot { it.id == id }
            prefs[Keys.QUICK_PAY_PROFILES] = encodeProfiles(current)
            if (prefs[Keys.QUICK_PAY_ACTIVE_ID] == id) {
                prefs[Keys.QUICK_PAY_ACTIVE_ID] = current.firstOrNull()?.id.orEmpty()
            }
        }
    }

    suspend fun setQuickPayPresets(presetsCsv: String) {
        context.dataStore.edit { it[Keys.QUICK_PAY_PRESETS] = presetsCsv.trim() }
    }

    suspend fun setQuickPayRequireAmount(require: Boolean) {
        context.dataStore.edit { it[Keys.QUICK_PAY_REQUIRE_AMOUNT] = require }
    }

    suspend fun setQuickPayAutoBrightness(auto: Boolean) {
        context.dataStore.edit { it[Keys.QUICK_PAY_AUTO_BRIGHTNESS] = auto }
    }

    suspend fun setFloatTileAdded(added: Boolean) {
        context.dataStore.edit { it[Keys.FLOAT_TILE_ADDED] = added }
    }

    suspend fun setVolumeUpDoublePressEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOLUME_UP_DOUBLE_PRESS] = enabled }
    }

    suspend fun setVolumeDownDoublePressEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOLUME_DOWN_DOUBLE_PRESS] = enabled }
    }

    suspend fun setVolumeDoublePressWindowMs(windowMs: Int) {
        context.dataStore.edit { it[Keys.VOLUME_DOUBLE_PRESS_WINDOW_MS] = windowMs }
    }

    suspend fun setVolumeKeepNativeUi(keep: Boolean) {
        context.dataStore.edit { it[Keys.VOLUME_KEEP_NATIVE_UI] = keep }
    }

    suspend fun setShakeTriggerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHAKE_TRIGGER_ENABLED] = enabled }
    }

    suspend fun setShakeIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.SHAKE_INTENSITY] = intensity.coerceIn(0f, 1f) }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { it.clear() }
    }

    private fun encodeProfiles(list: List<QuickPayProfile>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("upiId", p.upiId)
                    put("name", p.name)
                    put("note", p.note)
                    put("defaultAmount", p.defaultAmount)
                },
            )
        }
        return arr.toString()
    }

    private fun decodeProfiles(raw: String?): List<QuickPayProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val upi = obj.optString("upiId")
                    if (upi.isNotBlank()) {
                        add(
                            QuickPayProfile(
                                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                upiId = upi,
                                name = obj.optString("name"),
                                note = obj.optString("note"),
                                defaultAmount = obj.optString("defaultAmount"),
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
