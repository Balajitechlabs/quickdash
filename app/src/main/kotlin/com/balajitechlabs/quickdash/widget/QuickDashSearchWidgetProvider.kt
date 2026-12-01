package com.balajitechlabs.quickdash.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.overlay.FloatTriggerActivity
import com.balajitechlabs.quickdash.ui.tools.QrScannerActivity

class QuickDashSearchWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { widgetId ->
            val searchIntent = Intent(context, FloatTriggerActivity::class.java).apply {
                putExtra(FloatTriggerActivity.EXTRA_OPEN_SEARCH, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val searchPending = PendingIntent.getActivity(
                context,
                widgetId,
                searchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val scanIntent = Intent(context, QrScannerActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val scanPending = PendingIntent.getActivity(
                context,
                widgetId + 10000,
                scanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val views = RemoteViews(context.packageName, R.layout.widget_quickdash_search).apply {
                setOnClickPendingIntent(R.id.widget_search_root, searchPending)
                setOnClickPendingIntent(R.id.widget_scan_qr_btn, scanPending)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
