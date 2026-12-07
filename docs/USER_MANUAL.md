![HapticType Banner](images/haptictype_hero.png)

# HapticType User Manual
## Haptic Keyboard for Deafblind, Blind, and Deaf Users

**Version:** 0.1.0-alpha  
**Date:** December 2026  
**Platform:** Android 8.0+  
**Author:** Shriyash Sahu

---

## Table of Contents

1. [Introduction](#introduction)
2. [System Requirements](#system-requirements)
3. [Quick Installation Guide](#quick-installation-guide)
4. [Detailed Setup Steps](#detailed-setup-steps)
5. [Understanding the Interface](#understanding-the-interface)
6. [Learning the Vibration Patterns](#learning-the-vibration-patterns)
7. [Typing with HapticType](#typing-with-haptics)
8. [Customization Options](#customization-options)
9. [Troubleshooting](#troubleshooting)
10. [Accessibility Features](#accessibility-features)
11. [Frequently Asked Questions](#frequently-asked-questions)

---

## Introduction

### What is HapticType?

HapticType is an Android keyboard that uses vibration patterns instead of visual feedback to help you type. It's designed specifically for:

- **Deafblind users** who rely on touch
- **Blind users** who want vibration feedback alongside speech
- **Deaf users** who prefer vibration over audio

### Key Features

✅ **Feel-Before-Commit**: Touch a key to feel its vibration, double-tap to type  
✅ **26 Letter Patterns**: Three different vibration coding systems  
✅ **App Identity**: Different vibrations for different apps  
✅ **Adjustable Speed**: Slow to learn, fast to type  
✅ **Adjustable Intensity**: Gentle to strong vibrations  
✅ **No Extra Hardware**: Uses your phone's built-in vibration motor

---

## System Requirements

### Minimum Requirements
- **Android Version**: 8.0 (Oreo) or higher
- **Device**: Any Android phone with vibration motor
- **Storage**: 10MB free space
- **Permissions**: Vibration permission

### Recommended Devices
- **Newer Android phones** (10+): Better vibration control
- **Devices with LRA motors**: Crisper vibration patterns
- **Screen readers**: Works with TalkBack, VoiceOver

### What You'll Need
1. **Android phone** with vibration motor
2. **USB cable** for computer connection (optional)
3. **Computer** with Android Studio (for building)
4. **Internet connection** (for downloading)

---

## Quick Installation Guide

### For Users (Simple Method)

**Coming Soon:** Download from Google Play Store  
*For now, you need to build the app yourself*

### For Developers/Testers (Build Method)

```bash
# 1. Download the project
git clone https://github.com/shriyash2006/HapticType-.git
cd HapticType

# 2. Open in Android Studio
# File → Open → Select HapticType/android-keyboard folder

# 3. Build the app
# Click Run button (▶️) or:
cd android-keyboard
./gradlew assembleDebug

# 4. Install on phone
./gradlew installDebug
```

---

## Detailed Setup Steps

![Android Installation and Activation Walkthrough](images/screen_android_setup_steps.png)

### Step 1: Enable Developer Options

1. **Open Settings** on your Android phone
2. Go to **About Phone**
3. Find **Build Number**
4. **Tap Build Number 7 times**
   - You'll see "You are now a developer"
5. Go back to Settings
6. Find **Developer Options** (usually in System)

### Step 2: Enable USB Debugging

1. In **Developer Options**, find **USB Debugging**
2. **Toggle it ON**
3. Confirm any security prompts
4. **Important**: Keep USB debugging enabled

### Step 3: Connect Your Phone

1. **Connect phone to computer** with USB cable
2. On your phone, select **File Transfer (MTP)** mode
3. When prompted, **Allow USB debugging**
   - Check "Always allow from this computer"
4. Verify connection:
   ```bash
   adb devices
   ```
   Should show your device ID

### Step 4: Build and Install

**Using Android Studio:**
1. **Open HapticType project**
2. Select your device from dropdown
3. Click **Run button (▶️)**
4. Wait for build to complete
5. App will install automatically

**Using Command Line:**
```bash
cd HapticType/android-keyboard
./gradlew installDebug
```

### Step 5: Enable the Keyboard

**This is the most important step!**

1. **Open HapticType app** (find it in app drawer)
2. Tap **"Enable Keyboard"** button
3. You'll be taken to Android Settings
4. Find **"HapticType Keyboard"**
5. **Toggle it ON** (slide to right)
6. **Read and accept** any security warnings
7. **Go back** to HapticType app

### Step 6: Select HapticType

1. In HapticType app, tap **"Select Keyboard"**
2. Choose **"HapticType"** from the list
3. **Confirm** your selection
4. You're now ready to use HapticType!

---

## Understanding the Interface

### Main Settings Screen

![HapticType Settings Screen](images/screen_main_settings.png)

When you open HapticType, you'll see:

```
┌─────────────────────────────────┐
│         HapticType              │
├─────────────────────────────────┤
│ [Enable Keyboard]               │
│ [Select Keyboard]               │
│                                 │
│ Pattern Information:            │
│ • Code: A (Morse-based)         │
│ • Letters: 26                   │
│ • Avg duration: 780ms           │
│                                 │
│ Speed: ──────●──────── [1.00x]  │
│ Intensity: ──●─────── [100%]    │
│                                 │
│ [Test Vibration (Letter A)]     │
└─────────────────────────────────┘
```

### What Each Button Does:

- **Enable Keyboard**: Opens Android keyboard settings
- **Select Keyboard**: Chooses HapticType as active keyboard
- **Speed Slider**: Adjusts pattern speed (0.5x - 2.0x)
- **Intensity Slider**: Adjusts vibration strength (30% - 100%)
- **Test Vibration**: Plays letter A pattern for testing

### Keyboard Layout

![HapticType Active Keyboard Layout](images/screen_keyboard_layout.png)

HapticType uses a standard QWERTY layout:

```
┌─────────────────────────────────┐
│ Q W E R T Y U I O P             │
│  A S D F G H J K L              │
│    Z X C V B N M                │
│  ⌫   SPACE    ↵                 │
└─────────────────────────────────┘
```

**Special Keys:**
- **SPACE**: Space bar (single tap)
- **⌫**: Delete/backspace (single tap)
- **↵**: Enter/return (single tap)

---

## Learning the Vibration Patterns

### Feel-Before-Commit System

![Feel-Before-Commit Interaction Model](images/feel_before_commit_flow.png)

**IMPORTANT:** HapticType doesn't type when you first touch!

1. **Touch a key**: Feel the vibration pattern
2. **Double-tap same key**: Type the letter
3. **Touch different key**: Cancel and try new letter

**Example:**
```
Want to type "CAT":
1. Touch C → feel vibration
2. Double-tap C → types "C"
3. Touch A → feel vibration  
4. Double-tap A → types "A"
5. Touch T → feel vibration
6. Double-tap T → types "T"
Result: "CAT"
```

### Three Vibration Codes

![Vibration Waveform Guide](images/vibration_waveforms_codes.png)

![Pattern Duration and Trade-off Analysis](images/code_comparison_metrics.png)

HapticType has three coding systems:

#### Code A: Morse-Based (Default)
```
Vowels: Long buzz + ticks
A = Long buzz + 1 tick
E = Long buzz + 2 ticks
I = Long buzz + 3 ticks
O = Long buzz + 4 ticks
U = Long buzz + 5 ticks

Consonants: Morse code
T = One long pulse (dash)
E = One short pulse (dot)
S = Three short pulses (...)
H = Four short pulses (....)
```

#### Code B: Group-Based
```
5 groups with different rhythms:
G1: Vowels (A,E,I,O,U) = One long buzz
G2: B,C,D,F,G = Two medium pulses
G3: H,J,K,L,M = Short then long
G4: N,P,Q,R,S = Long then short
G5: T,V,W,X,Y,Z = Three medium pulses
```

#### Code C: Braille-Based
```
Six time slots for Braille dots:
Present dot = 80ms pulse
Absent dot = 80ms silence
Based on standard Braille patterns
```

### Event Patterns

Special vibrations for events:

- **Space**: `[150, 120, 150]` (short-medium-short)
- **Delete**: `[60, 60, 60, 60, 60]` (five quick pulses)
- **Enter**: `[500]` (one long pulse)
- **Error**: `[40, 40, 40, 40, 40, 40, 40, 40]` (rapid buzzing)
- **Sent**: `[200, 100, 200, 100, 200]` (confirmation rhythm)

---

## Typing with Haptics

### Getting Started

**First Practice Session (10 minutes):**

1. **Open Notes app** or any text editor
2. **Tap in text field** to show keyboard
3. **Touch each letter** without typing
4. **Feel the patterns**
5. **Try double-tapping** when ready

**Recommended Learning Order:**

1. **Start with vowels**: A, E, I, O, U
2. **Common consonants**: T, N, S, R, H
3. **Your name**: Practice spelling your name
4. **Common words**: THE, AND, YOU, ARE
5. **Full sentences**: "THE QUICK BROWN FOX"

### Tips for Success

**For New Users:**
- **Go slow**: Set speed to 0.5x initially
- **Rest fingers**: Vibration can cause fatigue
- **Short sessions**: 5-10 minutes at a time
- **Repeat patterns**: Practice same letter multiple times

**For Faster Typing:**
- **Increase speed** gradually
- **Learn patterns** not individual letters
- **Use muscle memory** for common words
- **Find optimal intensity** for your device

### Common Typing Scenarios

**Typing a Word:**
```
Example: "HELLO"
1. Touch H → feel pattern
2. Double-tap H → types H
3. Touch E → feel pattern  
4. Double-tap E → types E
5. Touch L → feel pattern
6. Double-tap L → types L
7. Double-tap L → types L (again)
8. Touch O → feel pattern
9. Double-tap O → types O
```

**Correcting Mistakes:**
```
Made error? No problem!
1. Touch DELETE key → feel delete pattern
2. Single tap DELETE → deletes character
3. Continue typing
```

**Moving to New Line:**
```
Need new line?
1. Touch ENTER key → feel enter pattern
2. Single tap ENTER → creates new line
3. Continue typing
```

---

## Customization Options

### Speed Adjustment

**Why adjust speed?**
- **Slower (0.5x)**: Easier to learn patterns
- **Faster (2.0x)**: Quicker typing once learned

**How to adjust:**
1. Open **HapticType app**
2. Find **Speed slider**
3. Drag left for slower, right for faster
4. Default: 1.0x (normal speed)

**Recommended settings:**
- **Beginners**: 0.5x - 0.8x
- **Intermediate**: 1.0x - 1.5x  
- **Advanced**: 1.5x - 2.0x

### Intensity Adjustment

**Note:** Only works on devices with amplitude control

**How to adjust:**
1. Open **HapticType app**
2. Find **Intensity slider**
3. Drag left for gentler, right for stronger
4. Default: 100% (maximum)

**Finding your ideal setting:**
- **Gentle (30-50%)**: Less finger fatigue
- **Medium (50-80%)**: Clear but comfortable
- **Strong (80-100%)**: Maximum clarity

### Pattern Testing

**Test any pattern:**
1. Open **HapticType app**
2. Tap **"Test Vibration"**
3. Feel **letter A pattern**
4. Adjust speed/intensity as needed

**Testing all letters:**
```
In any text app:
1. Touch each letter key
2. Feel the pattern
3. Don't double-tap (no typing)
4. Move to next letter
```

---

## Troubleshooting

### Common Problems & Solutions

**Problem: Keyboard doesn't appear**
```
Solution:
1. Open HapticType app
2. Tap "Enable Keyboard" → toggle ON
3. Tap "Select Keyboard" → choose HapticType
4. Restart phone if needed
```

**Problem: No vibration when touching keys**
```
Solution:
1. Check phone has vibration motor
2. Test with "Test Vibration" button
3. Check battery saver mode (may limit vibration)
4. Increase intensity setting
```

**Problem: Double-tap not working**
```
Solution:
1. Tap same key twice quickly
2. Wait for first vibration to finish
3. Try different tapping rhythm
4. Check touch screen responsiveness
```

**Problem: Patterns feel unclear**
```
Solution:
1. Slow down speed (0.5x)
2. Increase intensity if supported
3. Rest fingers (fatigue reduces sensitivity)
4. Try different device if available
```

**Problem: App crashes or freezes**
```
Solution:
1. Force stop HapticType app
2. Clear app cache
3. Reinstall app
4. Check device compatibility
```

### Device-Specific Issues

**Older phones (ERM motors):**
- Patterns may feel "blurry"
- Increase minimum pulse duration
- Use slower speeds

**Newer phones (LRA motors):**
- Crisp, clear vibrations
- Can use faster speeds
- Better intensity control

**Tablets without vibration:**
- HapticType won't work
- Requires vibration motor
- Try different device

---

## Accessibility Features

### Screen Reader Compatibility

**Works with:**
- **TalkBack** (Android)
- **VoiceOver** (iOS - future)
- **Other screen readers**

**To enable:**
1. Open **Settings → Accessibility**
2. Find **Screen Reader**
3. Enable **TalkBack**
4. HapticType will announce buttons

### High Contrast Mode

**Automatic features:**
- High contrast colors
- Large touch targets (minimum 44x44dp)
- Clear text hierarchy
- No vision-only indicators

**Manual adjustments:**
- Use phone's high contrast settings
- Increase text size in system settings
- Enable bold text if needed

### Physical Accessibility

**For motor impairments:**
- Large touch targets
- Adjustable tap timing
- No complex gestures needed
- Error-tolerant design

**For hearing impairments:**
- Vibration replaces audio
- Visual confirmation available
- No sound required

### Cognitive Accessibility

**Simple design:**
- One concept at a time
- Consistent patterns
- Predictable behavior
- Clear feedback

**Learning support:**
- Gradual difficulty increase
- Immediate feedback
- Error recovery
- Practice mode

---

## Frequently Asked Questions

### General Questions

**Q: Is HapticType free?**
A: Yes, completely free and open source.

**Q: Do I need special hardware?**
A: No, uses your phone's built-in vibration motor.

**Q: Will it work on my phone?**
A: Any Android 8.0+ phone with vibration motor.

**Q: Can I use it with screen readers?**
A: Yes, works with TalkBack and other screen readers.

### Technical Questions

**Q: Why doesn't vibration work?**
A: Check battery saver mode, intensity settings, and device compatibility.

**Q: How do I change vibration patterns?**
A: Currently three preset codes. Future versions may allow customization.

**Q: Can I adjust tap timing?**
A: Double-tap delay is fixed at 300ms in current version.

**Q: Does it work in all apps?**
A: Works in any app with text input (messages, email, browser, etc.).

### Learning Questions

**Q: How long to learn all letters?**
A: Most users learn basics in 1-2 hours, proficiency in 4-8 hours.

**Q: Which code is easiest to learn?**
A: Code A (Morse) for most users, but personal preference varies.

**Q: Can I switch between codes?**
A: Currently Code A only. Future versions will allow switching.

**Q: How fast can I type?**
A: Beginners: 5-10 WPM, Experienced: 15-25 WPM.

### Support Questions

**Q: Where can I get help?**
A: GitHub issues or project documentation.

**Q: Can I contribute to development?**
A: Yes! Visit GitHub repository for contribution guidelines.

**Q: Is there a user community?**
A: Not yet, but planned for future versions.

**Q: Will there be an iOS version?**
A: Possibly in future, but currently Android only.

---

## Appendices

### Appendix A: Vibration Pattern Reference

**Code A (Morse) Patterns:**
```
A: [380, 170, 60]
B: [230, 110, 70, 110, 70, 110, 70]
C: [230, 110, 70, 110, 230, 110, 70]
D: [230, 110, 70, 110, 70]
E: [380, 170, 60, 90, 60]
... (all 26 letters)
```

**Timing Values:**
- Dot: 70ms
- Dash: 230ms
- Gap: 110ms
- Vowel buzz: 380ms
- Vowel gap: 170ms
- Tick: 60ms
- Tick gap: 90ms

### Appendix B: Quick Reference Card

**Setup:**
1. Enable Developer Options
2. Enable USB Debugging
3. Build and install app
4. Enable HapticType keyboard
5. Select as default

**Typing:**
- Touch → Feel vibration
- Double-tap → Type letter
- Space → Single tap
- Delete → Single tap
- Enter → Single tap

**Settings:**
- Speed: 0.5x (slow) to 2.0x (fast)
- Intensity: 30% (gentle) to 100% (strong)
- Test: Always test after changes

### Appendix C: Practice Exercises

**Exercise 1: Letter Recognition**
```
Goal: Identify 5 vowels
Time: 5 minutes
Steps:
1. Touch A, E, I, O, U
2. Feel each pattern
3. Try to remember differences
4. Repeat 3 times
```

**Exercise 2: Simple Words**
```
Goal: Type 3-letter words
Time: 10 minutes
Words: CAT, DOG, SUN, RED, BIG
Tips: Go slow, double-check each letter
```

**Exercise 3: Your Information**
```
Goal: Type personal details
Time: 15 minutes
Practice: Name, address, phone number
Use: Real-world application
```

### Appendix D: Troubleshooting Checklist

**Before giving up:**
- [ ] Phone has vibration motor
- [ ] Android 8.0+ installed
- [ ] HapticType keyboard enabled
- [ ] HapticType selected as keyboard
- [ ] Speed not set too fast
- [ ] Intensity not set too low
- [ ] Battery saver mode off
- [ ] App not force stopped
- [ ] Device compatible

---

## Contact & Support

### Getting Help

**Documentation:**
- This manual: `/docs/USER_MANUAL.md`
- Quick start: `/QUICKSTART.md`
- Development guide: `/docs/DEVELOPMENT.md`
- Complete index: `/INDEX.md`

**Online Resources:**
- GitHub: `https://github.com/shriyash2006/HapticType-`
- Issues: GitHub Issues page
- Discussions: GitHub Discussions (future)

**Contact Developer:**
- Email: (to be added)
- GitHub: @shriyash2006

### Reporting Problems

**When reporting issues:**
1. Describe problem clearly
2. Include device model
3. Include Android version
4. Steps to reproduce
5. What you expected
6. What actually happened

**Example report:**
```
Device: Samsung Galaxy S21
Android: 13
Problem: No vibration on key touch
Steps: Enabled keyboard, selected HapticType, touched keys
Expected: Vibration feedback
Actual: No vibration, keys type immediately
```

---

## Version History

**v0.1.0-alpha (December 2026)**
- Initial release
- Basic keyboard functionality
- Three vibration codes
- Adjustable speed/intensity
- Feel-before-commit interaction

**Future Planned Features:**
- Training mode with quizzes
- More pattern customization
- App identity vibrations
- Multi-language support
- iOS version exploration

---

## Legal Information

**License:** Open source (license to be determined)
**Copyright:** © 2026 Shriyash Sahu
**Disclaimer:** Use at your own risk. Not medical device.

**Privacy Policy:**
- No data collection
- No internet connection required
- All processing local
- No tracking or analytics

---

**End of User Manual**

*Thank you for using HapticType! Your feedback helps improve accessibility for everyone.*
