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
        findViewById<SeekBar>(R.id.seekbar_speed).apply {
            max = 100
            progress = 50 // Default: 1.0x speed
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    // Map 0-100 to 0.5-2.0
                    val speed = 0.5f + (progress / 100f) * 1.5f
                    hapticEngine.setSpeed(speed)
                    findViewById<TextView>(R.id.tv_speed_value).text = String.format("%.2fx", speed)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        
        // Intensity control
        if (hapticEngine.supportsAmplitudeControl()) {
            findViewById<SeekBar>(R.id.seekbar_intensity).apply {
                max = 100
                progress = 100 // Default: 1.0x intensity
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                        // Map 0-100 to 0.3-1.0
                        val intensity = 0.3f + (progress / 100f) * 0.7f
                        hapticEngine.setIntensity(intensity)
                        findViewById<TextView>(R.id.tv_intensity_value).text = String.format("%.0f%%", intensity * 100)
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            }
        } else {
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
        // Play pattern for letter 'A'
        val pattern = patternManager.getLetterPattern('A')
        if (pattern != null) {
            hapticEngine.playPattern(pattern)
        } else {
            hapticEngine.playTest(500)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        hapticEngine.stop()
    }
}
