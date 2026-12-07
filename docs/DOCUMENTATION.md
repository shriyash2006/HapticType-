![HapticType Banner](images/haptictype_hero.png)

# HapticType — Complete Documentation & How-To-Use Guide

**Version:** `0.1.0-alpha`  
**Platform:** Android 8.0+ (API 26+, Target SDK 34)  
**Package ID:** `com.haptictype.keyboard`  
**Primary Language:** Kotlin (Android App) & Python 3.8+ (Pattern & Research Tools)

---

## Table of Contents

1. [What Is HapticType?](#1-what-is-haptictype)
2. [Use Cases & Who It Is For](#2-use-cases--who-it-is-for)
3. [System Requirements & Hardware Compatibility](#3-system-requirements--hardware-compatibility)
4. [Architecture & How the Software Works](#4-architecture--how-the-software-works)
5. [Installation & Android Setup Guide](#5-installation--android-setup-guide)
6. [Interface Walkthrough (With Screenshots)](#6-interface-walkthrough-with-screenshots)
7. [How to Use HapticType (Typing & Navigation)](#7-how-to-use-haptictype-typing--navigation)
8. [Vibration Codes, Events & App-Identity Patterns](#8-vibration-codes-events--app-identity-patterns)
9. [Calibration & Learning Path](#9-calibration--learning-path)
10. [Developer & Researcher Guide](#10-developer--researcher-guide)
11. [Troubleshooting & FAQ](#11-troubleshooting--faq)

---

## 1. What Is HapticType?

**HapticType** is a vibration-first Android custom keyboard (`InputMethodService`) and app-awareness accessibility service (`AccessibilityService`) designed for people who cannot rely on sight or sound to type on a smartphone.

Instead of requiring expensive external refreshable Braille hardware, HapticType uses the **built-in vibration motor** already inside Android smartphones to communicate:

- **Which key you are touching** — via unique rhythmic pulse patterns for all 26 letters (`A–Z`)
- **Which action you performed** — via distinct tactile signatures for `SPACE`, `DELETE`, `ENTER`, `SENT`, and `ERROR`
- **Which app just opened** — via automatic app-identity vibration patterns when switching between apps (such as Phone, WhatsApp, Messages, Chrome, YouTube, and Settings)

Its signature interaction model, **Feel-Before-Commit**, lets you touch any key on the keyboard to *feel* its vibration pattern first without typing anything, and then double-tap that same key within **300 ms** to commit the letter.

---

## 2. Use Cases & Who It Is For

![HapticType Use Cases and Accessibility Scenarios](images/use_cases_matrix.png)

HapticType serves both **everyday accessibility needs** and **scientific Human–Computer Interaction (HCI) research**:

### Primary Accessibility Use Cases

1. **Deafblind Smartphone Typing & App Awareness**
   - **Who:** Users with combined vision and hearing loss for whom touch is the primary communication channel.
   - **Problem:** Refreshable Braille displays are costly (\$1,500–\$5,000+) and bulky to carry everywhere.
   - **How HapticType Helps:** Turns any Android 8.0+ phone into a tactile typing device. Users explore keys safely with Feel-Before-Commit, verify characters by rhythm, and receive app-identity vibrations when switching apps via `AppDetectionService`.

2. **Blind & Low-Vision Users Seeking Silent / Private Input**
   - **Who:** Screen-reader users who normally rely on TalkBack audio.
   - **Problem:** Audio key readouts can broadcast private texts, passwords, or messages in public places unless headphones are worn.
   - **How HapticType Helps:** Enables silent, audio-free tactile verification of keys and confirmation vibrations (`SENT`) so users can type privately in quiet rooms or transit.

3. **Deaf & Hard-of-Hearing Tactile Feedback**
   - **Who:** Users who prefer rich tactile cues over auditory clicks and alerts.
   - **Problem:** Standard keyboard taps feel identical across keys and actions, making eyes-free typing and app-switch confirmation harder.
   - **How HapticType Helps:** Assigns unmistakable rhythms to Delete (3 quick ticks), Space (2 medium pulses), Enter (500 ms buzz), and foreground apps.

### Secondary & Research Use Cases

4. **Situational & Eyes-Free Typing**
   - **Who:** Sighted users in dark rooms (cinemas, bedrooms), loud environments (factories, concerts), or low-attention contexts.
   - **How HapticType Helps:** Adjustable intensity (30%–100%) and Feel-Before-Commit exploration prevent accidental keystrokes when you cannot look at the screen.

5. **HCI & Assistive Technology Research**
   - **Who:** Accessibility researchers, university labs, and developers studying tactile perception.
   - **How HapticType Helps:** Provides three JSON-defined coding schemes (`Code A` Morse, `Code B` Groups, `Code C` Braille), a Python pattern analyzer (`patterns/generator/pattern_generator.py`), a formal within-subject experiment protocol (`research/experiment/experiment_protocol.md`), and a statistical evaluation pipeline (`research/analysis/analyze_patterns.py`) for confusion matrices, learning curves, and Friedman/Wilcoxon tests.

---

## 3. System Requirements & Hardware Compatibility

| Requirement | Minimum | Recommended |
|---|---|---|
| **Android OS** | Android 8.0 Oreo (API 26) | Android 12+ (API 31+, uses `VibratorManager`) |
| **Hardware** | Any Android device with a vibration motor (`vibrator.hasVibrator()`) | Phone with an **LRA (Linear Resonant Actuator)** motor |
| **Amplitude Control** | Optional (fixed amplitude fallback) | Device supporting `vibrator.hasAmplitudeControl()` |
| **Permissions** | `android.permission.VIBRATE`, `BIND_INPUT_METHOD` | Optional `BIND_ACCESSIBILITY_SERVICE` for app-identity buzzes |
| **Build Environment** | JDK 17, Android Studio / Gradle | Physical Android device (emulators do not reproduce real motor haptics) |

> [!NOTE]
> **ERM vs. LRA Vibration Motors:** Older Android phones typically use **ERM (Eccentric Rotating Mass)** motors, which spin up slowly and can blur short gaps (<50 ms). Modern flagship phones use **LRA (Linear Resonant Actuator)** motors, which start and stop crisply and preserve fine rhythms accurately. Always calibrate speed on your target device using the **Test Vibration (Letter A)** button.

---

## 4. Architecture & How the Software Works

![HapticType System Architecture](images/system_architecture.png)

HapticType is organized around a **Single Source of Truth** pattern model shared between the Android app and Python research tools:

1. **Android Application (`android-keyboard/`)**
   - **`MainActivity.kt`** — Settings & calibration screen (`activity_main.xml`). Launches Android keyboard setup dialogs, displays loaded pattern statistics, adjusts speed/intensity, and triggers test vibrations.
   - **`HapticKeyboardService.kt`** — Extends Android `InputMethodService`. Renders the 3-row QWERTY layout + bottom action bar, implements the 300 ms Feel-Before-Commit double-tap state machine, and commits text via `currentInputConnection`.
   - **`AppDetectionService.kt`** — Extends `AccessibilityService`. Listens for `AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED`, looks up the foreground app's package name in `PatternManager`, plays its app-identity vibration, and broadcasts `com.haptictype.keyboard.APP_CHANGED`.
   - **`PatternManager.kt`** — Loads and parses `assets/patterns/*.json` via `kotlinx.serialization`, serving letter, event, and app patterns plus duration summary metrics.
   - **`HapticEngine.kt` & `VibrationPattern.kt`** — Converts millisecond arrays (`[vibrate, pause, ...]`) into `VibrationEffect.createWaveform(...)` calls, scaling durations by `speedMultiplier` (`0.5f–2.0f`) and pulse amplitudes (`1–255`) by `intensityMultiplier` (`0.3f–1.0f`) when supported.

2. **Pattern Library (`patterns/`)**
   - JSON definitions (`code_a_morse.json`, `code_b_groups.json`, `code_c_braille.json`) and schema (`patterns_schema.json`) mirrored into `android-keyboard/app/src/main/assets/patterns/`.

3. **Python Pattern & Research Toolchain (`patterns/generator/` & `research/`)**
   - `pattern_generator.py` expands group/Morse/Braille specs, validates pulse/gap limits, and computes min/max/avg durations and Levenshtein edit distances.
   - `analyze_patterns.py` ingests trial CSV logs to generate confusion matrix heatmaps, learning curve plots, and Friedman/Wilcoxon significance tests.

---

## 5. Installation & Android Setup Guide

![Android Installation and Activation Walkthrough](images/screen_android_setup_steps.png)

Because HapticType is currently in `v0.1.0-alpha`, you build and install the APK onto an Android device from source:

### Step 1: Prepare Your Android Phone (USB Debugging)
1. Open **Settings → About phone** on your Android device.
2. Tap **Build number** **7 times** until *"You are now a developer"* appears.
3. Go back to **Settings → System → Developer options** and toggle **USB debugging** **ON**.
4. Connect your phone to your computer with a USB cable, choose **File Transfer (MTP)** if prompted, and accept the **"Allow USB debugging"** dialog.
5. Verify the connection from a terminal:
   ```bash
   adb devices
   ```

### Step 2: Build & Install the App
**Option A — Using Android Studio (Recommended):**
1. Open Android Studio → **File → Open** → select the `HapticType/android-keyboard` directory.
2. Wait for Gradle sync to finish (JDK 17, Compile SDK 34).
3. Select your connected physical Android device from the toolbar dropdown and click **Run (▶)**.

**Option B — Using Gradle CLI:**
```bash
cd HapticType/android-keyboard
./gradlew assembleDebug
./gradlew installDebug
```

### Step 3: Enable & Select HapticType Keyboard
1. Open the **HapticType** app on your phone.
2. Tap **ENABLE KEYBOARD** — this opens Android's **On-screen keyboard / Input method settings**. Toggle **HapticType Keyboard** **ON** and accept Android's standard third-party keyboard confirmation prompt.
3. Return to the **HapticType** app and tap **SELECT KEYBOARD** — this opens the **Choose input method** picker. Select **HapticType Keyboard**.

### Step 4: Enable App-Identity Vibrations (Optional)
1. Open Android **Settings → Accessibility**.
2. Locate **HapticType App Detector** and toggle it **ON**.
3. This service only monitors `TYPE_WINDOW_STATE_CHANGED` (`canRetrieveWindowContent="false"`) so no screen text or personal data is ever read or stored.

---

## 6. Interface Walkthrough (With Screenshots)

### A. Main Settings Screen (`MainActivity`)

![HapticType Settings Screen](images/screen_main_settings.png)

When you open the **HapticType** app, you see a high-contrast Material Design settings screen (`activity_main.xml`):

| # | Control / Element | Exact Behaviour in Code |
|---|---|---|
| **1** | **ENABLE KEYBOARD** | Opens `Settings.ACTION_INPUT_METHOD_SETTINGS` so you can enable HapticType in Android. |
| **2** | **SELECT KEYBOARD** | Calls `InputMethodManager.showInputMethodPicker()` to switch your active keyboard to HapticType. |
| **3** | **Pattern Information** | Shows live telemetry from `PatternManager.getPatternStats()`: active code (`A`), letter count (`26`), average duration (`780ms`), and range (`230-1210ms`). |
| **4** | **Vibration Speed** | `SeekBar` mapped from `0.50x` (slowest, double pulse/gap duration) to `2.00x` (fastest, half duration). Default: `1.00x`. |
| **5** | **Vibration Intensity** | `SeekBar` mapped from `30%` to `100%` amplitude (`76–255`) on devices supporting amplitude control. Displays *"Intensity control not supported on this device"* otherwise. |
| **6** | **TEST VIBRATION (LETTER A)** | Plays the Code A pattern for `'A'` (`[380, 170, 60]` ms) using your current speed and intensity settings. |

### B. Active Keyboard Screen (`HapticKeyboardService`)

![HapticType Active Keyboard and Feel-Before-Commit UI](images/screen_keyboard_layout.png)

Opening any text input field (Notes, Messages, WhatsApp, Browser search bar) brings up the HapticType QWERTY keyboard:

- **Rows 1–3 (Letters):** `QWERTYUIOP`, `ASDFGHJKL`, `ZXCVBNM` — each key uses Feel-Before-Commit (`MotionEvent.ACTION_DOWN`).
- **Bottom Row (Action Keys):**
  - `⌫` (**Delete**, left, weight `1f`): Single tap deletes 1 character before the cursor.
  - `SPACE` (**Spacebar**, center, weight `3f`): Single tap inserts `" "`.
  - `↵` (**Enter**, right, weight `1f`): Single tap inserts `"\n"`.

---

## 7. How to Use HapticType (Typing & Navigation)

![Feel-Before-Commit Interaction Model](images/feel_before_commit_flow.png)

### The Feel-Before-Commit Workflow

1. **Touch any letter key once** (`MotionEvent.ACTION_DOWN`):
   - HapticType immediately vibrates that letter's pattern.
   - **Nothing is typed yet.** This lets you search the keyboard by touch without making typos.
2. **Decide within 300 ms (`DOUBLE_TAP_DELAY = 300L`):**
   - **To type the letter:** Tap the **same key a second time** within 300 ms. HapticType inserts the uppercase letter and plays the `SENT` confirmation rhythm (`[200, 100, 200, 100, 200]` ms).
   - **To cancel and try another key:** Simply touch a **different key** (which immediately cancels the previous key and plays the new key's pattern) or wait **more than 300 ms** for the pending state to reset automatically.

### Example: Typing the Word `"CAT"`

1. Touch `C` → feel dash-dot-dash-dot (`[230, 110, 70, 110, 230, 110, 70]`). Confirm it is `C`, then double-tap `C` → `"C"` is typed (+ `SENT` buzz).
2. Touch `A` → feel long vowel buzz + 1 tick (`[380, 170, 60]`). Double-tap `A` → `"CA"` is typed (+ `SENT` buzz).
3. Touch `T` → feel single 230 ms dash (`[230]`). Double-tap `T` → `"CAT"` is typed (+ `SENT` buzz).
4. Tap `SPACE` once → inserts a space and plays `[150, 120, 150]`.
5. Made a mistake? Tap `⌫` once → deletes the last character and plays `[60, 60, 60, 60, 60]`.

> [!TIP]
> **Practical Tip on Double-Tap Timing:** Because `DOUBLE_TAP_DELAY` is `300 ms`, the second tap must occur shortly after your initial touch. Once you recognize a key's location or opening pulse, perform a crisp double-tap. If you pause longer to feel a full pattern, tap once to confirm it, let the 300 ms timeout clear, and then double-tap the key you just verified.

---

## 8. Vibration Codes, Events & App-Identity Patterns

![Vibration Waveform Guide](images/vibration_waveforms_codes.png)

![Pattern Duration and Trade-off Analysis](images/code_comparison_metrics.png)

All pattern files use alternating millisecond arrays `[vibrate_ms, pause_ms, vibrate_ms, ...]`.

### A. Candidate Letter Codes (`A–Z`)

| Code | File | Strategy | Avg Duration | Min–Max Range | Min Edit Distance | Current App Status |
|---|---|---|---|---|---|---|
| **Code A** | `patterns/code_a_morse.json` | Vowels: `380 ms` buzz + `1..5` ticks (`60 ms`); Consonants: Morse (`70 ms` dot, `230 ms` dash, `110 ms` gap) | **780.8 ms** | 230–1210 ms | 1 (`B` vs `C`) | **Loaded by default** |
| **Code B** | `patterns/code_b_groups.json` | 5 group prefixes (`G1..G5`) + `250 ms` pause + `1..6` position ticks (`60 ms`) | **1131.2 ms** | 690–1710 ms | 2 (`A` vs `E`) | Available in assets |
| **Code C** | `patterns/code_c_braille.json` | Six-dot Braille time-slot rhythm (`80 ms` pulses/pauses) | **363.1 ms** | 240–480 ms | 0 (`B` vs `L`) | Available in assets |

> [!IMPORTANT]
> **Code C Note (`v0.1.0-alpha`):** In the current `code_c_braille.json` file, absent-dot pauses collapse adjacent pulses so `'B'` (`[1, 2]`) and `'L'` (`[1, 2, 3]`) share the same raw array `[80, 0, 80, 80, 80, 80]`. Use **Code A** (default) or **Code B** for daily typing until Code C column-break refinement is completed.

#### Complete Code A Reference (Default)

- **Vowels (`380 ms` buzz + `170 ms` pause + ticks):**
  - `A`: `[380, 170, 60]` (1 tick)
  - `E`: `[380, 170, 60, 90, 60]` (2 ticks)
  - `I`: `[380, 170, 60, 90, 60, 90, 60]` (3 ticks)
  - `O`: `[380, 170, 60, 90, 60, 90, 60, 90, 60]` (4 ticks)
  - `U`: `[380, 170, 60, 90, 60, 90, 60, 90, 60, 90, 60]` (5 ticks)
- **Consonants (International Morse — Dot `70 ms`, Dash `230 ms`, Gap `110 ms`):**
  - `B` `-...` | `C` `-.-.` | `D` `-..` | `F` `..-.` | `G` `--.` | `H` `....` | `J` `.---`
  - `K` `-.-` | `L` `.-..` | `M` `--` | `N` `-.` | `P` `.--.` | `Q` `--.-` | `R` `.-.`
  - `S` `...` | `T` `-` | `V` `...-` | `W` `.--` | `X` `-..-` | `Y` `-.--` | `Z` `--..`

#### Complete Code B Group Breakdown

- **G1 (`[380]` one long buzz):** `A` (1), `E` (2), `I` (3), `O` (4), `U` (5)
- **G2 (`[200, 100, 200]` two medium pulses):** `B` (1), `C` (2), `D` (3), `F` (4), `G` (5)
- **G3 (`[80, 100, 300]` short then long):** `H` (1), `J` (2), `K` (3), `L` (4), `M` (5)
- **G4 (`[300, 100, 80]` long then short):** `N` (1), `P` (2), `Q` (3), `R` (4), `S` (5)
- **G5 (`[150, 100, 150, 100, 150]` three medium pulses):** `T` (1), `V` (2), `W` (3), `X` (4), `Y` (5), `Z` (6)

### B. Keyboard Event Patterns

| Event | Trigger | Pattern Array (ms) | Total Duration | Tactile Feel |
|---|---|---|---|---|
| `space` | Tap `SPACE` | `[150, 120, 150]` | 420 ms | Two medium pulses |
| `delete` | Tap `⌫` | `[60, 60, 60, 60, 60]` | 300 ms | Three crisp quick ticks |
| `enter` | Tap `↵` | `[500]` | 500 ms | One solid long pulse |
| `error` | Error feedback | `[40, 40, 40, 40, 40, 40, 40, 40]` | 320 ms | Four rapid staccato buzzes |
| `sent` | Letter committed | `[200, 100, 200, 100, 200]` | 800 ms | Three steady confirmation pulses |

### C. App-Identity Patterns (`AppDetectionService`)

When Accessibility permission is enabled, opening any of these 10 apps automatically triggers its unique vibration signature:

| App | Android Package Name | Pattern Array (ms) | Category |
|---|---|---|---|
| **Phone** | `com.android.phone` | `[300, 150, 300, 150, 300]` | Communication |
| **Contacts** | `com.android.contacts` | `[300, 150, 300, 150, 100]` | Communication |
| **Messages** | `com.android.mms` | `[80, 100, 80, 100, 300]` | Communication |
| **WhatsApp** | `com.whatsapp` | `[80, 100, 80, 100, 400]` | Communication |
| **Chrome** | `com.android.chrome` | `[300, 100, 80, 100, 80]` | Browser |
| **Browser** | `com.android.browser` | `[300, 100, 80, 100, 150]` | Browser |
| **YouTube** | `com.google.android.youtube` | `[150, 80, 150, 80, 150]` | Media |
| **Spotify** | `com.spotify.music` | `[150, 80, 150, 80, 200]` | Media |
| **Settings** | `com.android.settings` | `[500, 200, 100]` | Utility |
| **Calculator** | `com.android.calculator2` | `[500, 200, 150]` | Utility |

---

## 9. Calibration & Learning Path

### Recommended Speed & Intensity Presets

| Skill Level | Speed Slider | Intensity Slider | Goal |
|---|---|---|---|
| **Beginner (Week 1)** | `0.50x – 0.80x` | `80% – 100%` | Clearly separate short (`60–70 ms`) vs. long (`230–380 ms`) pulses; learn vowels `A E I O U` and common consonants `T N S R H`. |
| **Intermediate (Weeks 2–4)** | `1.00x – 1.30x` | `60% – 90%` | Memorize all 26 letters and practice short words/sentences in 10–15 min sessions. |
| **Proficient (Month 2+)** | `1.50x – 2.00x` | User preference | Fast muscle-memory typing and discreet low-amplitude feedback. |

> [!NOTE]
> Take short breaks every 10–15 minutes while learning. Continuous fingertip vibration causes temporary tactile adaptation (reduced sensitivity).

---

## 10. Developer & Researcher Guide

### Switching Pattern Codes in Source (`v0.1.0-alpha`)

Currently `MainActivity.kt`, `HapticKeyboardService.kt`, and `AppDetectionService.kt` pass `"code_a_morse.json"` to `patternManager.loadPattern(...)`. To test Code B or Code C on device, update the filename passed to `loadPattern(...)` in those three classes (or copy a custom pattern file into `android-keyboard/app/src/main/assets/patterns/`).

### Validating & Analyzing Patterns with Python

```bash
cd patterns/generator
python3 pattern_generator.py ../code_a_morse.json --analyze
python3 pattern_generator.py ../code_b_groups.json --analyze
python3 pattern_generator.py ../code_c_braille.json --analyze
```

To regenerate expanded Code B letter arrays from its `groups` definition:
```bash
python3 pattern_generator.py ../code_b_groups.json --generate
```

### Running Research Study Analysis

Follow the 4-session within-subject counterbalanced study design in [experiment_protocol.md](../research/experiment/experiment_protocol.md), then run:

```bash
cd research/analysis
pip install -r requirements.txt
python3 analyze_patterns.py ../data/experiment_data.csv --output results/
```

Required CSV columns: `participant_id`, `device_model`, `code`, `session_number`, `trial_number`, `pattern_shown`, `pattern_answered`, `response_time_ms`, `timestamp`.  
Outputs: `confusion_matrix_code_*.png`, `learning_curves.png`, Friedman test statistic, and pairwise Wilcoxon signed-rank tables.

---

## 11. Troubleshooting & FAQ

- **No vibration at all when tapping keys or "Test Vibration":**
  - Turn **Battery Saver** OFF (Android suppresses background/keyboard vibrations in aggressive battery-saver modes).
  - Verify your device actually has a vibrator (`HapticEngine.isAvailable()`); many tablets omit vibration motors.
  - Check **System Settings → Sound & vibration → Touch feedback / Vibration intensity**.
- **Intensity slider says *"Intensity control not supported on this device"*:**
  - Your device's motor hardware returns `vibrator.hasAmplitudeControl() == false` (common on older ERM motors). Patterns still play accurately using timing waveforms at fixed amplitude.
- **HapticType does not appear when tapping a text field:**
  - Open HapticType → tap **ENABLE KEYBOARD** and verify the toggle is ON, then tap **SELECT KEYBOARD** and choose **HapticType Keyboard**.
  - Check Android logs while testing via USB: `adb logcat -s HapticKeyboardService HapticEngine PatternManager`.
- **Letters aren't typing when I tap once:**
  - This is intentional! **Single tap = Feel vibration**, **Double-tap within 300 ms = Type letter**. Only `SPACE`, `⌫`, and `↵` act on a single tap.
- **App-identity vibrations aren't firing when switching apps:**
  - Ensure **HapticType App Detector** is turned ON in **Settings → Accessibility**, and verify the target app's package name exists in `apps` inside `assets/patterns/code_a_morse.json`.
