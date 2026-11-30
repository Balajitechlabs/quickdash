package com.balajitechlabs.quickdash.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Lightweight accessibility service used by QuickDash for gesture triggers and quick-overlay
 * awareness without reading screen content.
 */
class QuickDashAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit
}
