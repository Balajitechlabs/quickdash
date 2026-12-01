package com.balajitechlabs.quickdash.ui.tools

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.balajitechlabs.quickdash.data.QuickChatApp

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

fun buildQuickChatUri(
    app: QuickChatApp,
    handle: String,
    defaultCountryCode: String,
    message: String = "",
): Uri? {
    val clean = handle.trim()
    if (clean.isBlank()) return null

    return when (app) {
        QuickChatApp.WHATSAPP -> {
            val digits = normalizeQuickChatDigits(clean, defaultCountryCode)
            if (digits.isEmpty()) return null
            val builder = Uri.parse("https://wa.me/$digits").buildUpon()
            if (message.isNotBlank()) {
                builder.appendQueryParameter("text", message.trim())
            }
            builder.build()
        }

        QuickChatApp.TELEGRAM -> {
            val isUsername = clean.startsWith("@") || clean.any { it.isLetter() }
            if (isUsername) {
                val username = clean.removePrefix("@").trim()
                if (username.isEmpty()) return null
                val builder = Uri.parse("https://t.me/$username").buildUpon()
                if (message.isNotBlank()) {
                    builder.appendQueryParameter("text", message.trim())
                }
                builder.build()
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

        QuickChatApp.MESSENGER -> {
            val username = clean.removePrefix("@").trim()
            if (username.isEmpty()) return null
            Uri.parse("https://m.me/$username")
        }
    }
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

fun isQuickChatAppInstalled(context: Context, app: QuickChatApp): Boolean =
    findInstalledPackage(context, app) != null

fun openQuickChat(
    context: Context,
    app: QuickChatApp,
    handle: String,
    defaultCountryCode: String,
    message: String = "",
): Boolean {
    val installedPkg = findInstalledPackage(context, app)
    if (installedPkg == null) {
        Toast.makeText(
            context,
            context.getString(com.balajitechlabs.quickdash.R.string.quick_chat_not_installed, app.label),
            Toast.LENGTH_SHORT,
        ).show()
        return false
    }

    val uri = buildQuickChatUri(app, handle, defaultCountryCode, message)
    if (uri == null) {
        Toast.makeText(context, "Enter a valid number or username", Toast.LENGTH_SHORT).show()
        return false
    }

    val targeted = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage(installedPkg)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching {
        context.startActivity(targeted)
        true
    }.getOrElse {
        Toast.makeText(context, "Could not open ${app.label}", Toast.LENGTH_SHORT).show()
        false
    }
}
