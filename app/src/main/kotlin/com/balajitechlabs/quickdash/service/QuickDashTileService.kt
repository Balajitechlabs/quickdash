package com.balajitechlabs.quickdash.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.overlay.FloatTriggerActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Quick Settings Tile in the phone's Control Centre ("Float") to open Floating Pills over any app.
 */
class QuickDashTileService : TileService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onTileAdded() {
        super.onTileAdded()
        serviceScope.launch {
            ThemeSettingsStore(applicationContext).setFloatTileAdded(true)
        }
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        serviceScope.launch {
            ThemeSettingsStore(applicationContext).setFloatTileAdded(false)
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        serviceScope.launch {
            ThemeSettingsStore(applicationContext).setFloatTileAdded(true)
        }
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            label = "Float"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, FloatTriggerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
