# HapticType: Complete Documentation Index

**Quick navigation to all project documentation and resources.**

---

## 🚀 Getting Started (Start Here!)

### For New Users
1. **[docs/DOCUMENTATION.md](docs/DOCUMENTATION.md)** - Complete illustrated documentation (with screenshots, workflows & waveforms)
2. **[docs/USE_CASES.md](docs/USE_CASES.md)** - Detailed use cases, accessibility scenarios & deployment profiles
3. **[README.md](README.md)** - Project overview and introduction
4. **[QUICKSTART.md](QUICKSTART.md)** - Get up and running in 10 minutes
5. **[Installation Guide](QUICKSTART.md#step-4-enable-the-keyboard)** - Enable the keyboard on your device

### For Developers
1. **[BUILD.md](BUILD.md)** - Build from source
2. **[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)** - Architecture and development guide
3. **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - What's been built

### For Researchers
1. **[SKILL.md](SKILL.md)** - Research methodology and decision log
2. **[research/experiment/experiment_protocol.md](research/experiment/experiment_protocol.md)** - Study procedure
3. **[research/analysis/analyze_patterns.py](research/analysis/analyze_patterns.py)** - Analysis tools

---

## 📚 Main Documentation

### Project Overview
- **[README.md](README.md)** - Project introduction, features, quick start
- **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - Complete build summary and statistics
- **[docs/PROJECT_OVERVIEW.md](docs/PROJECT_OVERVIEW.md)** - Detailed architecture and design
- **[STATUS.md](STATUS.md)** - Current implementation status and checklist
- **[CHANGELOG.md](CHANGELOG.md)** - Version history and changes

### Getting Started
- **[QUICKSTART.md](QUICKSTART.md)** - 10-minute setup guide for users
- **[BUILD.md](BUILD.md)** - Build, test, and deployment instructions
- **[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)** - Developer guide and architecture

### Research Documentation
- **[SKILL.md](SKILL.md)** - Research overview, methodology, decision log
- **[research/experiment/experiment_protocol.md](research/experiment/experiment_protocol.md)** - Complete study procedure
- **[research/analysis/README.md](#)** *(to be created)* - Analysis tools guide

---

## 🎼 Pattern System

### Pattern Definitions
- **[patterns/patterns_schema.json](patterns/patterns_schema.json)** - JSON schema for pattern files
- **[patterns/code_a_morse.json](patterns/code_a_morse.json)** - Code A: Morse-based patterns
- **[patterns/code_b_groups.json](patterns/code_b_groups.json)** - Code B: Group-based patterns
- **[patterns/code_c_braille.json](patterns/code_c_braille.json)** - Code C: Braille-based patterns

### Pattern Tools
- **[patterns/generator/pattern_generator.py](patterns/generator/pattern_generator.py)** - Generate and analyze patterns

**Usage:**
```bash
cd patterns/generator
python3 pattern_generator.py ../code_a_morse.json --analyze
```

---

## 📱 Android Application

### Source Code Structure

#### Main Classes
- **[HapticKeyboardService.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/HapticKeyboardService.kt)** - Main keyboard service
- **[MainActivity.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/MainActivity.kt)** - Settings UI

#### Core Engine
- **[HapticEngine.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/core/HapticEngine.kt)** - Vibration playback
- **[PatternManager.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/core/PatternManager.kt)** - Pattern loading and access

#### Models
- **[VibrationPattern.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/models/VibrationPattern.kt)** - Data models

#### Accessibility
- **[AppDetectionService.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/accessibility/AppDetectionService.kt)** - App detection service

### Configuration Files
- **[AndroidManifest.xml](android-keyboard/app/src/main/AndroidManifest.xml)** - App manifest
- **[build.gradle.kts](android-keyboard/app/build.gradle.kts)** - App build configuration
- **[settings.gradle.kts](android-keyboard/settings.gradle.kts)** - Project settings
- **[proguard-rules.pro](android-keyboard/app/proguard-rules.pro)** - Code optimization rules

### Resources
- **[res/layout/activity_main.xml](android-keyboard/app/src/main/res/layout/activity_main.xml)** - Main UI layout
- **[res/values/strings.xml](android-keyboard/app/src/main/res/values/strings.xml)** - Text resources
- **[res/values/colors.xml](android-keyboard/app/src/main/res/values/colors.xml)** - Color definitions
- **[res/values/themes.xml](android-keyboard/app/src/main/res/values/themes.xml)** - App theme
- **[res/xml/method.xml](android-keyboard/app/src/main/res/xml/method.xml)** - Keyboard configuration
- **[res/xml/accessibility_service_config.xml](android-keyboard/app/src/main/res/xml/accessibility_service_config.xml)** - Accessibility config

---

## 🔬 Research Tools

### Analysis Scripts
- **[research/analysis/analyze_patterns.py](research/analysis/analyze_patterns.py)** - Statistical analysis tool
- **[research/analysis/requirements.txt](research/analysis/requirements.txt)** - Python dependencies

**Usage:**
```bash
cd research/analysis
pip install -r requirements.txt
python analyze_patterns.py ../data/experiment_data.csv --output results/
```

### Study Materials
- **[research/experiment/experiment_protocol.md](research/experiment/experiment_protocol.md)** - Complete study procedure
- **[research/data/.gitkeep](research/data/.gitkeep)** - Data directory (CSV files go here)

---

## 🎯 Key Concepts

### Feel-Before-Commit Interaction
1. **Touch a key** → Feel its vibration pattern
2. **Double-tap** → Commit the character
3. No accidental typing while exploring

**Documentation:** See [QUICKSTART.md § Understanding the Interaction](QUICKSTART.md#understanding-the-interaction)

### Three Vibration Codes

| Code | Type | Avg Duration | Description |
|------|------|--------------|-------------|
| **A** | Morse | 780.8ms | Vowels + Morse consonants (default) |
| **B** | Groups | 1131.2ms | 5 groups + position count |
| **C** | Braille | 363.1ms | Six-dot rhythm patterns |

**Documentation:** See [SKILL.md § Candidate Codes](SKILL.md#4-candidate-codes)

### Research Questions

**RQ1:** Pattern identification accuracy?  
**RQ2:** Which grouping is learned fastest?  
**RQ3:** Most confused letter pairs?  
**RQ4:** App vs letter distinction?  
**RQ5:** Cross-device performance?

**Documentation:** See [SKILL.md § Research Purpose](SKILL.md#2-research-purpose)

---

## 🛠️ Common Tasks

### Build the App
```bash
cd android-keyboard
./gradlew assembleDebug
```
**Guide:** [BUILD.md § Quick Build](BUILD.md#quick-build)

### Install on Device
```bash
./gradlew installDebug
```
**Guide:** [BUILD.md § Development Build](BUILD.md#development-build)

### Analyze Patterns
```bash
cd patterns/generator
python3 pattern_generator.py ../code_a_morse.json --analyze
```
**Guide:** [QUICKSTART.md § Pattern Analysis](QUICKSTART.md#pattern-analysis-optional)

### Run Research Analysis
```bash
cd research/analysis
python analyze_patterns.py data.csv --output results/
```
**Guide:** [BUILD.md § Research Data Analysis](BUILD.md#research-data-analysis)

### View Logs
```bash
adb logcat -s HapticKeyboardService HapticEngine PatternManager
```
**Guide:** [docs/DEVELOPMENT.md § Debugging](docs/DEVELOPMENT.md#debugging)

---

## 📋 Checklists

### Testing Checklist
See [STATUS.md § Testing Status](STATUS.md#-testing-status) for complete manual testing checklist

### Implementation Status
See [STATUS.md § Overall Progress](STATUS.md#-overall-progress) for feature completion status

### Deployment Checklist
See [BUILD.md § Release Build](BUILD.md#release-build) for release preparation steps

---

## 🎓 Learning Resources

### Understanding the Codebase
1. Start with [docs/DEVELOPMENT.md § Project Architecture](docs/DEVELOPMENT.md#project-architecture)
2. Review [docs/PROJECT_OVERVIEW.md § Core Components](docs/PROJECT_OVERVIEW.md#core-components)
3. Read inline KDoc comments in source files

### Understanding the Research
1. Read [SKILL.md § Research Purpose](SKILL.md#2-research-purpose)
2. Review [experiment_protocol.md](research/experiment/experiment_protocol.md)
3. Examine pattern analysis tools

### Understanding Haptic Design
1. Read [SKILL.md § Haptic Design Principles](SKILL.md#3-haptic-design-principles-android)
2. Review pattern definitions in JSON files
3. Test patterns on physical devices

---

## 🔍 Find Something Specific

### Looking for...

**How to enable the keyboard?**  
→ [QUICKSTART.md § Step 4](QUICKSTART.md#step-4-enable-the-keyboard)

**How patterns are structured?**  
→ [patterns/patterns_schema.json](patterns/patterns_schema.json)  
→ [SKILL.md § Pattern File Format](SKILL.md#8-shared-pattern-file-format)

**How vibration works?**  
→ [HapticEngine.kt](android-keyboard/app/src/main/java/com/haptictype/keyboard/core/HapticEngine.kt)  
→ [docs/DEVELOPMENT.md § Haptic Engine](docs/DEVELOPMENT.md#2-haptic-engine)

**Study procedure details?**  
→ [experiment_protocol.md](research/experiment/experiment_protocol.md)

**Build errors?**  
→ [BUILD.md § Debugging](BUILD.md#debugging)  
→ [docs/DEVELOPMENT.md § Common Issues](docs/DEVELOPMENT.md#common-issues)

**What's implemented?**  
→ [STATUS.md § Completed Features](STATUS.md#-completed-features)

**What's planned next?**  
→ [STATUS.md § Immediate Next Steps](STATUS.md#-immediate-next-steps-priority-order)  
→ [CHANGELOG.md § Unreleased](CHANGELOG.md#unreleased)

**Version history?**  
→ [CHANGELOG.md](CHANGELOG.md)

**Project statistics?**  
→ [PROJECT_SUMMARY.md § Project Statistics](PROJECT_SUMMARY.md#-project-statistics)

---

## 📞 Support & Contact

### For Issues
1. Check documentation above
2. Review [STATUS.md § Known Issues](#) *(to be added)*
3. Search existing issues *(GitHub link to be added)*
4. Open new issue *(GitHub link to be added)*

### For Questions
- **User questions:** See [QUICKSTART.md](QUICKSTART.md) or [README.md](README.md)
- **Developer questions:** See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)
- **Research questions:** See [SKILL.md](SKILL.md)

### For Contributions
1. Read [docs/DEVELOPMENT.md § Contributing](docs/DEVELOPMENT.md#contributing)
2. Review [STATUS.md § In Progress](STATUS.md#-in-progress--partial)
3. Check [CHANGELOG.md § Contribution Guidelines](CHANGELOG.md#contribution-guidelines)

---

## 🗺️ Project Roadmap

### Current Phase: Alpha (v0.1.0)
- ✅ Core features complete
- 🔲 Device testing needed
- **Goal:** Validate core concept

### Next Phase: Beta (v0.2.0-0.4.0)
- 🔲 Training mode
- 🔲 Data collection
- 🔲 Research studies
- **Goal:** Determine optimal patterns

### Future Phase: Release (v1.0.0)
- 🔲 Research-validated code
- 🔲 Play Store release
- 🔲 Published paper
- **Goal:** Public availability

**Full roadmap:** See [docs/PROJECT_OVERVIEW.md § Timeline](docs/PROJECT_OVERVIEW.md#timeline-estimated)

---

## 📊 Quick Stats

- **Total Files:** 35+
- **Lines of Code:** ~7,100
- **Documentation:** 7 comprehensive guides
- **Pattern Codes:** 3 complete systems
- **Features:** 90% core functionality complete
- **Status:** ✅ Ready for alpha testing

---

## 🏷️ File Categories

### Documentation (Read These)
- README.md
- QUICKSTART.md
- BUILD.md
- SKILL.md
- CHANGELOG.md
- STATUS.md
- PROJECT_SUMMARY.md
- docs/DEVELOPMENT.md
- docs/PROJECT_OVERVIEW.md
- research/experiment/experiment_protocol.md

### Source Code (Edit These)
- android-keyboard/app/src/main/java/**/*.kt (5 Kotlin files)
- patterns/generator/pattern_generator.py
- research/analysis/analyze_patterns.py

### Configuration (Modify Carefully)
- patterns/*.json (4 pattern files)
- android-keyboard/**/*.xml (8 resource files)
- android-keyboard/**/*.kts (3 Gradle files)
- android-keyboard/**/*.properties (1 file)

### Generated/Build (Don't Edit)
- android-keyboard/build/ (generated by Gradle)
- android-keyboard/.gradle/ (Gradle cache)
- research/data/ (experimental data)

---

## 🎯 This Document

**Purpose:** Central index to all project documentation  
**Maintained:** Manually, update with significant changes  
**Last Updated:** December 7, 2026  

**Use this as your navigation hub for the entire project.**

---

**Navigation Tip:** Use your IDE's file search (Cmd+P / Ctrl+P) or grep to find specific files:
```bash
# Find all documentation
find . -name "*.md"

# Find all Kotlin source
find . -name "*.kt"

# Find all JSON configs
find . -name "*.json"
```
