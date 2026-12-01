package com.balajitechlabs.quickdash.service

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.util.Log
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
 * Lightweight accessibility service used by QuickDash for Volume key triggers
 * (Double-Press Volume or Volume Up + Down chord) without showing volume UI on triggers.
 */
class QuickDashAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var pendingSingleKeyCode: Int? = null
    private var isVolumeUpDown = false
    private var isVolumeDownDown = false
    private var chordTriggered = false
    private var doublePressEnabled = false
    private var chordEnabled = false

    private val singleTapRunnable = Runnable {
        val code = pendingSingleKeyCode ?: return@Runnable
        pendingSingleKeyCode = null
        adjustVolumeNormally(code)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            ThemeSettingsStore(applicationContext).prefsFlow.collect { prefs ->
                doublePressEnabled = prefs.volumeDoublePressEnabled
                chordEnabled = prefs.volumeChordEnabled
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(singleTapRunnable)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyEvent(event)
        }
        if (!doublePressEnabled && !chordEnabled) {
            return super.onKeyEvent(event)
        }

        Log.d("QuickDashVol", "key=$code action=${event.action} repeat=${event.repeatCount} up=$isVolumeUpDown down=$isVolumeDownDown")

        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (code == KeyEvent.KEYCODE_VOLUME_UP) isVolumeUpDown = true
                if (code == KeyEvent.KEYCODE_VOLUME_DOWN) isVolumeDownDown = true

                // Both Volume Keys chord (held together or pressed within window)
                val isChord = chordEnabled && (
                    (isVolumeUpDown && isVolumeDownDown) ||
                        (pendingSingleKeyCode != null && pendingSingleKeyCode != code)
                    )
                if (isChord) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    chordTriggered = true
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                // Long-press repeat: adjust volume normally
                if (event.repeatCount > 0) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    adjustVolumeNormally(code)
                    return true
                }

                // Double-Press Volume within window: cancel pending volume step, no UI shown
                if (doublePressEnabled && pendingSingleKeyCode == code) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                pendingSingleKeyCode = code
                handler.removeCallbacks(singleTapRunnable)
                val delayMs = if (doublePressEnabled) DOUBLE_PRESS_WINDOW_MS else CHORD_WINDOW_MS
                handler.postDelayed(singleTapRunnable, delayMs)
                return true
            }

            KeyEvent.ACTION_UP -> {
                if (code == KeyEvent.KEYCODE_VOLUME_UP) isVolumeUpDown = false
                if (code == KeyEvent.KEYCODE_VOLUME_DOWN) isVolumeDownDown = false
                if (!isVolumeUpDown && !isVolumeDownDown) {
                    chordTriggered = false
                }
                return true
            }
        }
        return super.onKeyEvent(event)
    }

    @Suppress("DEPRECATION")
    private fun adjustVolumeNormally(keyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        val direction = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            AudioManager.ADJUST_RAISE
        } else {
            AudioManager.ADJUST_LOWER
        }
        audio.adjustVolume(direction, AudioManager.FLAG_SHOW_UI)
    }

    companion object {
        private const val DOUBLE_PRESS_WINDOW_MS = 260L
        private const val CHORD_WINDOW_MS = 180L
    }
}
