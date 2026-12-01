package com.balajitechlabs.quickdash.ui.tools

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickChatApp

private val TELEGRAM_USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{3,32}$")

private fun sanitizeUsername(raw: String): String =
    raw.trim().removePrefix("@").filter { it.isLetterOrDigit() || it == '_' }.take(32)

private fun sanitizeMessage(raw: String): String =
    raw.trim().replace("\u0000", "").take(500)

fun normalizeQuickChatDigits(raw: String, defaultCountryCode: String): String {
    val trimmed = raw.trim()
    val hasPlus = trimmed.startsWith("+")
    val digitsOnly = trimmed.filter { it.isDigit() }
    if (digitsOnly.isEmpty()) return ""
    if (hasPlus) return digitsOnly

    val ccDigits = defaultCountryCode.filter { it.isDigit() }
    val withoutLeadingZero = digitsOnly.trimStart('0')
    return if (withoutLeadingZero.length == 10 && ccDigits.isNotEmpty()) {
        "$ccDigits$withoutLeadingZero"
    } else {
        withoutLeadingZero.ifEmpty { digitsOnly }
    }
}

private fun buildSchemeIntent(
    app: QuickChatApp,
    handle: String,
    defaultCountryCode: String,
    message: String,
): Intent? {
    val clean = handle.trim()
    if (clean.isBlank()) return null
    val safeMessage = sanitizeMessage(message)

    return when (app) {
        QuickChatApp.WHATSAPP -> {
            val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
            if (digits.length < 7) return null
            val builder = Uri.parse("whatsapp://send").buildUpon()
                .appendQueryParameter("phone", digits)
            if (safeMessage.isNotEmpty()) {
                builder.appendQueryParameter("text", safeMessage)
            }
            Intent(Intent.ACTION_VIEW, builder.build())
        }

        QuickChatApp.TELEGRAM -> {
            val isUsername = clean.startsWith("@") || clean.any { it.isLetter() }
            val builder = Uri.parse("tg://resolve").buildUpon()
            if (isUsername) {
                val username = sanitizeUsername(clean)
                if (!TELEGRAM_USERNAME_REGEX.matches(username)) return null
                builder.appendQueryParameter("domain", username)
            } else {
                val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
                if (digits.length < 7) return null
                builder.appendQueryParameter("phone", "+$digits")
            }
            if (safeMessage.isNotEmpty()) {
                builder.appendQueryParameter("text", safeMessage)
            }
            Intent(Intent.ACTION_VIEW, builder.build())
        }

        QuickChatApp.SIGNAL -> {
            val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
            if (digits.length < 7) return null
            Intent(Intent.ACTION_VIEW, Uri.parse("sgnl://signal.me/#p/+$digits"))
        }

        QuickChatApp.MESSAGES -> {
            val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
            if (digits.length < 3) return null
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:+$digits")).apply {
                if (safeMessage.isNotEmpty()) {
                    putExtra("sms_body", safeMessage)
                }
            }
        }
    }
}

private fun buildWebFallbackUri(
    app: QuickChatApp,
    handle: String,
    defaultCountryCode: String,
    message: String,
): Uri? {
    val clean = handle.trim()
    if (clean.isBlank()) return null

    return when (app) {
        QuickChatApp.WHATSAPP -> {
            val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
            if (digits.isEmpty()) return null
            val builder = Uri.parse("https://wa.me/$digits").buildUpon()
            if (message.isNotBlank()) builder.appendQueryParameter("text", message.trim())
            builder.build()
        }
        QuickChatApp.TELEGRAM -> {
            val isUsername = clean.startsWith("@") || clean.any { it.isLetter() }
            if (isUsername) {
                val username = clean.removePrefix("@").trim()
                if (username.isEmpty()) return null
                Uri.parse("https://t.me/$username")
            } else {
                val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
                if (digits.isEmpty()) return null
                Uri.parse("https://t.me/+$digits")
            }
        }
        QuickChatApp.SIGNAL -> {
            val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
            if (digits.isEmpty()) return null
            Uri.parse("https://signal.me/#p/+$digits")
        }
        QuickChatApp.MESSAGES -> null
    }
}

private fun canResolveIntent(context: Context, intent: Intent): Boolean {
    val pm = context.packageManager
    val resolved = runCatching {
        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
    }.getOrElse {
        @Suppress("DEPRECATION")
        runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
    }
    return resolved.isNotEmpty()
}

fun findInstalledPackage(context: Context, app: QuickChatApp): String? {
    val pm = context.packageManager
    return app.packageNames.firstOrNull { pkg ->
        runCatching {
            pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
            true
        }.getOrElse {
            @Suppress("DEPRECATION")
            runCatching { pm.getPackageInfo(pkg, 0); true }.getOrDefault(false)
        }
    }
}

fun isQuickChatAppInstalled(context: Context, app: QuickChatApp): Boolean {
    val probeIntent = when (app) {
        QuickChatApp.WHATSAPP -> Intent(Intent.ACTION_VIEW, Uri.parse("whatsapp://send?phone=0"))
        QuickChatApp.TELEGRAM -> Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=telegram"))
        QuickChatApp.SIGNAL -> Intent(Intent.ACTION_VIEW, Uri.parse("sgnl://signal.me/#p/+0"))
        QuickChatApp.MESSAGES -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
    }
    return canResolveIntent(context, probeIntent) || findInstalledPackage(context, app) != null
}

fun openQuickChat(
    context: Context,
    app: QuickChatApp,
    handle: String,
    defaultCountryCode: String,
    message: String = "",
): Boolean {
    if (!isQuickChatAppInstalled(context, app)) {
        Toast.makeText(
            context,
            context.getString(R.string.quick_chat_not_installed, app.label),
            Toast.LENGTH_SHORT,
        ).show()
        return false
    }

    val schemeIntent = buildSchemeIntent(app, handle, defaultCountryCode, message)
    if (schemeIntent == null) {
        Toast.makeText(context, context.getString(R.string.quick_chat_enter_handle), Toast.LENGTH_SHORT).show()
        return false
    }

    // Prefer custom scheme without setPackage so cloned / dual apps and forks appear in system chooser
    if (canResolveIntent(context, schemeIntent)) {
        schemeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(schemeIntent); true }.getOrDefault(false)) {
            return true
        }
    }

    val fallbackUri = buildWebFallbackUri(app, handle, defaultCountryCode, message)
    val installedPkg = findInstalledPackage(context, app)
    if (fallbackUri != null && installedPkg != null) {
        val targeted = Intent(Intent.ACTION_VIEW, fallbackUri).apply {
            setPackage(installedPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(targeted); true }.getOrDefault(false)) {
            return true
        }
    }

    Toast.makeText(context, "Could not open ${app.label}", Toast.LENGTH_SHORT).show()
    return false
}
