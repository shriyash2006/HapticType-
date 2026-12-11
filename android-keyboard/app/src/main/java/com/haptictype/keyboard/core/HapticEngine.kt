package com.haptictype.keyboard.core

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.haptictype.keyboard.models.VibrationPattern

/**
 * Manages vibration playback with device compatibility handling.
 * Supports both legacy Vibrator and new VibratorManager APIs.
 */
class HapticEngine(context: Context) {
    
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    
    private val hasAmplitudeControl: Boolean = vibrator.hasAmplitudeControl()
    private val hasVibrator: Boolean = vibrator.hasVibrator()
    
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var speedMultiplier: Float = prefs.getFloat(KEY_SPEED, 1.0f).coerceIn(MIN_SPEED, MAX_SPEED)
    private var intensityMultiplier: Float = prefs.getFloat(KEY_INTENSITY, 1.0f).coerceIn(MIN_INTENSITY, MAX_INTENSITY)
    
    companion object {
        private const val TAG = "HapticEngine"
        private const val PREFS_NAME = "haptictype_prefs"
        private const val KEY_SPEED = "speed_multiplier"
        private const val KEY_INTENSITY = "intensity_multiplier"
        private const val MIN_SPEED = 0.5f
        private const val MAX_SPEED = 2.0f
        private const val MIN_INTENSITY = 0.3f
        private const val MAX_INTENSITY = 1.0f
    }
    
    init {
        Log.d(TAG, "Initialized: hasVibrator=$hasVibrator, hasAmplitudeControl=$hasAmplitudeControl")
    }

    /**
     * Reload saved speed and intensity from SharedPreferences.
     */
    fun reloadSettings() {
        speedMultiplier = prefs.getFloat(KEY_SPEED, 1.0f).coerceIn(MIN_SPEED, MAX_SPEED)
        intensityMultiplier = prefs.getFloat(KEY_INTENSITY, 1.0f).coerceIn(MIN_INTENSITY, MAX_INTENSITY)
    }
    
    /**
     * Play a vibration pattern.
     */
    fun playPattern(pattern: List<Int>, repeat: Boolean = false) {
        if (!hasVibrator) {
            Log.w(TAG, "No vibrator available on this device")
            return
        }
        
        if (pattern.isEmpty()) {
            Log.w(TAG, "Cannot play empty pattern")
            return
        }
        
        try {
            val vibPattern = if (hasAmplitudeControl) {
                VibrationPattern.fromMillisecondsWithAmplitude(
                    pattern,
                    intensityMultiplier,
                    speedMultiplier
                )
            } else {
                VibrationPattern.fromMilliseconds(pattern, speedMultiplier)
            }
            
            playVibrationPattern(vibPattern, repeat)
        } catch (e: Exception) {
            Log.e(TAG, "Error playing pattern: ${e.message}", e)
        }
    }
    
    /**
     * Play a VibrationPattern object using accessibility vibration attributes
     * so haptics work reliably even when cosmetic touch-feedback is disabled.
     */
    private fun playVibrationPattern(pattern: VibrationPattern, repeat: Boolean) {
        val repeatIndex = if (repeat) 0 else -1
        
        val effect = if (pattern.amplitudes != null && hasAmplitudeControl) {
            VibrationEffect.createWaveform(pattern.timings, pattern.amplitudes, repeatIndex)
        } else {
            VibrationEffect.createWaveform(pattern.timings, repeatIndex)
        }
        
        vibrateWithAccessibilityUsage(effect)
    }

    private fun vibrateWithAccessibilityUsage(effect: VibrationEffect) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attrs = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_ACCESSIBILITY)
                .build()
            vibrator.vibrate(effect, attrs)
        } else {
            @Suppress("DEPRECATION")
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, audioAttrs)
        }
    }
    
    /**
     * Stop any ongoing vibration.
     */
    fun stop() {
        if (hasVibrator) {
            vibrator.cancel()
        }
    }
    
    /**
     * Set speed multiplier (0.5 = slower/longer, 2.0 = faster/shorter).
     */
    fun setSpeed(multiplier: Float) {
        speedMultiplier = multiplier.coerceIn(MIN_SPEED, MAX_SPEED)
        prefs.edit().putFloat(KEY_SPEED, speedMultiplier).apply()
        Log.d(TAG, "Speed set to: $speedMultiplier")
    }
    
    /**
     * Set intensity multiplier (0.3 = weaker, 1.0 = strongest).
     * Only effective if device supports amplitude control.
     */
    fun setIntensity(multiplier: Float) {
        intensityMultiplier = multiplier.coerceIn(MIN_INTENSITY, MAX_INTENSITY)
        prefs.edit().putFloat(KEY_INTENSITY, intensityMultiplier).apply()
        Log.d(TAG, "Intensity set to: $intensityMultiplier (supported: $hasAmplitudeControl)")
    }
    
    /**
     * Get current speed multiplier.
     */
    fun getSpeed(): Float = speedMultiplier
    
    /**
     * Get current intensity multiplier.
     */
    fun getIntensity(): Float = intensityMultiplier
    
    /**
     * Check if device supports amplitude control.
     */
    fun supportsAmplitudeControl(): Boolean = hasAmplitudeControl
    
    /**
     * Check if device has a vibrator.
     */
    fun isAvailable(): Boolean = hasVibrator
    
    /**
     * Play a simple test vibration.
     */
    fun playTest(durationMs: Long = 200) {
        if (!hasVibrator) return
        
        val effect = VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
        vibrateWithAccessibilityUsage(effect)
    }
    
    /**
     * Measure actual vibration timing (for research).
     * Returns timestamp before and after vibration command.
     */
    fun measureLatency(pattern: List<Int>): Pair<Long, Long> {
        val startTime = System.nanoTime()
        playPattern(pattern, repeat = false)
        val endTime = System.nanoTime()
        return Pair(startTime, endTime)
    }
    
    /**
     * Get device vibrator info for logging.
     */
    fun getDeviceInfo(): Map<String, Any> {
        return mapOf(
            "hasVibrator" to hasVibrator,
            "hasAmplitudeControl" to hasAmplitudeControl,
            "deviceModel" to Build.MODEL,
            "androidVersion" to Build.VERSION.SDK_INT,
            "speedMultiplier" to speedMultiplier,
            "intensityMultiplier" to intensityMultiplier
        )
    }
}
