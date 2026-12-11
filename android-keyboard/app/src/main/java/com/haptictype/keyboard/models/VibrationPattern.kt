package com.haptictype.keyboard.models

import kotlinx.serialization.Serializable

/**
 * Represents a vibration pattern configuration.
 * Arrays alternate: [vibrate_ms, pause_ms, vibrate_ms, pause_ms, ...]
 */
@Serializable
data class PatternConfig(
    val version: Int,
    val code: String,
    val description: String = "",
    val timing: TimingConfig,
    val groups: Map<String, GroupConfig>? = null,
    val letters: Map<String, List<Int>>,
    val events: Map<String, List<Int>>,
    val apps: Map<String, List<Int>> = emptyMap(),
    val appCategories: Map<String, AppCategory>? = null
)

@Serializable
data class TimingConfig(
    val tick: Int = 60,
    val tickGap: Int = 90,
    val dot: Int? = null,
    val dash: Int? = null,
    val gap: Int? = null,
    val prefixGap: Int? = null,
    val vowelBuzz: Int? = null,
    val vowelGap: Int? = null,
    val dotPresent: Int? = null,
    val dotAbsent: Int? = null,
    val columnGap: Int? = null
)

@Serializable
data class GroupConfig(
    val letters: List<String>,
    val signature: List<Int>,
    val description: String = ""
)

@Serializable
data class AppCategory(
    val prefix: List<Int>,
    val description: String = ""
)

/**
 * Runtime representation of a vibration pattern.
 */
data class VibrationPattern(
    val timings: LongArray,
    val amplitudes: IntArray? = null,
    val durationMs: Long
) {
    companion object {
        /**
         * Create pattern from millisecond array.
         * Input: [vibrate, pause, vibrate, pause, ...]
         * Output: LongArray suitable for VibrationEffect.createWaveform()
         * Note: Android's createWaveform expects [initialDelayOff, on, off, on, ...],
         * so we prepend 0L as the initial delay.
         */
        fun fromMilliseconds(pattern: List<Int>, speedMultiplier: Float = 1.0f): VibrationPattern {
            val adjusted = pattern.map { (it / speedMultiplier).toLong().coerceAtLeast(1L) }
            val timings = LongArray(adjusted.size + 1) { index ->
                if (index == 0) 0L else adjusted[index - 1]
            }
            val duration = adjusted.sum()
            return VibrationPattern(timings, null, duration)
        }

        /**
         * Create pattern with amplitude control.
         * Prepends (0L delay, 0 amplitude) so index 1+ aligns [on, off, on, ...].
         */
        fun fromMillisecondsWithAmplitude(
            pattern: List<Int>,
            intensityMultiplier: Float = 1.0f,
            speedMultiplier: Float = 1.0f
        ): VibrationPattern {
            val adjusted = pattern.map { (it / speedMultiplier).toLong().coerceAtLeast(1L) }
            val timings = LongArray(adjusted.size + 1) { index ->
                if (index == 0) 0L else adjusted[index - 1]
            }
            
            // Build amplitudes: index 0 is initial delay (0), odd indices vibrate, even indices pause
            val amplitudes = IntArray(timings.size) { index ->
                if (index == 0 || index % 2 == 0) {
                    0
                } else {
                    (255 * intensityMultiplier).toInt().coerceIn(1, 255)
                }
            }
            
            val duration = adjusted.sum()
            return VibrationPattern(timings, amplitudes, duration)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as VibrationPattern

        if (!timings.contentEquals(other.timings)) return false
        if (amplitudes != null) {
            if (other.amplitudes == null) return false
            if (!amplitudes.contentEquals(other.amplitudes)) return false
        } else if (other.amplitudes != null) return false
        if (durationMs != other.durationMs) return false

        return true
    }

    override fun hashCode(): Int {
        var result = timings.contentHashCode()
        result = 31 * result + (amplitudes?.contentHashCode() ?: 0)
        result = 31 * result + durationMs.hashCode()
        return result
    }
}

/**
 * Pattern event types
 */
enum class PatternType {
    LETTER,
    EVENT,
    APP
}

/**
 * Specific event types
 */
enum class EventType(val key: String) {
    SPACE("space"),
    DELETE("delete"),
    ENTER("enter"),
    ERROR("error"),
    SENT("sent")
}
