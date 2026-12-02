package com.balajitechlabs.quickdash.platform

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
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

    fun checkForPlayUpdate(activity: Activity, onUpdateAvailable: () -> Unit = {}) {
        val manager = AppUpdateManagerFactory.create(activity)
        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                manager.completeUpdate()
                return@addOnSuccessListener
            }
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                onUpdateAvailable()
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
