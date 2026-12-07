# HapticType Build Instructions

Complete guide for building, testing, and deploying HapticType.

## Quick Build

```bash
cd android-keyboard
./gradlew assembleDebug
```

The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

## Development Build

### Install to Connected Device

```bash
cd android-keyboard

# Build and install
./gradlew installDebug

# Or with Android Studio
# Click Run (▶️) button
```

### Build Variants

```bash
# Debug build (with logging, debuggable)
./gradlew assembleDebug

# Release build (optimized, ProGuard enabled)
./gradlew assembleRelease
```

## Testing

### Run Unit Tests

```bash
cd android-keyboard
./gradlew test
```

### Run Instrumented Tests (requires device/emulator)

```bash
./gradlew connectedAndroidTest
```

### Manual Testing Checklist

Create issue template for systematic testing:

```markdown
## Manual Test Report

**Device:** [Device model]
**Android Version:** [e.g., 13]
**Motor Type:** [ERM / LRA / Unknown]
**Build:** [e.g., 0.1.0-alpha-20261207]

### Installation
- [ ] App installs successfully
- [ ] Keyboard enables in Settings
- [ ] Keyboard appears in input method picker

### Basic Functionality
- [ ] Touch letter → feel vibration
- [ ] Double-tap letter → character typed
- [ ] Space bar works
- [ ] Delete works
- [ ] Enter works

### Pattern Quality
- [ ] Vibrations are distinct enough
- [ ] No patterns feel identical
- [ ] Timing feels consistent
- [ ] Intensity is appropriate

### Settings
- [ ] Speed adjustment works
- [ ] Intensity adjustment works (if supported)
- [ ] Pattern info displays correctly
- [ ] Test vibration button works

### Edge Cases
- [ ] Works after app restart
- [ ] Works after device reboot
- [ ] Works in different apps (Messages, Chrome, etc.)
- [ ] Handles rapid tapping gracefully
- [ ] Battery usage is reasonable

### Accessibility
- [ ] App is TalkBack compatible
- [ ] Touch targets are large enough
- [ ] High contrast mode works
- [ ] Text is readable

**Issues Found:**
[List any bugs or problems]

**Suggestions:**
[List improvements or ideas]
```

## Pattern Validation

Before releasing pattern changes:

```bash
cd patterns/generator

# Validate all codes
python3 pattern_generator.py ../code_a_morse.json --analyze
python3 pattern_generator.py ../code_b_groups.json --analyze
python3 pattern_generator.py ../code_c_braille.json --analyze

# Check for warnings
# Verify average duration < 1500ms
# Check minimum edit distance > 1
```

## Research Data Analysis

After collecting experimental data:

```bash
cd research/analysis

# Install dependencies (first time only)
pip install -r requirements.txt

# Run analysis
python analyze_patterns.py ../data/experiment_data.csv --output results/

# Check results/ directory for:
# - confusion_matrix_code_A.png
# - confusion_matrix_code_B.png  
# - confusion_matrix_code_C.png
# - learning_curves.png
# - Statistical output in console
```

## Release Build

### Prerequisites

1. **Create keystore** (first time only):
```bash
keytool -genkey -v -keystore haptictype-release.keystore \
  -alias haptictype -keyalg RSA -keysize 2048 -validity 10000
```

2. **Create signing config** in `app/build.gradle.kts`:
```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("../haptictype-release.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = "haptictype"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            // ... rest of release config
        }
    }
}
```

### Build Release APK

```bash
cd android-keyboard

# Set environment variables
export KEYSTORE_PASSWORD="your_keystore_password"
export KEY_PASSWORD="your_key_password"

# Build signed release APK
./gradlew assembleRelease

# Output: app/build/outputs/apk/release/app-release.apk
```

### Verify Signing

```bash
keytool -printcert -jarfile app/build/outputs/apk/release/app-release.apk
```

## Version Management

### Update Version

Edit `android-keyboard/app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 2  // Increment for each release
    versionName = "0.2.0-alpha"  // Semantic versioning
}
```

Version naming:
- `0.x.y-alpha` - Early development
- `0.x.y-beta` - Feature complete, testing
- `1.x.y` - Public release
- `x.y.z` - Major.Minor.Patch

### Changelog

Update `CHANGELOG.md`:

```markdown
## [0.2.0-alpha] - 2026-12-07

### Added
- Flutter training mode
- Data collection for research

### Changed
- Improved pattern timing
- Updated UI layout

### Fixed
- Double-tap detection on some devices
- Memory leak in vibration engine
```

## Deployment

### Internal Testing

1. Build debug or release APK
2. Share APK file directly with testers
3. Collect feedback via form or email

### Google Play Store (Future)

1. **Create Play Console account**
2. **Prepare store listing:**
   - App name: HapticType
   - Short description (80 chars)
   - Full description (4000 chars)
   - Screenshots (at least 2)
   - Feature graphic (1024x500)
   - App icon (512x512)

3. **Upload APK/AAB:**
```bash
# Build Android App Bundle (preferred)
./gradlew bundleRelease

# Output: app/build/outputs/bundle/release/app-release.aab
```

4. **Configure:**
   - Content rating questionnaire
   - Pricing (Free)
   - Distribution countries
   - Target audience (Adults)
   - Privacy policy URL

5. **Submit for review**

### F-Droid (Alternative)

For fully open-source release:

1. Submit metadata to F-Droid repository
2. F-Droid builds from source
3. Users install via F-Droid app

## Continuous Integration (Future)

Setup GitHub Actions for automated builds:

`.github/workflows/android.yml`:
```yaml
name: Android CI

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Grant execute permission for gradlew
      run: chmod +x android-keyboard/gradlew
      
    - name: Build with Gradle
      run: cd android-keyboard && ./gradlew build
      
    - name: Run tests
      run: cd android-keyboard && ./gradlew test
      
    - name: Upload APK
      uses: actions/upload-artifact@v3
      with:
        name: app-debug
        path: android-keyboard/app/build/outputs/apk/debug/app-debug.apk
```

## Performance Profiling

### Battery Usage

```bash
# Monitor battery usage
adb shell dumpsys batterystats com.haptictype.keyboard

# Reset statistics
adb shell dumpsys batterystats --reset
```

### Memory Profiling

Use Android Studio Profiler:
1. Run app in debug mode
2. `View` → `Tool Windows` → `Profiler`
3. Monitor memory, CPU, vibration patterns

### Vibration Latency

Measure touch-to-vibration delay:

```kotlin
// In research or test mode
val startTime = System.nanoTime()
hapticEngine.playPattern(pattern)
val latency = (System.nanoTime() - startTime) / 1_000_000  // Convert to ms
Log.d("Latency", "Touch to vibration: ${latency}ms")
```

Target: < 100ms latency

## Debugging

### Enable Debug Logging

In `HapticKeyboardService.kt`:

```kotlin
companion object {
    private const val TAG = "HapticKeyboardService"
    private const val DEBUG = true  // Set to true for verbose logging
}
```

### View Logs

```bash
# All HapticType logs
adb logcat -s HapticKeyboardService HapticEngine PatternManager AppDetectionService

# Or use Android Studio Logcat window
# Filter: "package:com.haptictype.keyboard"
```

### Common Issues

**Gradle sync fails:**
```bash
# Clear Gradle cache
rm -rf ~/.gradle/caches/
./gradlew clean
```

**Build fails with "SDK not found":**
```bash
# Set ANDROID_HOME environment variable
export ANDROID_HOME=$HOME/Library/Android/sdk  # macOS
# or
export ANDROID_HOME=$HOME/Android/Sdk  # Linux
```

**Device not detected:**
```bash
# Restart ADB
adb kill-server
adb start-server
adb devices
```

## Documentation

After significant changes, update:

- [ ] `README.md` - Quick overview
- [ ] `QUICKSTART.md` - Getting started
- [ ] `docs/DEVELOPMENT.md` - Developer guide
- [ ] `docs/PROJECT_OVERVIEW.md` - Architecture
- [ ] `SKILL.md` - Decision log (research changes)
- [ ] `CHANGELOG.md` - Version history

## Code Quality

### Lint Check

```bash
cd android-keyboard
./gradlew lint

# View report
open app/build/reports/lint-results.html
```

### Code Formatting

Use Android Studio's built-in formatter:
- `Code` → `Reformat Code` (Cmd+Option+L / Ctrl+Alt+L)
- `Code` → `Optimize Imports` (Ctrl+Option+O / Ctrl+Alt+O)

### Static Analysis

Consider adding:
- Detekt (Kotlin static analysis)
- ktlint (Kotlin linter)

## Backup & Recovery

### Critical Files to Backup
- `haptictype-release.keystore` - **NEVER LOSE THIS**
- Keystore passwords (use password manager)
- `patterns/*.json` - Pattern configurations
- `research/data/` - Experimental data
- Git repository (push regularly)

### Disaster Recovery

If keystore is lost:
- Cannot update existing Play Store app
- Must create new app with new package name
- All users must reinstall

**Prevention:** 
- Store keystore in multiple secure locations
- Use encrypted cloud backup
- Document passwords in secure vault

---

**Last Updated:** December 2026  
**Build System:** Gradle 8.2, AGP 8.2.0  
**Minimum SDK:** 26 (Android 8.0)  
**Target SDK:** 34 (Android 14)
