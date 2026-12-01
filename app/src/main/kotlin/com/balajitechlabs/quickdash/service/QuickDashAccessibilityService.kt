package com.balajitechlabs.quickdash.service

import android.accessibilityservice.AccessibilityService
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.overlay.QuickDashOverlayController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * Lightweight accessibility service used by QuickDash for Volume Up / Volume Down
 * double-press and Shake triggers with configurable sensitivity and volume-UI mode.
 */
class QuickDashAccessibilityService : AccessibilityService(), SensorEventListener {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var lastKeyCode: Int? = null
    private var lastKeyDownTimeMs: Long = 0L
    private var pendingSingleKeyCode: Int? = null
    private var swallowNextUpForKey: Int? = null

    private var volumeUpDoublePressEnabled = false
    private var volumeDownDoublePressEnabled = false
    private var doublePressWindowMs = 320L
    private var keepNativeVolumeUi = true
    private var shakeEnabled = false
    private var shakeIntensity = 0.5f
    private var lastShakeTimeMs = 0L
    private var sensorRegistered = false

    private val singleTapRunnable = Runnable {
        val code = pendingSingleKeyCode ?: return@Runnable
        pendingSingleKeyCode = null
        adjustVolumeNormally(code)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            ThemeSettingsStore(applicationContext).prefsFlow.collect { prefs ->
                volumeUpDoublePressEnabled = prefs.volumeUpDoublePressEnabled
                volumeDownDoublePressEnabled = prefs.volumeDownDoublePressEnabled
                doublePressWindowMs = prefs.volumeDoublePressWindowMs.toLong().coerceIn(180L, 500L)
                keepNativeVolumeUi = prefs.volumeKeepNativeUi
                shakeEnabled = prefs.shakeTriggerEnabled
                shakeIntensity = prefs.shakeIntensity
                updateShakeListener()
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(singleTapRunnable)
        unregisterShakeListener()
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

        val now = SystemClock.uptimeMillis()
        return if (keepNativeVolumeUi) {
            handleNativeUiKeyEvent(event, code, now)
        } else {
            handleSilentKeyEvent(event, code)
        }
    }

    private fun handleNativeUiKeyEvent(event: KeyEvent, code: Int, now: Long): Boolean {
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount > 0 || (event.flags and KeyEvent.FLAG_CANCELED) != 0) {
                    lastKeyCode = null
                    lastKeyDownTimeMs = 0L
                    return false
                }
                if (lastKeyCode == code && now - lastKeyDownTimeMs in 1L..doublePressWindowMs) {
                    lastKeyCode = null
                    lastKeyDownTimeMs = 0L
                    swallowNextUpForKey = code
                    revertSingleVolumeStep(code)
                    runCatching { QuickDashOverlayController.toggleFloatingPills(applicationContext) }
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
        return false
    }

    private fun handleSilentKeyEvent(event: KeyEvent, code: Int): Boolean {
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount > 0 || (event.flags and KeyEvent.FLAG_CANCELED) != 0) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    adjustVolumeNormally(code)
                    return true
                }
                if (pendingSingleKeyCode == code) {
                    handler.removeCallbacks(singleTapRunnable)
                    pendingSingleKeyCode = null
                    runCatching { QuickDashOverlayController.toggleFloatingPills(applicationContext) }
                    return true
                }
                pendingSingleKeyCode = code
                handler.removeCallbacks(singleTapRunnable)
                handler.postDelayed(singleTapRunnable, doublePressWindowMs)
                return true
            }

            KeyEvent.ACTION_UP -> return true
        }
        return false
    }

    @Suppress("DEPRECATION")
    private fun adjustVolumeNormally(keyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        val direction = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            AudioManager.ADJUST_RAISE
        } else {
            AudioManager.ADJUST_LOWER
        }
        runCatching {
            audio.adjustVolume(direction, AudioManager.FLAG_SHOW_UI)
        }
    }

    @Suppress("DEPRECATION")
    private fun revertSingleVolumeStep(keyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        if (audio.mode == AudioManager.MODE_IN_CALL || audio.mode == AudioManager.MODE_IN_COMMUNICATION) {
            return
        }
        val opposite = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            AudioManager.ADJUST_LOWER
        } else {
            AudioManager.ADJUST_RAISE
        }
        runCatching {
            audio.adjustVolume(opposite, 0)
        }
    }

    private fun updateShakeListener() {
        if (shakeEnabled && !sensorRegistered) {
            val sm = getSystemService(SensorManager::class.java) ?: return
            val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
            sensorRegistered = sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
        } else if (!shakeEnabled && sensorRegistered) {
            unregisterShakeListener()
        }
    }

    private fun unregisterShakeListener() {
        if (!sensorRegistered) return
        val sm = getSystemService(SensorManager::class.java)
        sm?.unregisterListener(this)
        sensorRegistered = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!shakeEnabled || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val gx = event.values[0] / SensorManager.GRAVITY_EARTH
        val gy = event.values[1] / SensorManager.GRAVITY_EARTH
        val gz = event.values[2] / SensorManager.GRAVITY_EARTH
        val gForce = sqrt(gx * gx + gy * gy + gz * gz)
        val threshold = 1.35f + (shakeIntensity.coerceIn(0f, 1f) * 1.45f)
        if (gForce >= threshold) {
            val now = SystemClock.uptimeMillis()
            if (now - lastShakeTimeMs >= SHAKE_COOLDOWN_MS) {
                lastShakeTimeMs = now
                runCatching { QuickDashOverlayController.toggleFloatingPills(applicationContext) }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val SHAKE_COOLDOWN_MS = 950L
    }
}
