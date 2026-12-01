package com.balajitechlabs.quickdash.service

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Lightweight accessibility service used by QuickDash for Volume Up / Volume Down
 * double-press triggers while keeping single-press native volume & HUD intact.
 */
class QuickDashAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastKeyCode: Int? = null
    private var lastKeyDownTimeMs: Long = 0L
    private var swallowNextUpForKey: Int? = null
    private var volumeUpDoublePressEnabled = false
    private var volumeDownDoublePressEnabled = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            ThemeSettingsStore(applicationContext).prefsFlow.collect { prefs ->
                volumeUpDoublePressEnabled = prefs.volumeUpDoublePressEnabled
                volumeDownDoublePressEnabled = prefs.volumeDownDoublePressEnabled
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        val isWatched = when (code) {
            KeyEvent.KEYCODE_VOLUME_UP -> volumeUpDoublePressEnabled
            KeyEvent.KEYCODE_VOLUME_DOWN -> volumeDownDoublePressEnabled
            else -> false
        }
        if (!isWatched) {
            return super.onKeyEvent(event)
        }

        val now = event.eventTime
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount > 0) {
                    lastKeyCode = null
                    return false
                }

                if (lastKeyCode == code && now - lastKeyDownTimeMs <= DOUBLE_PRESS_WINDOW_MS) {
                    lastKeyCode = null
                    lastKeyDownTimeMs = 0L
                    swallowNextUpForKey = code
                    revertSingleVolumeStep(code)
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                lastKeyCode = code
                lastKeyDownTimeMs = now
                return false
            }

            KeyEvent.ACTION_UP -> {
                if (swallowNextUpForKey == code) {
                    swallowNextUpForKey = null
                    return true
                }
                return false
            }
        }
        return super.onKeyEvent(event)
    }

    @Suppress("DEPRECATION")
    private fun revertSingleVolumeStep(keyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        val opposite = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            AudioManager.ADJUST_LOWER
        } else {
            AudioManager.ADJUST_RAISE
        }
        runCatching {
            audio.adjustVolume(opposite, 0)
        }
    }

    companion object {
        private const val DOUBLE_PRESS_WINDOW_MS = 320L
    }
}
