package com.balajitechlabs.quickdash.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.balajitechlabs.quickdash.BuildConfig
import com.balajitechlabs.quickdash.utils.UpdateNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val versionName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val releaseUrl: String,
    val isPreRelease: Boolean,
    val isUpdateAvailable: Boolean,
    val isDevBuild: Boolean = false,
)

object AppUpdater {
    private const val PREFS_NAME = "quickdash_updates"
    private const val KEY_PRE_RELEASE = "include_pre_releases"
    private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_version"
    private const val REPO_OWNER = "Balajitechlabs"
    private const val REPO_NAME = "quickdash"

    fun isPreReleaseEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PRE_RELEASE, false)

    fun setPreReleaseEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PRE_RELEASE, enabled)
            .apply()
    }

    fun shouldNotifyForVersion(context: Context, versionName: String): Boolean {
        val last = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_NOTIFIED_VERSION, "")
            .orEmpty()
        return last != versionName
    }

    fun markVersionNotified(context: Context, versionName: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_NOTIFIED_VERSION, versionName)
            .apply()
    }

    suspend fun checkForUpdates(
        includePreReleases: Boolean,
        currentVersion: String = BuildConfig.VERSION_NAME,
    ): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val endpoint = if (includePreReleases) {
                "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=10"
            } else {
                "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
            }
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "QuickDash-Android")
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }

            val rawBody = connection.inputStream.bufferedReader().use { it.readText() }
            val releaseObj: JSONObject = if (includePreReleases) {
                val arr = JSONArray(rawBody)
                if (arr.length() == 0) return@withContext null
                (0 until arr.length())
                    .map { arr.getJSONObject(it) }
                    .filterNot { it.optBoolean("draft", false) }
                    .maxWithOrNull { a, b ->
                        compareVersions(
                            cleanVersion(a.optString("tag_name")),
                            cleanVersion(b.optString("tag_name")),
                        )
                    } ?: return@withContext null
            } else {
                JSONObject(rawBody)
            }

            val rawTag = releaseObj.optString("tag_name").ifBlank { releaseObj.optString("name") }
            val latestVersion = cleanVersion(rawTag)
            if (latestVersion.isBlank()) return@withContext null

            val releaseNotes = releaseObj.optString("body").orEmpty()
            val releaseUrl = releaseObj.optString("html_url")
                .ifBlank { "https://github.com/$REPO_OWNER/$REPO_NAME/releases" }
            val isPreRelease = releaseObj.optBoolean("prerelease", false)
            val assets = releaseObj.optJSONArray("assets")
            val downloadUrl = pickBestApkUrl(assets)
            val cmp = compareVersions(latestVersion, cleanVersion(currentVersion))
            val hasUpdate = cmp > 0
            val isDevBuild = cmp < 0

            UpdateInfo(
                versionName = latestVersion,
                releaseNotes = releaseNotes,
                downloadUrl = downloadUrl,
                releaseUrl = releaseUrl,
                isPreRelease = isPreRelease,
                isUpdateAvailable = hasUpdate,
                isDevBuild = isDevBuild,
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        downloadUrl: String,
        versionName: String,
        onProgress: (Int) -> Unit,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { it.delete() }
            val apkFile = File(updatesDir, "QuickDash-$versionName.apk")

            val connection = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "QuickDash-Android")
            }

            if (connection.responseCode !in 200..299) {
                error("HTTP ${connection.responseCode}")
            }

            val totalBytes = connection.contentLengthLong.coerceAtLeast(-1L)
            var downloaded = 0L
            var lastReported = -1

            connection.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastReported) {
                                lastReported = pct
                                withContext(Dispatchers.Main) {
                                    onProgress(pct)
                                }
                                UpdateNotificationHelper.showDownloadProgressNotification(
                                    context,
                                    versionName,
                                    pct,
                                )
                            }
                        }
                    }
                    output.flush()
                }
            }

            UpdateNotificationHelper.cancelNotification(context)

            withContext(Dispatchers.Main) {
                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile,
                )
                @Suppress("DEPRECATION")
                val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                    data = apkUri
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(installIntent)
            }
        }.onFailure {
            UpdateNotificationHelper.cancelNotification(context)
        }
    }

    private fun pickBestApkUrl(assets: JSONArray?): String {
        if (assets == null || assets.length() == 0) return ""
        val apkAssets = (0 until assets.length())
            .map { assets.getJSONObject(it) }
            .filter { it.optString("name").endsWith(".apk", ignoreCase = true) }

        if (apkAssets.isEmpty()) return ""
        val flavor = BuildConfig.FLAVOR.lowercase()
        val flavorMatch = apkAssets.firstOrNull {
            it.optString("name").lowercase().contains(flavor)
        }
        return (flavorMatch ?: apkAssets.first()).optString("browser_download_url")
    }

    private fun cleanVersion(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .trim()
    }

    private fun compareVersions(a: String, b: String): Int {
        val partsA = a.split(".").map { it.toIntOrNull() ?: 0 }
        val partsB = b.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
