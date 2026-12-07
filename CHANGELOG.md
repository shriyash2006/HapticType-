# Changelog

All notable changes to HapticType will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Planned
- Flutter training mode with quiz system
- Data collection and logging for research
- Multi-language support
- Cloud settings sync
- Advanced predictive text
- iOS version exploration

---

## [0.1.0-alpha] - 2026-12-07

### Added - Core Foundation

#### Android Application
- **HapticKeyboardService**: Complete InputMethodService implementation
  - QWERTY layout keyboard
  - Feel-before-commit interaction (touch → feel, double-tap → type)
  - Special keys: Space, Delete, Enter
  - Double-tap detection with 300ms timeout
  
- **HapticEngine**: Vibration playback system
  - VibrationEffect waveform generation
  - ERM and LRA motor compatibility
  - Amplitude control (on supported devices)
  - Speed adjustment (0.5x to 2.0x)
  - Intensity adjustment (30% to 100%)
  - Device capability detection
  - Latency measurement tools
  
- **PatternManager**: Pattern configuration system
  - JSON-based pattern loading
  - Letter pattern access (26 letters)
  - Event pattern access (5 events)
  - App pattern access (10+ apps)
  - Pattern quality metrics
  - Statistics and reporting
  
- **MainActivity**: Settings and configuration UI
  - Enable/select keyboard shortcuts
  - Speed slider control
  - Intensity slider control
  - Pattern information display
  - Test vibration button
  - Device capability indicators
  
- **AppDetectionService**: Accessibility service
  - Foreground app detection
  - App-identity vibration triggers
  - Package name mapping
  - Broadcast app change events

#### Pattern System
- **Code A (Morse-based)**: 26 letters
  - Vowels: Long buzz + position ticks
  - Consonants: International Morse code
  - Average duration: 780ms
  - Minimum edit distance: 1
  
- **Code B (Group-based)**: 26 letters
  - 5 groups with distinct signatures
  - Position indicated by tick count
  - Average duration: 1131ms
  - Minimum edit distance: 2
  
- **Code C (Braille-based)**: 26 letters
  - Six-dot rhythm representation
  - Fixed-length patterns (~480ms)
  - Direct Braille mapping
  
- **Pattern Schema**: JSON schema definition
  - Validation rules
  - Configuration format
  - Extensible structure
  
- **Pattern Generator**: Python tool
  - Pattern generation from groups
  - Quality metrics calculation
  - Edit distance analysis
  - Duration reporting
  - Validation warnings

#### Research Infrastructure
- **Analysis Framework**: Python statistical tools
  - Confusion matrix generation
  - Learning curve plotting
  - Accuracy analysis (per letter, code, session)
  - Response time analysis
  - Statistical tests (Friedman, Wilcoxon)
  - Automated report generation
  
- **Experiment Protocol**: Complete study design
  - Within-subject, counterbalanced design
  - 4-session procedure
  - Participant recruitment guidelines
  - Data collection schema
  - Ethics considerations
  - Safety protocols
  - Counterbalancing matrix

#### Documentation
- **README.md**: Project overview and quick start
- **QUICKSTART.md**: 10-minute setup guide
- **BUILD.md**: Complete build and deployment instructions
- **SKILL.md**: Research methodology and decision log
- **docs/DEVELOPMENT.md**: Developer architecture guide
- **docs/PROJECT_OVERVIEW.md**: Complete system documentation
- **PROJECT_SUMMARY.md**: Build completion summary
- **CHANGELOG.md**: This file

#### Configuration & Build
- Gradle build system (Kotlin DSL)
- Android SDK configuration
- ProGuard rules for release builds
- Resource files (strings, colors, themes)
- XML configurations (keyboard, accessibility)
- Asset management (pattern JSON files)

### Technical Specifications

#### Requirements
- Minimum SDK: API 26 (Android 8.0 Oreo)
- Target SDK: API 34 (Android 14)
- Kotlin version: 1.9.20
- Gradle version: 8.2.0
- Android Gradle Plugin: 8.2.0

#### Dependencies
- AndroidX Core KTX: 1.12.0
- AndroidX AppCompat: 1.6.1
- Material Components: 1.11.0
- Lifecycle Runtime: 2.7.0
- Kotlinx Serialization JSON: 1.6.0
- Kotlinx Coroutines: 1.7.3
- DataStore Preferences: 1.0.0

#### Research Dependencies (Python)
- pandas >= 2.0.0
- numpy >= 1.24.0
- matplotlib >= 3.7.0
- seaborn >= 0.12.0
- scipy >= 1.10.0
- scikit-learn >= 1.3.0

### Project Statistics
- **Total Files**: 35+ created
- **Kotlin Files**: 5 core classes (~1,800 lines)
- **Python Scripts**: 2 tools (~600 lines)
- **JSON Configs**: 4 pattern files (~800 lines)
- **Documentation**: 7 guides (~3,500 lines)
- **XML Resources**: 8 Android resources
- **Total Lines of Code**: ~6,700

### Known Limitations
- Training mode UI not yet implemented (planned: Flutter)
- Data logging system not yet implemented
- No multi-language support yet
- No cloud sync for settings
- No iOS version
- Limited testing on physical devices
- No automated unit tests yet

### Notes
- This is an alpha release for testing and research
- Requires physical Android device (emulator vibration unreliable)
- Designed for deafblind, blind, and deaf users
- Research study protocol defined but not yet executed
- Pattern codes are experimental and subject to refinement

---

## Version History Summary

| Version | Date | Type | Description |
|---------|------|------|-------------|
| 0.1.0-alpha | 2026-12-07 | Initial | Complete core system built |

---

## Upcoming Milestones

### v0.2.0-alpha (Planned)
- Flutter training mode UI
- Data collection system
- Device measurement study
- Initial icon and graphics

### v0.3.0-beta (Planned)
- Pilot study completion
- Pattern refinement based on feedback
- Improved keyboard layout
- Bug fixes from alpha testing

### v0.4.0-beta (Planned)
- Main research study
- Statistical analysis
- Research paper draft
- Performance optimizations

### v1.0.0 (Planned)
- Research-validated optimal code
- Complete training system
- Play Store release
- Published research paper
- Full documentation
- Multi-device compatibility verified

---

## Contribution Guidelines

When contributing to this changelog:

1. **Add entries** under `[Unreleased]` as features are developed
2. **Move entries** to a new version section when releasing
3. **Use categories**: Added, Changed, Deprecated, Removed, Fixed, Security
4. **Be specific**: Include what changed and why
5. **Reference issues**: Link to GitHub issues when applicable
6. **Date format**: YYYY-MM-DD

### Entry Format Example

```markdown
### Added
- **ComponentName**: Brief description
  - Feature detail 1
  - Feature detail 2
  - Performance impact or metrics
```

---

## Contact & Links

- **Repository**: [GitHub URL to be added]
- **Issues**: [GitHub Issues to be added]
- **Documentation**: See `docs/` directory
- **Research**: See `SKILL.md` and `research/` directory

---

**Note**: This project is in active development. The vibration patterns and interaction design are experimental and subject to change based on user research findings.

**Target Audience**: Deafblind, blind, and deaf smartphone users seeking accessible typing solutions.

**Research Status**: Protocol defined, awaiting ethics approval and participant recruitment.

**Last Updated**: December 7, 2026
