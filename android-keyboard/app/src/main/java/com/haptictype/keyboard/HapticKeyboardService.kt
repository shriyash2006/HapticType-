package com.haptictype.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.Button
import android.widget.GridLayout
import android.view.MotionEvent
import android.util.Log
import android.os.Handler
import android.os.Looper
import com.haptictype.keyboard.core.HapticEngine
import com.haptictype.keyboard.core.PatternManager
import com.haptictype.keyboard.models.EventType

/**
 * Main InputMethodService for HapticType keyboard.
 * Implements feel-before-commit: single tap = feel vibration, double tap = commit letter.
 */
class HapticKeyboardService : InputMethodService() {
    
    private lateinit var hapticEngine: HapticEngine
    private lateinit var patternManager: PatternManager
    
    private val touchHandler = Handler(Looper.getMainLooper())
    private var pendingKey: Char? = null
    private var tapCount = 0
    
    companion object {
        private const val TAG = "HapticKeyboardService"
        private const val DOUBLE_TAP_DELAY = 300L // ms
        private const val ROWS = 3
        private const val KEYS_PER_ROW = listOf(10, 9, 7) // QWERTY layout
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        
        hapticEngine = HapticEngine(this)
        patternManager = PatternManager(this)
        
        // Load default pattern (Code A)
        patternManager.loadPattern("code_a_morse.json").onSuccess {
            Log.d(TAG, "Loaded pattern code: ${it.code}")
            Log.d(TAG, "Pattern description: ${it.description}")
        }.onFailure {
            Log.e(TAG, "Failed to load patterns: ${it.message}")
        }
    }
    
    override fun onCreateInputView(): View {
        Log.d(TAG, "Creating input view")
        return createKeyboardLayout()
    }
    
    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        Log.d(TAG, "Starting input view")
    }
    
    /**
     * Create the keyboard layout programmatically.
     */
    private fun createKeyboardLayout(): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
        }
        
        // QWERTY layout rows
        val rows = listOf(
            "QWERTYUIOP",
            "ASDFGHJKL",
            "ZXCVBNM"
        )
        
        rows.forEach { rowKeys ->
            container.addView(createKeyRow(rowKeys))
        }
        
        // Bottom row with space, delete, enter
        container.addView(createBottomRow())
        
        return container
    }
    
    /**
     * Create a row of letter keys.
     */
    private fun createKeyRow(keys: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 4, 0, 4)
            }
        }
        
        keys.forEach { key ->
            row.addView(createKey(key))
        }
        
        return row
    }
    
    /**
     * Create a single letter key button.
     */
    private fun createKey(char: Char): Button {
        return Button(this).apply {
            text = char.toString()
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(2, 2, 2, 2)
            }
            
            // Feel-before-commit logic
            setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        handleKeyTouch(char)
                        true
                    }
                    else -> false
                }
            }
        }
    }
    
    /**
     * Create bottom row with special keys.
     */
    private fun createBottomRow(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 4, 0, 4)
            }
        }
        
        // Delete key
        row.addView(Button(this).apply {
            text = "⌫"
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(2, 2, 2, 2)
            }
            setOnClickListener {
                handleDelete()
            }
        })
        
        // Space key (larger)
        row.addView(Button(this).apply {
            text = "SPACE"
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                3f
            ).apply {
                setMargins(2, 2, 2, 2)
            }
            setOnClickListener {
                handleSpace()
            }
        })
        
        // Enter key
        row.addView(Button(this).apply {
            text = "↵"
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(2, 2, 2, 2)
            }
            setOnClickListener {
                handleEnter()
            }
        })
        
        return row
    }
    
    /**
     * Handle key touch - implements feel-before-commit logic.
     * First tap: play vibration pattern
     * Second tap (within delay): commit the character
     */
    private fun handleKeyTouch(char: Char) {
        Log.d(TAG, "Key touched: $char")
        
        // Play vibration pattern immediately
        val pattern = patternManager.getLetterPattern(char)
        if (pattern != null) {
            hapticEngine.playPattern(pattern)
        } else {
            Log.w(TAG, "No pattern found for: $char")
            hapticEngine.playTest(100) // Fallback simple vibration
        }
        
        // Handle double-tap logic
        if (pendingKey == char) {
            // Second tap on same key - commit it
            tapCount++
            if (tapCount >= 2) {
                commitCharacter(char)
                resetTapState()
            }
        } else {
            // First tap or different key
            resetTapState()
            pendingKey = char
            tapCount = 1
            
            // Schedule timeout to reset if no second tap
            touchHandler.postDelayed({
                if (pendingKey == char && tapCount == 1) {
                    // Timeout - no second tap received
                    Log.d(TAG, "Tap timeout for: $char")
                    resetTapState()
                }
            }, DOUBLE_TAP_DELAY)
        }
    }
    
    /**
     * Commit a character to the input connection.
     */
    private fun commitCharacter(char: Char) {
        Log.d(TAG, "Committing character: $char")
        currentInputConnection?.commitText(char.toString(), 1)
        
        // Optional: play a subtle "sent" vibration
        patternManager.getEventPattern(EventType.SENT)?.let {
            hapticEngine.playPattern(it)
        }
    }
    
    /**
     * Reset tap tracking state.
     */
    private fun resetTapState() {
        pendingKey = null
        tapCount = 0
        touchHandler.removeCallbacksAndMessages(null)
    }
    
    /**
     * Handle space key.
     */
    private fun handleSpace() {
        Log.d(TAG, "Space pressed")
        currentInputConnection?.commitText(" ", 1)
        
        patternManager.getEventPattern(EventType.SPACE)?.let {
            hapticEngine.playPattern(it)
        }
    }
    
    /**
     * Handle delete key.
     */
    private fun handleDelete() {
        Log.d(TAG, "Delete pressed")
        currentInputConnection?.deleteSurroundingText(1, 0)
        
        patternManager.getEventPattern(EventType.DELETE)?.let {
            hapticEngine.playPattern(it)
        }
    }
    
    /**
     * Handle enter key.
     */
    private fun handleEnter() {
        Log.d(TAG, "Enter pressed")
        currentInputConnection?.commitText("\n", 1)
        
        patternManager.getEventPattern(EventType.ENTER)?.let {
            hapticEngine.playPattern(it)
        }
    }
    
    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        hapticEngine.stop()
        resetTapState()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        hapticEngine.stop()
        touchHandler.removeCallbacksAndMessages(null)
        Log.d(TAG, "Service destroyed")
    }
}
