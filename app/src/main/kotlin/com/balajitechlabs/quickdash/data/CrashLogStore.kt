package com.balajitechlabs.quickdash.data

import android.content.Context
import android.os.Build
import android.util.Log
import com.balajitechlabs.quickdash.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrashLogEntry(
    val id: String,
    val timestampMs: Long,
    val summary: String,
    val stackTrace: String,
) {
    fun formattedTime(): String =
        SimpleDateFormat("MMM d, HH:mm:ss", Locale.getDefault()).format(Date(timestampMs))
}

object CrashLogStore {
    private const val FILE_NAME = "crash_logs.json"
    private const val MAX_LOGS = 10
    private const val MAX_TRACE_CHARS = 5500

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        installed = true
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                recordCrash(appContext, thread.name, throwable)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun getLogs(context: Context): List<CrashLogEntry> =
        runCatching {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return emptyList()
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                CrashLogEntry(
                    id = obj.optString("id"),
                    timestampMs = obj.optLong("timestampMs"),
                    summary = obj.optString("summary"),
                    stackTrace = obj.optString("stackTrace"),
                )
            }
        }.getOrDefault(emptyList())

    fun clearLogs(context: Context) {
        runCatching {
            File(context.filesDir, FILE_NAME).delete()
        }
    }

    private fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
        val now = System.currentTimeMillis()
        val rawTrace = Log.getStackTraceString(throwable).take(MAX_TRACE_CHARS)
        val summary = "${throwable::class.java.simpleName}: ${throwable.message ?: "Unknown error"}"
            .take(140)

        val header = buildString {
            appendLine("QuickDash v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) [${BuildConfig.FLAVOR}]")
            appendLine("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Thread: $threadName")
            appendLine()
            append(rawTrace)
        }

        val existing = getLogs(context).toMutableList()
        existing.add(
            0,
            CrashLogEntry(
                id = "$now",
                timestampMs = now,
                summary = summary,
                stackTrace = header,
            ),
        )
        val trimmed = existing.take(MAX_LOGS)
        val out = JSONArray()
        trimmed.forEach { entry ->
            out.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("timestampMs", entry.timestampMs)
                    put("summary", entry.summary)
                    put("stackTrace", entry.stackTrace)
                },
            )
        }
        File(context.filesDir, FILE_NAME).writeText(out.toString())
    }
}
