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
 * Lightweight accessibility service used by QuickDash for Volume key triggers
 * (Double-Press Volume or Volume Up + Down chord) without affecting system volume on triggers.
 */
class QuickDashAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastKeyCode: Int? = null
    private var lastKeyDownTimeMs: Long = 0L
    private var isVolumeUpDown = false
    private var isVolumeDownDown = false
    private var swallowNextUpForKey: Int? = null
    private var doublePressEnabled = false
    private var chordEnabled = false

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

        val now = event.eventTime
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (code == KeyEvent.KEYCODE_VOLUME_UP) isVolumeUpDown = true
                if (code == KeyEvent.KEYCODE_VOLUME_DOWN) isVolumeDownDown = true

                // Ignore auto-repeat events so holding volume up/down works natively
                if (event.repeatCount > 0) {
                    lastKeyCode = null
                    return false
                }

                // Both Volume Keys chord (held together or pressed within CHORD_WINDOW_MS)
                val isChord = chordEnabled && (
                    (isVolumeUpDown && isVolumeDownDown) ||
                        (lastKeyCode != null && lastKeyCode != code && now - lastKeyDownTimeMs <= CHORD_WINDOW_MS)
                    )
                if (isChord) {
                    val firstCode = lastKeyCode ?: if (code == KeyEvent.KEYCODE_VOLUME_UP) KeyEvent.KEYCODE_VOLUME_DOWN else KeyEvent.KEYCODE_VOLUME_UP
                    lastKeyCode = null
                    lastKeyDownTimeMs = 0L
                    swallowNextUpForKey = code
                    revertSingleVolumeStep(firstCode)
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                // Double-Press Volume within DOUBLE_PRESS_WINDOW_MS
                if (doublePressEnabled && lastKeyCode == code && now - lastKeyDownTimeMs <= DOUBLE_PRESS_WINDOW_MS) {
                    lastKeyCode = null
                    lastKeyDownTimeMs = 0L
                    swallowNextUpForKey = code
                    revertSingleVolumeStep(code)
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                // First press: let system handle volume & HUD natively
                lastKeyCode = code
                lastKeyDownTimeMs = now
                return false
            }

            KeyEvent.ACTION_UP -> {
                if (code == KeyEvent.KEYCODE_VOLUME_UP) isVolumeUpDown = false
                if (code == KeyEvent.KEYCODE_VOLUME_DOWN) isVolumeDownDown = false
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
    private fun revertSingleVolumeStep(firstKeyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        val opposite = if (firstKeyCode == KeyEvent.KEYCODE_VOLUME_UP) {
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
        private const val CHORD_WINDOW_MS = 200L
    }
}
