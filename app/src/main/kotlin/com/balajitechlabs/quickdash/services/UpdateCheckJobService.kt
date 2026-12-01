package com.balajitechlabs.quickdash.services

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.balajitechlabs.quickdash.data.AppUpdater
import com.balajitechlabs.quickdash.utils.UpdateNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class UpdateCheckJobService : JobService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        activeJob = serviceScope.launch {
            try {
                val includePre = AppUpdater.isPreReleaseEnabled(applicationContext)
                val result = AppUpdater.checkForUpdates(includePreReleases = includePre)
                if (result?.isUpdateAvailable == true &&
                    AppUpdater.shouldNotifyForVersion(applicationContext, result.versionName)
                ) {
                    AppUpdater.markVersionNotified(applicationContext, result.versionName)
                    UpdateNotificationHelper.showUpdateNotification(
                        applicationContext,
                        result.versionName,
                    )
                }
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        activeJob?.cancel()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val JOB_ID = 4102
        private const val CHECK_INTERVAL_MS = 4 * 60 * 60 * 1000L

        fun schedule(context: Context) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            if (scheduler.getPendingJob(JOB_ID) != null) return

            val component = ComponentName(context, UpdateCheckJobService::class.java)
            runCatching {
                val jobInfo = JobInfo.Builder(JOB_ID, component)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(CHECK_INTERVAL_MS)
                    .build()
                scheduler.schedule(jobInfo)
            }
        }
    }
}
