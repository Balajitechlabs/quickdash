package com.balajitechlabs.quickdash.data

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

data class AppLanguageOption(
    val tag: String,
    val nativeName: String,
    val englishName: String,
)

object AppLanguageManager {
    private const val PREFS_NAME = "quickdash_locale"
    private const val KEY_LANGUAGE_TAG = "app_language_tag"

    val supportedLanguages: List<AppLanguageOption> = listOf(
        AppLanguageOption("", "System Default", "Follow device language"),
        AppLanguageOption("en", "English", "English"),
        AppLanguageOption("ru", "Русский", "Russian"),
        AppLanguageOption("hi", "हिन्दी", "Hindi"),
        AppLanguageOption("ta", "தமிழ்", "Tamil"),
        AppLanguageOption("es", "Español", "Spanish"),
        AppLanguageOption("fr", "Français", "French"),
        AppLanguageOption("de", "Deutsch", "German"),
        AppLanguageOption("pt", "Português", "Portuguese"),
        AppLanguageOption("ja", "日本語", "Japanese"),
        AppLanguageOption("zh-CN", "简体中文", "Chinese (Simplified)"),
    )

    fun getCurrentLanguageTag(context: Context): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
            val tag = locales?.toLanguageTags().orEmpty()
            return normalizeTag(tag)
        }
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE_TAG, "")
            .orEmpty()
        return normalizeTag(saved)
    }

    fun getCurrentLanguageLabel(context: Context, systemDefaultLabel: String): String {
        val tag = getCurrentLanguageTag(context)
        if (tag.isEmpty()) return systemDefaultLabel
        return supportedLanguages.firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.nativeName
            ?: tag
    }

    fun setAppLanguage(context: Context, tag: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = if (tag.isEmpty()) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(tag)
            }
            return
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE_TAG, tag)
            .apply()

        (context as? Activity)?.recreate()
    }

    fun wrapContext(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return base
        }
        val tag = base.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE_TAG, "")
            .orEmpty()
        if (tag.isEmpty()) return base

        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    private fun normalizeTag(raw: String): String {
        val first = raw.split(",").firstOrNull()?.trim().orEmpty()
        if (first.isEmpty()) return ""
        val match = supportedLanguages.firstOrNull {
            it.tag.isNotEmpty() && first.equals(it.tag, ignoreCase = true)
        } ?: supportedLanguages.firstOrNull {
            it.tag.isNotEmpty() && first.startsWith(it.tag.substringBefore("-"), ignoreCase = true)
        }
        return match?.tag ?: first
    }
}
