package com.haptictype.keyboard.core

import android.content.Context
import com.haptictype.keyboard.models.*
import kotlinx.serialization.json.Json
import java.io.IOException

/**
 * Manages loading and accessing vibration patterns.
 * Single source of truth for all pattern data.
 */
class PatternManager(private val context: Context) {
    
    private var currentConfig: PatternConfig? = null
    private val json = Json { 
        ignoreUnknownKeys = true
        isLenient = true
    }
    
    /**
     * Load pattern configuration from assets.
     */
    fun loadPattern(filename: String = "code_a_morse.json"): Result<PatternConfig> {
        return try {
            val jsonString = context.assets.open("patterns/$filename").bufferedReader().use { 
                it.readText() 
            }
            val config = json.decodeFromString<PatternConfig>(jsonString)
            currentConfig = config
            Result.success(config)
        } catch (e: IOException) {
            Result.failure(Exception("Failed to load pattern file: ${e.message}", e))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to parse pattern file: ${e.message}", e))
        }
    }
    
    /**
     * Get pattern for a specific letter.
     */
    fun getLetterPattern(letter: Char): List<Int>? {
        return currentConfig?.letters?.get(letter.uppercaseChar().toString())
    }
    
    /**
     * Get pattern for an event.
     */
    fun getEventPattern(eventType: EventType): List<Int>? {
        return currentConfig?.events?.get(eventType.key)
    }
    
    /**
     * Get pattern for an app by package name.
     */
    fun getAppPattern(packageName: String): List<Int>? {
        return currentConfig?.apps?.get(packageName)
    }
    
    /**
     * Get all letter patterns.
     */
    fun getAllLetterPatterns(): Map<String, List<Int>> {
        return currentConfig?.letters ?: emptyMap()
    }
    
    /**
     * Get current code identifier.
     */
    fun getCurrentCode(): String {
        return currentConfig?.code ?: "UNKNOWN"
    }
    
    /**
     * Get current code description.
     */
    fun getCurrentDescription(): String {
        return currentConfig?.description ?: ""
    }
    
    /**
     * Check if a pattern exists for the given letter.
     */
    fun hasLetterPattern(letter: Char): Boolean {
        return getLetterPattern(letter) != null
    }
    
    /**
     * Get timing configuration.
     */
    fun getTiming(): TimingConfig? {
        return currentConfig?.timing
    }
    
    /**
     * Get groups (for Code B).
     */
    fun getGroups(): Map<String, GroupConfig>? {
        return currentConfig?.groups
    }
    
    /**
     * Calculate average pattern duration in ms.
     */
    fun getAveragePatternDuration(): Long {
        val patterns = currentConfig?.letters?.values ?: return 0L
        if (patterns.isEmpty()) return 0L
        return patterns.map { it.sum().toLong() }.average().toLong()
    }
    
    /**
     * Get supported app package names.
     */
    fun getSupportedApps(): Set<String> {
        return currentConfig?.apps?.keys ?: emptySet()
    }
    
    /**
     * Check if current configuration is loaded.
     */
    fun isLoaded(): Boolean {
        return currentConfig != null
    }
    
    /**
     * Get pattern statistics for research/debugging.
     */
    fun getPatternStats(): PatternStats {
        val config = currentConfig ?: return PatternStats()
        
        val durations = config.letters.values.map { it.sum() }
        val minDuration = durations.minOrNull() ?: 0
        val maxDuration = durations.maxOrNull() ?: 0
        val avgDuration = if (durations.isNotEmpty()) durations.average().toInt() else 0
        
        return PatternStats(
            code = config.code,
            letterCount = config.letters.size,
            eventCount = config.events.size,
            appCount = config.apps.size,
            minDurationMs = minDuration,
            maxDurationMs = maxDuration,
            avgDurationMs = avgDuration
        )
    }
}

/**
 * Statistics about loaded patterns.
 */
data class PatternStats(
    val code: String = "",
    val letterCount: Int = 0,
    val eventCount: Int = 0,
    val appCount: Int = 0,
    val minDurationMs: Int = 0,
    val maxDurationMs: Int = 0,
    val avgDurationMs: Int = 0
)
