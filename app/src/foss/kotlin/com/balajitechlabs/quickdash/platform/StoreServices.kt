package com.balajitechlabs.quickdash.platform

import android.app.Activity
import android.content.Intent
import android.net.Uri

/**
 * FOSS flavor implementation. Keeps GitHub self-updater and 4-permission behavior intact
 * with zero proprietary Google Play Services dependencies.
 */
object StoreServices {
    const val isPlayStoreBuild: Boolean = false
    private const val GITHUB_REPO_URI = "https://github.com/Balajitechlabs/quickdash"

    fun checkForPlayUpdate(
        activity: Activity,
        onUpdateAvailable: (Boolean) -> Unit = {},
    ) = Unit

    fun resumePendingPlayUpdateIfDownloaded(activity: Activity) = Unit

    fun unregisterUpdateListener() = Unit

    fun openStoreUpdate(activity: Activity) = Unit

    fun maybePromptInAppReview(activity: Activity) = Unit

    fun requestInAppReview(activity: Activity, openStoreFallback: Boolean = false) {
        if (openStoreFallback) {
            runCatching {
                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO_URI)))
            }
        }
    }
}
