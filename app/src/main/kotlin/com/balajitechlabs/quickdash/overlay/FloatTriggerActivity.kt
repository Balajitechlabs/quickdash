package com.balajitechlabs.quickdash.overlay

import android.app.Activity
import android.os.Bundle

/**
 * Invisible trampoline activity used by the Control Centre "Float" tile
 * so Android collapses Control Centre cleanly before showing the overlay.
 */
class FloatTriggerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        QuickDashOverlayController.showFloatingPills(applicationContext)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
