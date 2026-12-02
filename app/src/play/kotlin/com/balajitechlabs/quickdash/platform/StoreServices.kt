package com.balajitechlabs.quickdash.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Play Store flavor implementation using Google Play In-App Updates and In-App Review.
 * Zero GitHub APK self-updating or REQUEST_INSTALL_PACKAGES is used in Play builds.
 */
object StoreServices {
    const val isPlayStoreBuild: Boolean = true
    private const val PLAY_UPDATE_REQUEST_CODE = 6001
    private const val PLAY_STORE_MARKET_URI = "market://details?id=com.balajitechlabs.quickdash"
    private const val PLAY_STORE_WEB_URI = "https://play.google.com/store/apps/details?id=com.balajitechlabs.quickdash"

    private const val PREFS_NAME = "quickdash_play_prefs"
    private const val KEY_LAUNCH_COUNT = "launch_count"
    private const val KEY_LAST_REVIEW_PROMPT_MS = "last_review_prompt_ms"
    private const val MIN_LAUNCHES_FOR_REVIEW = 5
    private const val REVIEW_COOLDOWN_MS = 30L * 24 * 60 * 60 * 1000 // 30 days

    private var activeManager: AppUpdateManager? = null
    private var installListener: InstallStateUpdatedListener? = null

    fun checkForPlayUpdate(
        activity: Activity,
        onUpdateAvailable: (Boolean) -> Unit = {},
    ) {
        val manager = AppUpdateManagerFactory.create(activity)
        activeManager = manager

        installListener?.let { manager.unregisterListener(it) }
        val listener = InstallStateUpdatedListener { state ->
            if (state.installStatus() == InstallStatus.DOWNLOADED) {
                manager.completeUpdate()
            }
        }
        installListener = listener
        manager.registerListener(listener)

        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                manager.completeUpdate()
                return@addOnSuccessListener
            }
            val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            onUpdateAvailable(available)
            if (available) {
                runCatching {
                    manager.startUpdateFlowForResult(
                        info,
                        activity,
                        AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                        PLAY_UPDATE_REQUEST_CODE,
                    )
                }
            }
        }
    }

    fun resumePendingPlayUpdateIfDownloaded(activity: Activity) {
        val manager = AppUpdateManagerFactory.create(activity)
        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                manager.completeUpdate()
            }
        }
    }

    fun unregisterUpdateListener() {
        val manager = activeManager ?: return
        installListener?.let { manager.unregisterListener(it) }
        installListener = null
    }

    fun openStoreUpdate(activity: Activity) {
        val manager = AppUpdateManagerFactory.create(activity)
        manager.appUpdateInfo
            .addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    manager.completeUpdate()
                } else if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                ) {
                    runCatching {
                        manager.startUpdateFlowForResult(
                            info,
                            activity,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                            PLAY_UPDATE_REQUEST_CODE,
                        )
                    }.onFailure {
                        openPlayStoreListing(activity)
                    }
                } else {
                    openPlayStoreListing(activity)
                }
            }
            .addOnFailureListener {
                openPlayStoreListing(activity)
            }
    }

    /**
     * Prompts Google Play In-App Review at a natural milestone (5+ launches, max once per 30 days).
     */
    fun maybePromptInAppReview(activity: Activity) {
        val prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val launches = prefs.getInt(KEY_LAUNCH_COUNT, 0) + 1
        val lastPrompt = prefs.getLong(KEY_LAST_REVIEW_PROMPT_MS, 0L)
        val now = System.currentTimeMillis()

        prefs.edit().putInt(KEY_LAUNCH_COUNT, launches).apply()

        if (launches >= MIN_LAUNCHES_FOR_REVIEW && (now - lastPrompt) >= REVIEW_COOLDOWN_MS) {
            prefs.edit().putLong(KEY_LAST_REVIEW_PROMPT_MS, now).apply()
            requestInAppReview(activity, openStoreFallback = false)
        }
    }

    fun requestInAppReview(activity: Activity, openStoreFallback: Boolean = false) {
        val reviewManager = ReviewManagerFactory.create(activity)
        reviewManager.requestReviewFlow()
            .addOnSuccessListener { reviewInfo ->
                reviewManager.launchReviewFlow(activity, reviewInfo)
                    .addOnFailureListener {
                        if (openStoreFallback) openPlayStoreListing(activity)
                    }
            }
            .addOnFailureListener {
                if (openStoreFallback) openPlayStoreListing(activity)
            }
    }

    private fun openPlayStoreListing(activity: Activity) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_STORE_MARKET_URI)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
        }
        runCatching { activity.startActivity(marketIntent) }
            .onFailure {
                runCatching {
                    activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_STORE_WEB_URI)))
                }
            }
    }
}
