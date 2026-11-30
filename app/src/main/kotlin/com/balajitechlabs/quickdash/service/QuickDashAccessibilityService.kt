package com.balajitechlabs.quickdash.service

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController

/**
 * Lightweight accessibility service used by QuickDash for Volume key triggers
 * (Double-Press Volume or Volume Up + Down chord) without affecting single volume taps.
 */
class QuickDashAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var pendingSingleKeyCode: Int? = null
    private var isVolumeUpDown = false
    private var isVolumeDownDown = false
    private var chordTriggered = false

    private val singleTapRunnable = Runnable {
        val code = pendingSingleKeyCode ?: return@Runnable
        pendingSingleKeyCode = null
        adjustVolumeNormally(code)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyEvent(event)
        }

        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (code == KeyEvent.KEYCODE_VOLUME_UP) isVolumeUpDown = true
                if (code == KeyEvent.KEYCODE_VOLUME_DOWN) isVolumeDownDown = true

                // Volume Up + Volume Down chord
                if (isVolumeUpDown && isVolumeDownDown) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    chordTriggered = true
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                // Long-press repeat: pass through normal volume adjustment
                if (event.repeatCount > 0) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    adjustVolumeNormally(code)
                    return true
                }

                // Double-press Volume within 240ms
                if (pendingSingleKeyCode == code) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    QuickDashOverlayController.toggleFloatingPills(applicationContext)
                    return true
                }

                pendingSingleKeyCode = code
                handler.removeCallbacks(singleTapRunnable)
                handler.postDelayed(singleTapRunnable, DOUBLE_PRESS_WINDOW_MS)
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

    private fun adjustVolumeNormally(keyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        val direction = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            AudioManager.ADJUST_RAISE
        } else {
            AudioManager.ADJUST_LOWER
        }
        audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
    }

    companion object {
        private const val DOUBLE_PRESS_WINDOW_MS = 240L
    }
}
