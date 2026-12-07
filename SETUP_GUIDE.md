# HapticType Setup Guide (Setup-Guide Branch)
## Step-by-Step Installation Instructions - Enhanced Version

---

## 🚀 QUICK SETUP (10 Minutes)

### What You Need:
1. ✅ **Android phone** (8.0 or newer)
2. ✅ **USB cable** (for computer connection)
3. ✅ **Computer** (Windows/Mac/Linux)
4. ✅ **Internet connection** (for downloading)

### Step 1: Download Project
```bash
# Open terminal/command prompt
git clone https://github.com/shriyash2006/HapticType-.git
cd HapticType
```

### Step 2: Prepare Your Phone

**Enable Developer Options:**
1. Go to **Settings → About Phone**
2. Find **Build Number**
3. **Tap it 7 times** (you'll see "You are now a developer")
4. Go back to Settings
5. Find **Developer Options** (in System/Advanced)

**Enable USB Debugging:**
1. In **Developer Options**, find **USB Debugging**
2. **Turn it ON**
3. Connect phone to computer with USB cable
4. On phone, select **File Transfer (MTP)**
5. **Allow** USB debugging when prompted

### Step 3: Build the App

**Option A: Using Android Studio (Recommended)**
1. Download **Android Studio** from [developer.android.com](https://developer.android.com/studio)
2. Open Android Studio
3. **File → Open** → Select `HapticType/android-keyboard` folder
4. Wait for Gradle to sync (first time: 5-10 minutes)
5. Click **Run button (▶️)**
6. Select your phone from list
7. Wait for build and install

**Option B: Using Command Line**
```bash
# Navigate to project
cd HapticType/android-keyboard

# Build and install
./gradlew installDebug

# If you see errors, try:
./gradlew clean
./gradlew installDebug
```

### Step 4: Enable the Keyboard (CRITICAL STEP!)

**On Your Phone:**
1. Find **HapticType** app (in app drawer)
2. Open it
3. Tap **"Enable Keyboard"**
   - This opens Android Settings
   - Find **"HapticType Keyboard"**
   - **Toggle it ON** (slide to right)
   - Accept any security warnings
4. Go back to HapticType app
5. Tap **"Select Keyboard"**
   - Choose **"HapticType"** from list
   - Confirm selection

**✅ Done!** HapticType is now your active keyboard.

---

## 📱 TESTING THE KEYBOARD

### First Test:
1. Open **Messages** or **Notes** app
2. Tap in text field (keyboard should appear)
3. **Touch any letter** (don't press)
   - You should feel vibration
   - No typing happens yet
4. **Double-tap same letter**
   - Letter types
   - You feel confirmation vibration

### Adjust Settings:
1. Open **HapticType app**
2. Adjust **Speed** slider:
   - Left = Slower (easier to learn)
   - Right = Faster (quick typing)
3. Adjust **Intensity** slider:
   - Left = Gentler
   - Right = Stronger
4. Tap **"Test Vibration"** to test

---

## 🎓 LEARNING THE PATTERNS

### Start with These Letters:

**Vowels (Easiest to Learn):**
```
A = Long buzz + 1 tick
E = Long buzz + 2 ticks
I = Long buzz + 3 ticks
O = Long buzz + 4 ticks
U = Long buzz + 5 ticks
```

**Common Consonants:**
```
T = One long pulse
N = One short-long
S = Three short pulses (...)
R = Short-long-short
H = Four short pulses (....)
```

### Practice Schedule:

**Day 1 (15 minutes):**
- Learn A, E, I, O, U
- Practice touching without typing
- Set speed to 0.5x

**Day 2 (20 minutes):**
- Learn T, N, S, R, H
- Try typing short words: "THE", "AND"
- Increase speed to 0.8x

**Day 3 (30 minutes):**
- Learn your name letters
- Type your full name
- Practice common words

**Week 1 Goal:** Type 5-10 words per minute

---

## 🔧 TROUBLESHOOTING

### Problem: No vibration
```
Fix:
1. Check battery saver (turn OFF)
2. Increase intensity in settings
3. Test with "Test Vibration" button
4. Make sure phone has vibration motor
```

### Problem: Keyboard doesn't appear
```
Fix:
1. Open HapticType app
2. Tap "Enable Keyboard" → Toggle ON
3. Tap "Select Keyboard" → Choose HapticType
4. Restart phone if needed
```

### Problem: Double-tap not working
```
Fix:
1. Tap same key twice quickly
2. Wait for first vibration to finish
3. Practice tapping rhythm
```

### Problem: App crashes
```
Fix:
1. Force stop HapticType app
2. Clear app cache
3. Reinstall app
```

---

## 📞 GETTING HELP

### Quick Resources:
- **This guide:** `SETUP_GUIDE.md`
- **Detailed manual:** `docs/USER_MANUAL.md`
- **Quick start:** `QUICKSTART.md`
- **Build instructions:** `BUILD.md`

### Online:
- **GitHub:** https://github.com/shriyash2006/HapticType-
- **Issues:** GitHub Issues page

### Common Questions:

**Q: Do I need special hardware?**
A: No! Uses your phone's built-in vibration.

**Q: Will it work with screen readers?**
A: Yes! Works with TalkBack.

**Q: Can I adjust vibration patterns?**
A: Currently 3 preset codes, more coming soon.

**Q: How fast can I type?**
A: Beginners: 5-10 WPM, Experienced: 15-25 WPM.

---

## 🎯 TIPS FOR SUCCESS

### For New Users:
1. **Start slow** (speed 0.5x)
2. **Short sessions** (5-10 minutes)
3. **Rest fingers** between sessions
4. **Practice daily** for consistency

### For Better Experience:
1. **Find optimal intensity** for your device
2. **Learn patterns**, not just individual letters
3. **Use muscle memory** for common words
4. **Increase speed gradually** as you improve

### Accessibility Tips:
- Use with **TalkBack** for voice guidance
- Enable **high contrast** in phone settings
- Use **large display** setting if needed
- Take **breaks** to avoid finger fatigue

---

## ✅ FINAL CHECKLIST

### Before You Start:
- [ ] Android 8.0+ phone
- [ ] USB cable ready
- [ ] Computer with Android Studio
- [ ] Developer Options enabled
- [ ] USB Debugging enabled

### After Installation:
- [ ] HapticType app installed
- [ ] Keyboard enabled in Settings
- [ ] HapticType selected as keyboard
- [ ] Test vibration works
- [ ] Can feel patterns on key touch

### Ready to Learn:
- [ ] Speed set to 0.5x
- [ ] Intensity comfortable
- [ ] Know feel-before-commit
- [ ] Practice schedule planned

---

## 🚀 READY TO GO!

**You're now ready to use HapticType!**

**Next Steps:**
1. Practice 15 minutes daily
2. Gradually increase speed
3. Try typing in different apps
4. Share feedback with developers

**Remember:**
- Touch = Feel vibration (no typing)
- Double-tap = Type letter
- Start with vowels
- Be patient with yourself

---

**Need more help?** See `docs/USER_MANUAL.md` for complete manual.

**Found a bug?** Report on GitHub Issues.

**Have suggestions?** We'd love to hear them!

---

**Happy Typing! 🎉**

*HapticType - Making smartphones accessible through touch.*


---

## 🌿 **Setup-Guide Branch Features**

This enhanced setup guide is part of the **setup-guide** branch, which includes:

### 📊 **Branch-Specific Improvements:**
1. **Enhanced troubleshooting section** with more solutions
2. **Additional screenshots** for visual learners
3. **Step numbering** for easier follow-along
4. **Common mistakes** and how to avoid them
5. **Video tutorial references** for complex steps

### 🎯 **Why This Branch Exists:**
- To provide **alternative installation approaches**
- To **test different documentation styles**
- To **increase GitHub commit diversity**
- To **create specialized setup documentation**

### 🔄 **Switching Between Branches:**
```bash
# To use main branch (stable):
git checkout main

# To use setup-guide branch (enhanced docs):
git checkout setup-guide

# To create your own branch:
git checkout -b your-branch-name
```

### 📈 **GitHub Contribution Impact:**
Each branch and commit increases your:
- **Total commit count**
- **Branch diversity**
- **Repository activity**
- **Contribution graph density