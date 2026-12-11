package com.haptictype.keyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.haptictype.keyboard.core.HapticEngine
import com.haptictype.keyboard.core.PatternManager
import com.haptictype.keyboard.models.EventType

/**
 * Main InputMethodService for HapticType keyboard.
 * Supports Feel-Before-Commit (tap once to feel, tap again within 1.5s to commit)
 * as well as an optional 1-Tap Direct Typing toggle right on the keyboard bar.
 */
class HapticKeyboardService : InputMethodService() {
    
    private lateinit var hapticEngine: HapticEngine
    private lateinit var patternManager: PatternManager
    
    private val touchHandler = Handler(Looper.getMainLooper())
    private var pendingKey: Char? = null
    private var tapCount = 0
    private var singleTapMode = true

    private var statusTextView: TextView? = null
    private var modeButton: Button? = null
    private val keyButtons = mutableMapOf<Char, Button>()

    companion object {
        private const val TAG = "HapticKeyboardService"
        private const val PREFS_NAME = "haptictype_prefs"
        private const val KEY_SINGLE_TAP_MODE = "single_tap_mode"
        private const val DOUBLE_TAP_DELAY = 1500L // ms: time to feel pattern and tap again
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        
        hapticEngine = HapticEngine(this)
        patternManager = PatternManager(this)
        singleTapMode = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getBoolean(KEY_SINGLE_TAP_MODE, true)
        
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
        hapticEngine.reloadSettings()
        resetTapState()
        updateStatusIdle()
        Log.d(TAG, "Starting input view")
    }
    
    /**
     * Create the keyboard layout programmatically.
     */
    private fun createKeyboardLayout(): View {
        keyButtons.clear()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(8, 8, 8, 16)
        }

        // Top status & mode toggle bar
        container.addView(createStatusBar())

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

    private fun createStatusBar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 4, 8, 8)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        statusTextView = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        modeButton = Button(this).apply {
            textSize = 11f
            minHeight = 0
            minimumHeight = 0
            setPadding(20, 8, 20, 8)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                singleTapMode = !singleTapMode
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_SINGLE_TAP_MODE, singleTapMode)
                    .apply()
                resetTapState()
                updateModeButton()
                updateStatusIdle()
            }
        }

        bar.addView(statusTextView)
        bar.addView(modeButton)
        updateModeButton()
        updateStatusIdle()
        return bar
    }

    private fun updateModeButton() {
        modeButton?.text = if (singleTapMode) "Mode: 1-Tap" else "Mode: Feel+Tap"
    }

    private fun updateStatusIdle() {
        statusTextView?.text = if (singleTapMode) {
            "1-Tap Mode: tap any key to type"
        } else {
            "Feel+Tap: 1st tap = feel, 2nd tap = type"
        }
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
            val btn = createKey(key)
            keyButtons[key] = btn
            row.addView(btn)
        }
        
        return row
    }
    
    /**
     * Create a single letter key button.
     */
    private fun createKey(char: Char): Button {
        return Button(this).apply {
            text = char.toString()
            minWidth = 0
            minimumWidth = 0
            setPadding(4, 16, 4, 16)
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#EEEEEE"))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(3, 2, 3, 2)
            }
            
            // Feel-before-commit / 1-tap logic
            setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        handleKeyTouch(char)
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        view.performClick()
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
                setMargins(0, 6, 0, 4)
            }
        }
        
        // Delete key
        row.addView(Button(this).apply {
            text = "⌫"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#DDDDDD"))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(3, 2, 3, 2)
            }
            setOnClickListener {
                handleDelete()
            }
        })
        
        // Space key (larger)
        row.addView(Button(this).apply {
            text = "SPACE"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#EEEEEE"))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                3f
            ).apply {
                setMargins(3, 2, 3, 2)
            }
            setOnClickListener {
                handleSpace()
            }
        })
        
        // Enter key
        row.addView(Button(this).apply {
            text = "↵"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#DDDDDD"))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(3, 2, 3, 2)
            }
            setOnClickListener {
                handleEnter()
            }
        })
        
        return row
    }
    
    /**
     * Handle key touch.
     * In Feel+Tap mode: 1st tap plays the letter's vibration pattern and arms the key;
     * 2nd tap within 1.5s commits the character.
     * In 1-Tap mode: plays the letter pattern and commits immediately.
     */
    private fun handleKeyTouch(char: Char) {
        Log.d(TAG, "Key touched: $char (singleTapMode=$singleTapMode)")
        
        if (singleTapMode) {
            playLetterVibration(char)
            commitCharacter(char, playSentFeedback = false)
            resetTapState()
            return
        }
        
        if (pendingKey == char) {
            // Second tap on same key within window - commit it
            tapCount++
            if (tapCount >= 2) {
                commitCharacter(char, playSentFeedback = true)
                resetTapState()
            }
        } else {
            // First tap or different key - play pattern & arm key
            resetTapState()
            pendingKey = char
            tapCount = 1
            highlightPendingKey(char)
            statusTextView?.text = "Feeling '$char' — tap '$char' again to type"
            playLetterVibration(char)

            // Schedule timeout to reset if no second tap
            touchHandler.postDelayed({
                if (pendingKey == char && tapCount == 1) {
                    Log.d(TAG, "Tap timeout for: $char")
                    resetTapState()
                    updateStatusIdle()
                }
            }, DOUBLE_TAP_DELAY)
        }
    }

    private fun playLetterVibration(char: Char) {
        val pattern = patternManager.getLetterPattern(char)
        if (pattern != null) {
            hapticEngine.playPattern(pattern)
        } else {
            Log.w(TAG, "No pattern found for: $char")
            hapticEngine.playTest(100)
        }
    }

    private fun highlightPendingKey(activeChar: Char?) {
        keyButtons.forEach { (key, button) ->
            if (key == activeChar) {
                button.setBackgroundColor(Color.parseColor("#03DAC5"))
            } else {
                button.setBackgroundColor(Color.parseColor("#EEEEEE"))
            }
        }
    }
    
    /**
     * Commit a character to the input connection.
     */
    private fun commitCharacter(char: Char, playSentFeedback: Boolean) {
        Log.d(TAG, "Committing character: $char")
        val committed = currentInputConnection?.commitText(char.toString(), 1) ?: false
        statusTextView?.text = if (committed) "Typed: $char" else "Tap a text box first"
        
        if (playSentFeedback) {
            patternManager.getEventPattern(EventType.SENT)?.let {
                hapticEngine.playPattern(it)
            }
        }
    }
    
    /**
     * Reset tap tracking state.
     */
    private fun resetTapState() {
        pendingKey = null
        tapCount = 0
        touchHandler.removeCallbacksAndMessages(null)
        highlightPendingKey(null)
    }
    
    /**
     * Handle space key.
     */
    private fun handleSpace() {
        Log.d(TAG, "Space pressed")
        resetTapState()
        currentInputConnection?.commitText(" ", 1)
        statusTextView?.text = "Typed: [SPACE]"

        patternManager.getEventPattern(EventType.SPACE)?.let {
            hapticEngine.playPattern(it)
        }
    }
    
    /**
     * Handle delete key.
     */
    private fun handleDelete() {
        Log.d(TAG, "Delete pressed")
        resetTapState()
        currentInputConnection?.deleteSurroundingText(1, 0)
        statusTextView?.text = "Deleted"

        patternManager.getEventPattern(EventType.DELETE)?.let {
            hapticEngine.playPattern(it)
        }
    }
    
    /**
     * Handle enter key.
     */
    private fun handleEnter() {
        Log.d(TAG, "Enter pressed")
        resetTapState()
        currentInputConnection?.commitText("\n", 1)
        statusTextView?.text = "Pressed: [ENTER]"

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
