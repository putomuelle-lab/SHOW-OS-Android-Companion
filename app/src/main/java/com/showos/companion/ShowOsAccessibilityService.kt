package com.showos.companion

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.util.Log

/**
 * Initial, passive service. It deliberately does not inspect window content,
 * click, type, capture screens, or communicate over the network.
 */
class ShowOsAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "Accessibility service connected (passive prototype)")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally passive until the permission and action model is reviewed.
    }

    override fun onInterrupt() {
        Log.i(TAG, "Accessibility service interrupted")
    }

    companion object {
        private const val TAG = "ShowOSCompanion"
    }
}
