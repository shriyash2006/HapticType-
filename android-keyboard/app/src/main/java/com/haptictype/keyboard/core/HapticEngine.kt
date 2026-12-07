package com.haptictype.keyboard.core

import android.content.Context
import android.os.Build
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
    
    private var speedMultiplier: Float = 1.0f
    private var intensityMultiplier: Float = 1.0f
    
    companion object {
        private const val TAG = "HapticEngine"
        private const val MIN_SPEED = 0.5f
        private const val MAX_SPEED = 2.0f
        private const val MIN_INTENSITY = 0.3f
        private const val MAX_INTENSITY = 1.0f
    }
    
    init {
        Log.d(TAG, "Initialized: hasVibrator=$hasVibrator, hasAmplitudeControl=$hasAmplitudeControl")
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
     * Play a VibrationPattern object.
     */
    private fun playVibrationPattern(pattern: VibrationPattern, repeat: Boolean) {
        val repeatIndex = if (repeat) 0 else -1
        
        val effect = if (pattern.amplitudes != null && hasAmplitudeControl) {
            VibrationEffect.createWaveform(pattern.timings, pattern.amplitudes, repeatIndex)
        } else {
            VibrationEffect.createWaveform(pattern.timings, repeatIndex)
        }
        
        vibrator.vibrate(effect)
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
        Log.d(TAG, "Speed set to: $speedMultiplier")
    }
    
    /**
     * Set intensity multiplier (0.3 = weaker, 1.0 = strongest).
     * Only effective if device supports amplitude control.
     */
    fun setIntensity(multiplier: Float) {
        intensityMultiplier = multiplier.coerceIn(MIN_INTENSITY, MAX_INTENSITY)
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
        vibrator.vibrate(effect)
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
