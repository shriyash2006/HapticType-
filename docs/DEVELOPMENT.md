# HapticType Development Guide

## Project Architecture

### Overview
```
HapticType/
├── patterns/              # Pattern definitions & generation
│   ├── *.json            # Pattern configurations (Codes A, B, C)
│   └── generator/        # Python pattern generation tools
├── android-keyboard/      # Main Android application
│   └── app/
│       ├── core/         # Core haptic & pattern logic
│       ├── models/       # Data models
│       ├── accessibility/# App detection service
│       └── assets/       # Pattern JSON files
├── research/             # Research experiment tools
│   ├── analysis/        # Python analysis scripts
│   ├── data/           # Collected data (gitignored)
│   └── experiment/     # Protocol documentation
└── docs/               # Documentation
```

## Core Components

### 1. Pattern System

**PatternManager** (`core/PatternManager.kt`)
- Loads pattern configurations from JSON
- Provides access to letter, event, and app patterns
- Single source of truth for all patterns

**VibrationPattern** (`models/VibrationPattern.kt`)
- Data model for vibration patterns
- Converts millisecond arrays to Android VibrationEffect format
- Handles speed and intensity adjustments

### 2. Haptic Engine

**HapticEngine** (`core/HapticEngine.kt`)
- Manages Android Vibrator/VibratorManager
- Plays vibration patterns
- Handles device compatibility (ERM vs LRA motors)
- Supports amplitude control on compatible devices

### 3. Keyboard Service

**HapticKeyboardService** (`HapticKeyboardService.kt`)
- Extends InputMethodService
- Implements feel-before-commit interaction
- Double-tap detection for character commit
- Integrates PatternManager and HapticEngine

### 4. App Detection

**AppDetectionService** (`accessibility/AppDetectionService.kt`)
- AccessibilityService for foreground app detection
- Triggers app-identity vibrations
- Broadcasts app change events

## Development Setup

### Prerequisites
1. **Android Studio** Arctic Fox or later
2. **JDK** 17
3. **Android SDK** 26+ (API level 26)
4. **Physical Android device** (emulator vibration is unreliable)

### Initial Setup

```bash
# Clone the repository
cd HapticType/android-keyboard

# Open in Android Studio
# File → Open → Select android-keyboard directory

# Sync Gradle
# Android Studio will prompt to sync

# Connect physical device via USB
# Enable USB debugging on device

# Build and install
./gradlew installDebug
```

### Enable the Keyboard

1. **Build & Install** the app on device
2. **Open HapticType** app
3. **Tap "Enable Keyboard"** → opens Settings
4. Enable "HapticType Keyboard"
5. **Tap "Select Keyboard"** → choose HapticType
6. Test in any text input field

## Pattern Development

### Adding a New Pattern Code

1. **Create JSON file** in `patterns/`:
```json
{
  "version": 1,
  "code": "D",
  "description": "My new pattern code",
  "timing": { "tick": 60, "tickGap": 90 },
  "letters": {
    "A": [100, 50, 100],
    "B": [100, 50, 100, 50, 100],
    ...
  },
  "events": { ... },
  "apps": { ... }
}
```

2. **Validate** with pattern generator:
```bash
cd patterns/generator
python3 pattern_generator.py ../code_d.json --analyze
```

3. **Copy to Android assets**:
```bash
cp patterns/code_d.json android-keyboard/app/src/main/assets/patterns/
```

4. **Load in app**:
```kotlin
patternManager.loadPattern("code_d.json")
```

### Pattern Design Guidelines

**Duration**
- Keep patterns under 1.5 seconds for usability
- Minimum pulse: 40ms (40ms+ is reliably felt)
- Minimum gap: 50ms (gaps < 50ms may blur)

**Rhythm**
- Use clear ratio between short/long (at least 3:1)
- Front-load group signals (first 300ms identifies group)
- Make opening distinct for different pattern types

**Testing**
- Test on both ERM (older) and LRA (newer) motors
- ERM motors blur short pulses more than LRA
- Always test on real devices

## Research Mode

### Enabling Data Collection

The app can log experimental data for research:

```kotlin
// In HapticKeyboardService or dedicated research component
val dataLogger = ResearchDataLogger(context)

dataLogger.logTrial(
    participantId = "participant_001",
    deviceModel = Build.MODEL,
    code = "A",
    sessionNumber = 1,
    trialNumber = 42,
    patternShown = "A",
    patternAnswered = "E",  // what user said
    responseTimeMs = 1250,
    timestamp = System.currentTimeMillis()
)

// Export to CSV
dataLogger.exportToCSV("experiment_data.csv")
```

### Analysis

```bash
cd research/analysis

# Install dependencies
pip install -r requirements.txt

# Run analysis
python analyze_patterns.py ../data/experiment_data.csv --output results/

# Outputs:
# - results/confusion_matrix_code_A.png
# - results/confusion_matrix_code_B.png
# - results/confusion_matrix_code_C.png
# - results/learning_curves.png
# - Console: statistics and tables
```

## Testing

### Manual Testing Checklist

- [ ] Install and enable keyboard
- [ ] Test letter vibrations (all 26)
- [ ] Test event vibrations (space, delete, enter, error)
- [ ] Test feel-before-commit (single tap vs double tap)
- [ ] Test speed adjustment
- [ ] Test intensity adjustment
- [ ] Test on multiple devices (ERM and LRA)
- [ ] Test app detection (requires accessibility permission)
- [ ] Test pattern switching (Code A → B → C)

### Device Testing Matrix

| Device | Motor Type | Amplitude Control | Status |
|--------|------------|-------------------|--------|
| Galaxy S7 | ERM | No | [TO BE TESTED] |
| Pixel 6 | LRA | Yes | [TO BE TESTED] |
| OnePlus 9 | LRA | Yes | [TO BE TESTED] |

### Vibration Measurement

Use accelerometer to measure actual vibration:

```kotlin
// In research/experiment or test app
val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

// Record accelerometer data while playing pattern
// Analyze: pulse duration, gap duration, latency
```

## Debugging

### Common Issues

**Vibration not working**
- Check VIBRATE permission in manifest
- Verify device has vibrator: `vibrator.hasVibrator()`
- Test with simple `playTest()` first
- Check if battery saver mode is limiting vibration

**Patterns sound wrong**
- ERM motors: increase minimum pulse duration
- LRA motors: shorter pulses work better
- Test on actual target device

**Keyboard not appearing**
- Verify keyboard is enabled in Settings
- Check InputMethodService in manifest
- Look for errors in Logcat (filter: "HapticKeyboardService")

### Logcat Filtering

```bash
adb logcat -s HapticKeyboardService HapticEngine PatternManager AppDetectionService
```

## Contributing

### Code Style
- Follow Kotlin coding conventions
- Use meaningful variable names
- Document public APIs
- Keep functions focused and short

### Git Workflow
```bash
# Create feature branch
git checkout -b feature/new-pattern-code

# Make changes, commit
git commit -m "Add Code D with frequency-based grouping"

# Push and create PR
git push origin feature/new-pattern-code
```

### Documentation
- Update SKILL.md Decision Log when changing research aspects
- Update this DEVELOPMENT.md when adding features
- Document pattern design choices in comments

## Release Process

1. **Version bump** in `app/build.gradle.kts`
2. **Update CHANGELOG**
3. **Test on 3+ devices**
4. **Build release APK**:
```bash
./gradlew assembleRelease
```
5. **Sign APK** (requires keystore)
6. **Upload to Play Store** / distribute to testers

## Future Work

### Planned Features
- [ ] Flutter-based training mode
- [ ] Cloud sync for settings
- [ ] Multi-language support
- [ ] Advanced predictive text
- [ ] Bluetooth Braille display integration
- [ ] iOS version (if technically feasible)

### Research Extensions
- [ ] Cross-device pattern transferability
- [ ] Long-term retention study
- [ ] Real-world usage patterns
- [ ] Comparison with hardware Braille keyboards

## Resources

- [Android InputMethodService Docs](https://developer.android.com/reference/android/inputmethodservice/InputMethodService)
- [VibrationEffect API](https://developer.android.com/reference/android/os/VibrationEffect)
- [AccessibilityService Guide](https://developer.android.com/guide/topics/ui/accessibility/service)
- [Tactile Perception Research](https://en.wikipedia.org/wiki/Tactile_perception)
