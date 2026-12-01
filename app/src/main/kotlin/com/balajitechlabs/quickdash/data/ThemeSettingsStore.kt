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
import kotlinx.coroutines.flow.first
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

enum class QuickChatApp(
    val key: String,
    val label: String,
    val packageNames: List<String>,
) {
    WHATSAPP("whatsapp", "WhatsApp", listOf("com.whatsapp", "com.whatsapp.w4b")),
    TELEGRAM("telegram", "Telegram", listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram")),
    SIGNAL("signal", "Signal", listOf("org.thoughtcrime.securesms")),
    MESSAGES("messages", "Messages", emptyList());

    companion object {
        fun fromKey(key: String?): QuickChatApp = when (key) {
            "messenger", "messages" -> MESSAGES
            else -> entries.firstOrNull { it.key == key } ?: WHATSAPP
        }
    }
}

data class QuickChatContact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val handle: String,
    val app: QuickChatApp = QuickChatApp.WHATSAPP,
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
    val quickChatEnabled: Boolean = true,
    val quickChatDefaultApp: QuickChatApp = QuickChatApp.WHATSAPP,
    val quickChatCountryCode: String = "+91",
    val quickChatContacts: List<QuickChatContact> = emptyList(),
    val textMenuShowQuickChat: Boolean = true,
    val textMenuShowQuickPay: Boolean = true,
    val textMenuShowWebSearch: Boolean = true,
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
        val QUICK_CHAT_ENABLED = booleanPreferencesKey("quick_chat_enabled")
        val QUICK_CHAT_DEFAULT_APP = stringPreferencesKey("quick_chat_default_app")
        val QUICK_CHAT_COUNTRY_CODE = stringPreferencesKey("quick_chat_country_code")
        val QUICK_CHAT_CONTACTS = stringPreferencesKey("quick_chat_contacts_json")
        val TEXT_MENU_QUICK_CHAT = booleanPreferencesKey("text_menu_quick_chat")
        val TEXT_MENU_QUICK_PAY = booleanPreferencesKey("text_menu_quick_pay")
        val TEXT_MENU_WEB_SEARCH = booleanPreferencesKey("text_menu_web_search")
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
            quickChatEnabled = prefs[Keys.QUICK_CHAT_ENABLED] ?: true,
            quickChatDefaultApp = QuickChatApp.fromKey(prefs[Keys.QUICK_CHAT_DEFAULT_APP]),
            quickChatCountryCode = prefs[Keys.QUICK_CHAT_COUNTRY_CODE] ?: "+91",
            quickChatContacts = decodeQuickChatContacts(prefs[Keys.QUICK_CHAT_CONTACTS]),
            textMenuShowQuickChat = prefs[Keys.TEXT_MENU_QUICK_CHAT] ?: true,
            textMenuShowQuickPay = prefs[Keys.TEXT_MENU_QUICK_PAY] ?: true,
            textMenuShowWebSearch = prefs[Keys.TEXT_MENU_WEB_SEARCH] ?: true,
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

    suspend fun setQuickChatEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QUICK_CHAT_ENABLED] = enabled }
    }

    suspend fun setQuickChatDefaultApp(app: QuickChatApp) {
        context.dataStore.edit { it[Keys.QUICK_CHAT_DEFAULT_APP] = app.key }
    }

    suspend fun setQuickChatCountryCode(code: String) {
        val digits = code.filter { it.isDigit() }.take(4)
        context.dataStore.edit {
            it[Keys.QUICK_CHAT_COUNTRY_CODE] = if (digits.isNotEmpty()) "+$digits" else "+91"
        }
    }

    suspend fun upsertQuickChatContact(contact: QuickChatContact) {
        val cleanHandle = contact.handle.trim().take(40)
        if (cleanHandle.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = decodeQuickChatContacts(prefs[Keys.QUICK_CHAT_CONTACTS]).toMutableList()
            val clean = contact.copy(
                name = contact.name.trim().take(40),
                handle = cleanHandle,
            )
            val normalizedKey = clean.handle.lowercase()
            val idx = current.indexOfFirst {
                it.id == clean.id || (it.app == clean.app && it.handle.lowercase() == normalizedKey)
            }
            if (idx >= 0) {
                current[idx] = clean.copy(id = current[idx].id)
            } else {
                current.add(0, clean)
            }
            prefs[Keys.QUICK_CHAT_CONTACTS] = encodeQuickChatContacts(current.take(50))
        }
    }

    suspend fun deleteQuickChatContact(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeQuickChatContacts(prefs[Keys.QUICK_CHAT_CONTACTS]).filterNot { it.id == id }
            prefs[Keys.QUICK_CHAT_CONTACTS] = encodeQuickChatContacts(current)
        }
    }

    suspend fun setTextMenuShowQuickChat(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TEXT_MENU_QUICK_CHAT] = enabled }
    }

    suspend fun setTextMenuShowQuickPay(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TEXT_MENU_QUICK_PAY] = enabled }
    }

    suspend fun setTextMenuShowWebSearch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TEXT_MENU_WEB_SEARCH] = enabled }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun exportBackupJson(): String {
        val current = prefsFlow.first()
        return JSONObject().apply {
            put("version", 1)
            put("themeMode", current.themeMode.key)
            put("amoledMode", current.amoledMode)
            put("themeColorSeed", current.themeColorSeed)
            put("selectedTriggers", JSONArray(current.selectedTriggers.toList()))
            put("quickPayEnabled", current.quickPayEnabled)
            put("quickPayActiveId", current.activeQuickPayId)
            put("quickPayPresets", current.quickPayPresetAmounts)
            put("quickPayRequireAmount", current.quickPayRequireAmount)
            put("quickPayAutoBrightness", current.quickPayAutoBrightness)
            put("quickPayProfiles", JSONArray(encodeProfiles(current.quickPayProfiles)))
            put("quickChatEnabled", current.quickChatEnabled)
            put("quickChatDefaultApp", current.quickChatDefaultApp.key)
            put("quickChatCountryCode", current.quickChatCountryCode)
            put("quickChatContacts", JSONArray(encodeQuickChatContacts(current.quickChatContacts)))
            put("volumeUpDoublePress", current.volumeUpDoublePressEnabled)
            put("volumeDownDoublePress", current.volumeDownDoublePressEnabled)
            put("volumeDoublePressWindowMs", current.volumeDoublePressWindowMs)
            put("volumeKeepNativeUi", current.volumeKeepNativeUi)
            put("shakeTriggerEnabled", current.shakeTriggerEnabled)
            put("shakeIntensity", current.shakeIntensity.toDouble())
        }.toString(2)
    }

    suspend fun importBackupJson(raw: String): Boolean = runCatching {
        val obj = JSONObject(raw)
        val profiles = decodeProfiles(obj.optJSONArray("quickPayProfiles")?.toString())
        val contacts = decodeQuickChatContacts(obj.optJSONArray("quickChatContacts")?.toString())
        val triggersArr = obj.optJSONArray("selectedTriggers")
        val triggers = buildSet {
            if (triggersArr != null) {
                for (i in 0 until triggersArr.length()) {
                    triggersArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        }
        context.dataStore.edit { prefs ->
            obj.optString("themeMode").takeIf { it.isNotBlank() }?.let { prefs[Keys.THEME_MODE] = it }
            if (obj.has("amoledMode")) prefs[Keys.AMOLED_MODE] = obj.optBoolean("amoledMode", true)
            obj.optString("themeColorSeed").takeIf { it.isNotBlank() }?.let { prefs[Keys.THEME_COLOR_SEED] = it }
            if (triggers.isNotEmpty()) prefs[Keys.TRIGGERS] = triggers
            if (obj.has("quickPayEnabled")) prefs[Keys.QUICK_PAY_ENABLED] = obj.optBoolean("quickPayEnabled", true)
            obj.optString("quickPayActiveId").takeIf { it.isNotBlank() }?.let { prefs[Keys.QUICK_PAY_ACTIVE_ID] = it }
            obj.optString("quickPayPresets").takeIf { it.isNotBlank() }?.let { prefs[Keys.QUICK_PAY_PRESETS] = it }
            if (obj.has("quickPayRequireAmount")) prefs[Keys.QUICK_PAY_REQUIRE_AMOUNT] = obj.optBoolean("quickPayRequireAmount", true)
            if (obj.has("quickPayAutoBrightness")) prefs[Keys.QUICK_PAY_AUTO_BRIGHTNESS] = obj.optBoolean("quickPayAutoBrightness", true)
            if (profiles.isNotEmpty()) prefs[Keys.QUICK_PAY_PROFILES] = encodeProfiles(profiles)
            if (obj.has("quickChatEnabled")) prefs[Keys.QUICK_CHAT_ENABLED] = obj.optBoolean("quickChatEnabled", true)
            obj.optString("quickChatDefaultApp").takeIf { it.isNotBlank() }?.let { prefs[Keys.QUICK_CHAT_DEFAULT_APP] = it }
            obj.optString("quickChatCountryCode").takeIf { it.isNotBlank() }?.let { prefs[Keys.QUICK_CHAT_COUNTRY_CODE] = it }
            if (contacts.isNotEmpty()) prefs[Keys.QUICK_CHAT_CONTACTS] = encodeQuickChatContacts(contacts)
            if (obj.has("volumeUpDoublePress")) prefs[Keys.VOLUME_UP_DOUBLE_PRESS] = obj.optBoolean("volumeUpDoublePress", false)
            if (obj.has("volumeDownDoublePress")) prefs[Keys.VOLUME_DOWN_DOUBLE_PRESS] = obj.optBoolean("volumeDownDoublePress", false)
            if (obj.has("volumeDoublePressWindowMs")) prefs[Keys.VOLUME_DOUBLE_PRESS_WINDOW_MS] = obj.optInt("volumeDoublePressWindowMs", 320)
            if (obj.has("volumeKeepNativeUi")) prefs[Keys.VOLUME_KEEP_NATIVE_UI] = obj.optBoolean("volumeKeepNativeUi", true)
            if (obj.has("shakeTriggerEnabled")) prefs[Keys.SHAKE_TRIGGER_ENABLED] = obj.optBoolean("shakeTriggerEnabled", false)
            if (obj.has("shakeIntensity")) prefs[Keys.SHAKE_INTENSITY] = obj.optDouble("shakeIntensity", 0.5).toFloat().coerceIn(0f, 1f)
        }
        true
    }.getOrDefault(false)

    private inline fun <T> encodeJsonList(list: List<T>, toJson: (T) -> JSONObject): String =
        JSONArray().apply { list.forEach { put(toJson(it)) } }.toString()

    private inline fun <T> decodeJsonList(raw: String?, fromJson: (JSONObject) -> T?): List<T> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    fromJson(arr.getJSONObject(i))?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeProfiles(list: List<QuickPayProfile>): String = encodeJsonList(list) { p ->
        JSONObject().apply {
            put("id", p.id)
            put("upiId", p.upiId)
            put("name", p.name)
            put("note", p.note)
            put("defaultAmount", p.defaultAmount)
        }
    }

    private fun decodeProfiles(raw: String?): List<QuickPayProfile> = decodeJsonList(raw) { obj ->
        val upi = obj.optString("upiId")
        if (upi.isBlank()) {
            null
        } else {
            QuickPayProfile(
                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                upiId = upi,
                name = obj.optString("name"),
                note = obj.optString("note"),
                defaultAmount = obj.optString("defaultAmount"),
            )
        }
    }

    private fun encodeQuickChatContacts(list: List<QuickChatContact>): String = encodeJsonList(list) { c ->
        JSONObject().apply {
            put("id", c.id)
            put("name", c.name)
            put("handle", c.handle)
            put("app", c.app.key)
        }
    }

    private fun decodeQuickChatContacts(raw: String?): List<QuickChatContact> = decodeJsonList(raw) { obj ->
        val handle = obj.optString("handle")
        if (handle.isBlank()) {
            null
        } else {
            QuickChatContact(
                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                name = obj.optString("name"),
                handle = handle,
                app = QuickChatApp.fromKey(obj.optString("app")),
            )
        }
    }
}
