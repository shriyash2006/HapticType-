package com.haptictype.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.TextView
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.haptictype.keyboard.core.HapticEngine
import com.haptictype.keyboard.core.PatternManager

import java.util.Locale

/**
 * Main settings and configuration activity.
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var hapticEngine: HapticEngine
    private lateinit var patternManager: PatternManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        hapticEngine = HapticEngine(this)
        patternManager = PatternManager(this)
        
        // Load patterns
        patternManager.loadPattern("code_a_morse.json")
        
        setupUI()
    }
    
    private fun setupUI() {
        // Enable keyboard button
        findViewById<Button>(R.id.btn_enable_keyboard).setOnClickListener {
            openKeyboardSettings()
        }
        
        // Select keyboard button
        findViewById<Button>(R.id.btn_select_keyboard).setOnClickListener {
            selectKeyboard()
        }
        
        // Test vibration button
        findViewById<Button>(R.id.btn_test_vibration).setOnClickListener {
            testVibration()
        }
        
        // Speed control
        val speedValueText = findViewById<TextView>(R.id.tv_speed_value)
        val initialSpeed = hapticEngine.getSpeed()
        speedValueText.text = String.format(Locale.US, "%.2fx", initialSpeed)
        findViewById<SeekBar>(R.id.seekbar_speed).apply {
            max = 100
            progress = (((initialSpeed - 0.5f) / 1.5f) * 100f).toInt().coerceIn(0, 100)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    // Map 0-100 to 0.5-2.0
                    val speed = 0.5f + (progress / 100f) * 1.5f
                    hapticEngine.setSpeed(speed)
                    speedValueText.text = String.format(Locale.US, "%.2fx", speed)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        
        // Intensity control
        val intensityValueText = findViewById<TextView>(R.id.tv_intensity_value)
        if (hapticEngine.supportsAmplitudeControl()) {
            val initialIntensity = hapticEngine.getIntensity()
            intensityValueText.text = String.format(Locale.US, "%.0f%%", initialIntensity * 100)
            findViewById<SeekBar>(R.id.seekbar_intensity).apply {
                max = 100
                progress = (((initialIntensity - 0.3f) / 0.7f) * 100f).toInt().coerceIn(0, 100)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                        // Map 0-100 to 0.3-1.0
                        val intensity = 0.3f + (progress / 100f) * 0.7f
                        hapticEngine.setIntensity(intensity)
                        intensityValueText.text = String.format(Locale.US, "%.0f%%", intensity * 100)
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            }
        } else {
            findViewById<SeekBar>(R.id.seekbar_intensity).isEnabled = false
            findViewById<TextView>(R.id.tv_intensity_note).text = 
                "Intensity control not supported on this device"
        }
        
        // Display pattern info
        val stats = patternManager.getPatternStats()
        findViewById<TextView>(R.id.tv_pattern_info).text = buildString {
            append("Current Code: ${stats.code}\n")
            append("Letters: ${stats.letterCount}\n")
            append("Average Duration: ${stats.avgDurationMs}ms\n")
            append("Duration Range: ${stats.minDurationMs}-${stats.maxDurationMs}ms")
        }
    }
    
    private fun openKeyboardSettings() {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
        startActivity(intent)
    }
    
    private fun selectKeyboard() {
        val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showInputMethodPicker()
    }
    
    private fun testVibration() {
        val statusView = findViewById<TextView>(R.id.tv_test_status)
        if (!hapticEngine.isAvailable()) {
            statusView.text = getString(R.string.error_no_vibrator)
            return
        }

        // Play pattern for letter 'A'
        val pattern = patternManager.getLetterPattern('A')
        if (pattern != null) {
            hapticEngine.playPattern(pattern)
            statusView.text = "Playing Letter A pattern (${pattern.joinToString(", ")} ms) at ${String.format(Locale.US, "%.2fx", hapticEngine.getSpeed())}"
        } else {
            hapticEngine.playTest(500)
            statusView.text = "Playing 500ms test vibration"
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        hapticEngine.stop()
    }
}
