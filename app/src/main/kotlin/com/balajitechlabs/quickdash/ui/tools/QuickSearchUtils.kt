package com.balajitechlabs.quickdash.ui.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.abs

data class LaunchableApp(
    val label: String,
    val packageName: String,
)

fun loadLaunchableApps(context: Context): List<LaunchableApp> {
    val pm = context.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolved = runCatching {
        pm.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0))
    }.getOrElse {
        @Suppress("DEPRECATION")
        runCatching { pm.queryIntentActivities(query, 0) }.getOrDefault(emptyList())
    }
    return resolved
        .mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val label = info.loadLabel(pm).toString().trim()
            if (label.isBlank()) null else LaunchableApp(label = label, packageName = pkg)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

fun loadAppIconBitmap(context: Context, packageName: String): ImageBitmap? = runCatching {
    context.packageManager.getApplicationIcon(packageName)
        .toBitmap(width = 96, height = 96)
        .asImageBitmap()
}.getOrNull()

fun parseQuickPayAmount(raw: String): String? {
    val clean = raw.trim()
    val candidate = when {
        clean.startsWith("₹") -> clean.removePrefix("₹").trim()
        clean.startsWith("pay ", ignoreCase = true) -> clean.substring(4).trim()
        else -> return null
    }
    val value = candidate.toDoubleOrNull() ?: return null
    return if (value > 0.0) candidate else null
}

fun normalizeLikelyUrl(raw: String): String? {
    val clean = raw.trim()
    if (clean.contains(' ') || clean.length < 4) return null
    if (clean.startsWith("https://", ignoreCase = true) || clean.startsWith("http://", ignoreCase = true)) {
        return clean
    }
    val domainRegex = Regex("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$")
    return if (domainRegex.matches(clean)) "https://$clean" else null
}

fun launchPackage(context: Context, packageName: String): Boolean {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    } ?: return false
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

fun searchInApp(context: Context, packageName: String, rawQuery: String): Boolean {
    val q = rawQuery.trim()
    if (q.isEmpty()) return launchPackage(context, packageName)

    val encoded = Uri.encode(q)
    val searchUri = when {
        packageName.contains("youtube", ignoreCase = true) ||
            packageName.contains("newpipe", ignoreCase = true) ->
            Uri.parse("https://www.youtube.com/results?search_query=$encoded")
        packageName.contains("maps", ignoreCase = true) ->
            Uri.parse("geo:0,0?q=$encoded")
        packageName.contains("spotify", ignoreCase = true) ->
            Uri.parse("spotify:search:$encoded")
        packageName == "com.android.vending" || packageName.contains("fdroid", ignoreCase = true) ->
            Uri.parse("market://search?q=$encoded")
        else -> null
    }

    if (searchUri != null) {
        val targeted = Intent(Intent.ACTION_VIEW, searchUri).apply {
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(targeted); true }.getOrDefault(false)) {
            return true
        }
    }

    context.getSystemService(ClipboardManager::class.java)
        ?.setPrimaryClip(ClipData.newPlainText("QuickDash Search", q))
    return launchPackage(context, packageName)
}

fun evaluateQuickMath(raw: String): String? {
    val expr = raw.trim().removePrefix("=").replace(" ", "")
    if (expr.isEmpty() || expr.none { it in "+-*/%" } || expr.all { it.isDigit() || it == '.' }) {
        return null
    }
    if (expr.any { !it.isDigit() && it !in "+-*/%()." }) {
        return null
    }
    val value = runCatching { QuickMathParser(expr).parse() }.getOrNull() ?: return null
    if (value.isNaN() || value.isInfinite()) return null
    val asLong = value.toLong()
    return if (abs(value - asLong.toDouble()) < 1e-9) {
        asLong.toString()
    } else {
        String.format(java.util.Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
    }
}

private class QuickMathParser(private val input: String) {
    private var pos = -1
    private var ch = 0

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < input.length) error("Unexpected char")
        return x
    }

    private fun nextChar() {
        pos++
        ch = if (pos < input.length) input[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            when {
                eat('+'.code) -> x += parseTerm()
                eat('-'.code) -> x -= parseTerm()
                else -> return x
            }
        }
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            when {
                eat('*'.code) -> x *= parseFactor()
                eat('/'.code) -> {
                    val divisor = parseFactor()
                    if (divisor == 0.0) error("Divide by zero")
                    x /= divisor
                }
                eat('%'.code) -> {
                    val divisor = parseFactor()
                    if (divisor == 0.0) error("Divide by zero")
                    x %= divisor
                }
                else -> return x
            }
        }
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()
        val startPos = pos
        val x: Double = if (eat('('.code)) {
            val inner = parseExpression()
            if (!eat(')'.code)) error("Missing closing paren")
            inner
        } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
            while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
            input.substring(startPos, pos).toDouble()
        } else {
            error("Unexpected token")
        }
        return x
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    context.getSystemService(ClipboardManager::class.java)
        ?.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun parseShortenCommand(raw: String): String? {
    val clean = raw.trim()
    val candidate = when {
        clean.startsWith("shorten ", ignoreCase = true) -> clean.substring(8).trim()
        clean.startsWith("short ", ignoreCase = true) -> clean.substring(6).trim()
        clean.startsWith("s ", ignoreCase = true) -> clean.substring(2).trim()
        else -> return null
    }
    return normalizeLikelyUrl(candidate)
}

suspend fun shortenUrl(longUrl: String): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
        val normalized = normalizeLikelyUrl(longUrl) ?: longUrl.trim()
        val encoded = URLEncoder.encode(normalized, "UTF-8")
        val endpoint = URL("https://is.gd/create.php?format=simple&url=$encoded")
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("User-Agent", "QuickDash/Android")
        }
        try {
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use { it.readText() }?.trim().orEmpty()
            if (code !in 200..299 || !body.startsWith("http")) {
                error(body.ifBlank { "HTTP $code" })
            }
            body
        } finally {
            conn.disconnect()
        }
    }
}
