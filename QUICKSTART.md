# HapticType Quick Start Guide

Get up and running with HapticType in 10 minutes.

## Prerequisites

- **Android Studio** Arctic Fox or later
- **Physical Android device** running Android 8.0+ (API 26+)
  - ⚠️ Emulator vibration is not reliable - use real device!
- **USB cable** for device connection
- **JDK 17**

## Step 1: Open the Project

```bash
cd HapticType/android-keyboard
```

Open this directory in Android Studio:
- `File` → `Open` → Select `android-keyboard` folder
- Wait for Gradle sync to complete

## Step 2: Connect Your Device

1. Enable **Developer Options** on your Android device:
   - `Settings` → `About Phone` → Tap `Build Number` 7 times

2. Enable **USB Debugging**:
   - `Settings` → `Developer Options` → Turn on `USB Debugging`

3. Connect device via USB and authorize computer

4. Verify device is connected:
   ```bash
   adb devices
   ```
   Should show your device listed

## Step 3: Build and Install

In Android Studio:
1. Select your device from the device dropdown (top toolbar)
2. Click the green **Run** button (▶️)
3. App will build and install on your device

Or via command line:
```bash
./gradlew installDebug
```

## Step 4: Enable the Keyboard

On your Android device:

1. **Open HapticType app** (look for the icon in app drawer)

2. **Tap "Enable Keyboard"**
   - This opens Android Settings
   - Find "HapticType Keyboard" and toggle it ON
   - Confirm any security warnings

3. **Go back to HapticType app**

4. **Tap "Select Keyboard"**
   - Choose "HapticType" from the list

## Step 5: Test It!

1. **In HapticType app**, tap "Test Vibration (Letter A)"
   - You should feel the pattern for letter A

2. **Open any app with text input** (Messages, Notes, etc.)

3. **Tap in a text field**
   - HapticType keyboard should appear

4. **Touch a key** (don't press)
   - Feel the vibration pattern

5. **Double-tap the same key**
   - The letter is typed!

## Understanding the Interaction

### Feel-Before-Commit
- **Single touch:** Feel the pattern (no typing yet)
- **Double-tap:** Commit the letter to text

This lets you explore keys without accidentally typing.

### Special Keys
- **SPACE:** Single tap (plays space pattern)
- **DELETE:** Single tap (plays delete pattern)  
- **ENTER:** Single tap (plays enter pattern)

## Adjust Settings

In HapticType app:

### Speed
- Drag the **Speed** slider
  - Left = Slower (more time to identify)
  - Right = Faster (quicker typing)
- Start slow while learning!

### Intensity
- Drag the **Intensity** slider
  - Left = Gentler vibration
  - Right = Stronger vibration
- Note: Only works on devices with amplitude control

## Learning the Patterns

### Current Code: A (Morse-based)

**Vowels** = Long buzz + ticks
- A = Long buzz + 1 tick
- E = Long buzz + 2 ticks
- I = Long buzz + 3 ticks
- O = Long buzz + 4 ticks
- U = Long buzz + 5 ticks

**Consonants** = Morse code
- T = One long pulse (dash)
- E = One short pulse (dot)  
- S = Three short pulses (...)
- H = Four short pulses (....)
- And so on...

### Learning Tips
1. Start with common letters: E, T, A, O, I, N, S
2. Practice in short 5-minute sessions
3. Use slow speed initially
4. Try typing your name
5. Gradually increase speed

## Troubleshooting

### Vibration doesn't work
- ✅ Check battery saver mode (may limit vibration)
- ✅ Test with simple vibration: tap "Test Vibration" button
- ✅ Try different intensity levels
- ✅ Verify device has vibrator (some tablets don't)

### Keyboard doesn't appear
- ✅ Make sure keyboard is enabled in Settings
- ✅ Make sure HapticType is selected as input method
- ✅ Try restarting the app
- ✅ Check Logcat for errors:
  ```bash
  adb logcat -s HapticKeyboardService
  ```

### Double-tap not working
- ✅ Tap the same key twice quickly
- ✅ Wait for first vibration to finish
- ✅ Try different tapping rhythm
- ✅ Check if touch screen is responsive

### Patterns feel unclear
- ✅ **Slow down:** Decrease speed setting
- ✅ **Increase intensity:** If device supports it
- ✅ **Rest your finger:** Fatigue reduces sensitivity
- ✅ **Try different device:** ERM vs LRA motors feel different

## Next Steps

### For Users
- ✨ Practice typing common words
- 📖 Learn all 26 letter patterns
- ⚙️ Find your optimal speed/intensity
- 💬 Provide feedback on usability

### For Developers
- 📖 Read `docs/DEVELOPMENT.md`
- 🔍 Explore the codebase
- 🧪 Run pattern analysis tools
- 🤝 Contribute improvements

### For Researchers
- 📖 Read `SKILL.md` for research methodology
- 📊 Review `research/experiment/experiment_protocol.md`
- 🐍 Try analysis tools in `research/analysis/`
- 📝 Suggest study improvements

## Pattern Analysis (Optional)

Want to see pattern statistics?

```bash
cd patterns/generator

# Analyze Code A
python3 pattern_generator.py ../code_a_morse.json --analyze

# Analyze Code B
python3 pattern_generator.py ../code_b_groups.json --analyze

# Analyze Code C
python3 pattern_generator.py ../code_c_braille.json --analyze
```

Shows:
- Average pattern duration
- Min/max durations
- Edit distance between patterns
- Validation warnings

## Getting Help

- 📖 **Full docs:** See `docs/` directory
- 🐛 **Found a bug?** Check GitHub Issues
- 💡 **Have an idea?** Open a feature request
- 🤝 **Want to contribute?** See `docs/DEVELOPMENT.md`

## What's Next?

This is an **alpha version** focused on core functionality. Coming soon:

- 🎓 **Training mode** with quiz and progress tracking
- 📱 **More pattern codes** to choose from
- 🌐 **Multi-language support**
- 📊 **Research study** with real users
- 🚀 **Play Store release**

---

**Enjoy exploring haptic typing!** 🎉

Remember: This is a research project aimed at improving accessibility. Your feedback helps shape the future of the technology.
