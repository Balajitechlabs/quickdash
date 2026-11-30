package com.balajitechlabs.quickdash.overlay

import android.app.Activity
import android.os.Bundle

/**
 * Invisible isolated trampoline activity (empty taskAffinity + singleInstance) used by the
 * Control Centre "Float" tile so Control Centre collapses without bringing MainActivity to front.
 */
class FloatTriggerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        QuickDashOverlayController.showFloatingPills(this)
        finishAndRemoveTask()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
