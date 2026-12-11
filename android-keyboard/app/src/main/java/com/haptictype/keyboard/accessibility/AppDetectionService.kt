package com.haptictype.keyboard.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.haptictype.keyboard.core.HapticEngine
import com.haptictype.keyboard.core.PatternManager

/**
 * Accessibility service that detects foreground app changes
 * and triggers app-identity vibration patterns.
 */
class AppDetectionService : AccessibilityService() {
    
    private lateinit var hapticEngine: HapticEngine
    private lateinit var patternManager: PatternManager
    private var lastPackageName: String? = null
    
    companion object {
        private const val TAG = "AppDetectionService"
        const val ACTION_APP_CHANGED = "com.haptictype.keyboard.APP_CHANGED"
        const val EXTRA_PACKAGE_NAME = "package_name"
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility service connected")
        
        hapticEngine = HapticEngine(this)
        patternManager = PatternManager(this)
        
        // Load patterns
        patternManager.loadPattern("code_a_morse.json").onSuccess {
            Log.d(TAG, "Patterns loaded successfully")
        }.onFailure {
            Log.e(TAG, "Failed to load patterns: ${it.message}")
        }
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        
        // Listen for window state changes (app switches)
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString()
            
            if (packageName != null && packageName != lastPackageName) {
                Log.d(TAG, "App changed to: $packageName")
                lastPackageName = packageName
                
                // Trigger app-identity vibration
                triggerAppIdentityVibration(packageName)
                
                // Broadcast app change event
                broadcastAppChange(packageName)
            }
        }
    }
    
    /**
     * Play the vibration pattern for an app.
     */
    private fun triggerAppIdentityVibration(packageName: String) {
        val pattern = patternManager.getAppPattern(packageName)
        
        if (pattern != null) {
            Log.d(TAG, "Playing app pattern for: $packageName")
            hapticEngine.playPattern(pattern)
        } else {
            Log.d(TAG, "No pattern defined for: $packageName")
            // Optionally: play a generic "unknown app" pattern
        }
    }
    
    /**
     * Broadcast app change event to other components within this app.
     */
    private fun broadcastAppChange(packageName: String) {
        val intent = Intent(ACTION_APP_CHANGED).apply {
            setPackage(this@AppDetectionService.packageName)
            putExtra(EXTRA_PACKAGE_NAME, packageName)
        }
        sendBroadcast(intent)
    }
    
    override fun onInterrupt() {
        Log.d(TAG, "Service interrupted")
        if (::hapticEngine.isInitialized) {
            hapticEngine.stop()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service destroyed")
        if (::hapticEngine.isInitialized) {
            hapticEngine.stop()
        }
    }
}
