# HapticType: Complete Project Overview

## Executive Summary

**HapticType** is an Android keyboard that enables deafblind, blind, and deaf users to type using vibration patterns alone, eliminating the need for expensive Braille hardware. The project combines practical accessibility technology with formal research methodology to determine optimal haptic coding strategies.

## Mission

Remove barriers to smartphone typing for users who cannot rely on visual or auditory feedback, using only the vibration motor already present in every smartphone.

## Core Innovation

### Feel-Before-Commit Interaction
1. **Touch a key** → Feel its vibration pattern (no commitment)
2. **Double-tap** → Commit the character to text
3. Users learn to identify letters, apps, and events purely through touch

### Three Candidate Codes

**Code A: Vowel Buzz + Morse**
- Vowels: Long buzz + position ticks (A=1, E=2, I=3, O=4, U=5)
- Consonants: International Morse code
- **Strength:** Known system (Morse), clear vowel/consonant split
- **Challenge:** Some Morse patterns are long and similar

**Code B: Group Prefix + Count**
- 5 groups with distinct signatures (G1=vowels, G2-G5=consonant groups)
- Position in group indicated by tick count
- **Strength:** Learn 5 groups + counting instead of 26 patterns
- **Challenge:** Longest patterns approach 1.7 seconds

**Code C: Braille Six-Dot Rhythm**
- Six time slots for Braille dots 1-6
- Present dot = pulse, absent dot = silence
- **Strength:** Perfect for Braille readers, fixed length
- **Challenge:** Requires Braille knowledge, similar rhythms may blur

## Target Users

### Primary
- **Deafblind** adults who rely entirely on touch
- **Blind** users seeking vibration as complement/alternative to screen readers
- **Deaf** users who prefer vibration over audio feedback

### Secondary
- Situational use: noisy environments, private communication
- Motor impairment users who benefit from haptic confirmation

## Technology Stack

### Android Application
- **Language:** Kotlin
- **SDK:** Android 26+ (8.0 Oreo and above)
- **IDE:** Android Studio

**Key Android APIs:**
- `InputMethodService` - Custom keyboard
- `VibrationEffect.createWaveform()` - Precise vibration control
- `VibratorManager` - Hardware access
- `AccessibilityService` - App detection

**Libraries:**
- Kotlinx Serialization - Pattern JSON parsing
- AndroidX Lifecycle - State management
- DataStore - Settings persistence

### Research Tools
- **Python 3.8+** - Data analysis
- **Pandas** - Data manipulation
- **Matplotlib/Seaborn** - Visualization
- **SciPy** - Statistical testing
- **scikit-learn** - Confusion matrices

### Pattern System
- **JSON** - Pattern configuration format
- **Python** - Pattern generation and validation
- **Git** - Version control for pattern evolution

## Project Structure

```
HapticType/
├── SKILL.md                    # Research overview & decision log
├── README.md                   # Quick start guide
│
├── patterns/                   # Vibration pattern library
│   ├── patterns_schema.json   # JSON schema definition
│   ├── code_a_morse.json      # Morse-based patterns
│   ├── code_b_groups.json     # Group-based patterns
│   ├── code_c_braille.json    # Braille-based patterns
│   └── generator/
│       └── pattern_generator.py  # Pattern creation & analysis
│
├── android-keyboard/           # Main Android app
│   ├── settings.gradle.kts
│   ├── build.gradle.kts
│   └── app/
│       ├── build.gradle.kts
│       ├── src/main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/haptictype/keyboard/
│       │   │   ├── HapticKeyboardService.kt     # Main keyboard
│       │   │   ├── MainActivity.kt              # Settings UI
│       │   │   ├── core/
│       │   │   │   ├── HapticEngine.kt         # Vibration playback
│       │   │   │   └── PatternManager.kt       # Pattern loading
│       │   │   ├── models/
│       │   │   │   └── VibrationPattern.kt     # Data models
│       │   │   └── accessibility/
│       │   │       └── AppDetectionService.kt  # App identification
│       │   ├── res/                            # UI resources
│       │   │   ├── layout/
│       │   │   ├── values/
│       │   │   └── xml/
│       │   └── assets/patterns/                # Pattern JSON files
│       └── proguard-rules.pro
│
├── research/                   # Research experiment tools
│   ├── analysis/
│   │   ├── requirements.txt
│   │   └── analyze_patterns.py  # Statistical analysis
│   ├── data/                    # Experimental data (gitignored)
│   └── experiment/
│       └── experiment_protocol.md  # Study procedure
│
└── docs/                       # Documentation
    ├── PROJECT_OVERVIEW.md     # This file
    └── DEVELOPMENT.md          # Developer guide
```

## Key Features (Implemented)

### Core Keyboard
✅ InputMethodService with QWERTY layout  
✅ Feel-before-commit interaction (touch → feel, double-tap → type)  
✅ Per-letter vibration patterns (26 letters)  
✅ Event patterns (space, delete, enter, error, sent)  
✅ Adjustable speed (0.5x - 2.0x)  
✅ Adjustable intensity (30% - 100%, on supported devices)  

### Pattern System
✅ Three complete pattern codes (A, B, C)  
✅ JSON-based pattern configuration  
✅ Pattern generator with validation  
✅ Pattern quality metrics (duration, edit distance)  
✅ Group-based pattern generation  

### App Detection
✅ AccessibilityService for foreground app detection  
✅ App-identity vibration patterns  
✅ Per-app pattern configuration  
✅ Category-based app grouping  

### Research Infrastructure
✅ Python analysis framework  
✅ Confusion matrix generation  
✅ Learning curve analysis  
✅ Statistical comparison tools  
✅ Experiment protocol documentation  

## Research Methodology

### Research Questions
1. **RQ1:** Pattern identification accuracy after training?
2. **RQ2:** Which grouping strategy is learned fastest?
3. **RQ3:** Most confused letter pairs?
4. **RQ4:** App pattern vs letter pattern distinguishability?
5. **RQ5:** Cross-device performance variation?

### Study Design
- **Type:** Within-subject, counterbalanced
- **Participants:** 15-30 blind/deafblind adults
- **Sessions:** 4 sessions per participant
- **Tasks:** Pattern identification, word typing, app classification
- **Data:** Accuracy, response time, confusion matrices, subjective feedback

### Analysis Plan
- Friedman test for overall code comparison
- Wilcoxon signed-rank for pairwise comparisons
- Confusion matrix analysis
- Learning curve modeling
- Frequency-weighted accuracy

## Development Status

### ✅ Completed (Phase 1 & 2)
- Project architecture and structure
- Complete pattern system (3 codes)
- Pattern generation and validation tools
- Core haptic engine with device compatibility
- Full keyboard InputMethodService
- Feel-before-commit interaction logic
- Settings UI with speed/intensity controls
- App detection accessibility service
- Research analysis framework
- Comprehensive documentation

### 🚧 In Progress / Next Steps
- Flutter training mode UI
- Data collection/logging system
- Ethics approval application
- Device measurement study
- Pilot study with sighted participants
- Icon and launcher design

### 📋 Future Work
- Main study with target users
- Pattern refinement based on results
- Multi-language support
- Cloud settings sync
- Advanced predictive text
- iOS version (if feasible)

## Technical Specifications

### Minimum Requirements
- **OS:** Android 8.0 (API 26) or higher
- **Hardware:** Vibration motor (any type)
- **Permissions:** VIBRATE, BIND_INPUT_METHOD, BIND_ACCESSIBILITY_SERVICE

### Recommended
- **OS:** Android 12+ (better vibration API)
- **Hardware:** LRA (Linear Resonant Actuator) motor for crisp patterns
- **Device:** Amplitude control support

### Pattern Specifications
- **Format:** Alternating [vibrate_ms, pause_ms, ...]
- **Minimum pulse:** 40ms (reliable across devices)
- **Minimum gap:** 50ms (distinguishable)
- **Maximum pattern:** ~2000ms (usability limit)
- **Speed range:** 0.5x - 2.0x
- **Intensity range:** 30% - 100%

## Data Privacy & Ethics

### Privacy
- All participant IDs anonymized (UUID)
- No PII collected or transmitted
- Data stored encrypted locally
- Optional research mode (opt-in only)

### Accessibility
- High contrast UI
- Large touch targets (accessibility optimized)
- Screen reader compatible
- Fully keyboard-navigable

### Ethics
- IRB/Ethics approval required before main study
- Informed consent (audio format)
- Right to withdraw anytime
- Compensation for participant time
- Data destruction per protocol

## Impact & Motivation

### Problem
- Braille displays cost $1,000-$6,000
- Many blind users cannot afford hardware
- Deafblind users have very limited typing options
- Touch typing requires visual or auditory feedback

### Solution
- Use existing smartphone vibration motor
- Free software solution
- No additional hardware required
- Research-backed optimal patterns

### Expected Outcomes
- Typing without visual/auditory feedback
- Reduced dependence on expensive hardware
- Increased smartphone accessibility
- Research contribution to haptic perception

## Success Metrics

### Research
- >85% letter identification accuracy after training
- Learning time <2 hours to reach proficiency
- Clear winner among the three codes
- Published research paper

### Product
- >15 WPM typing speed for trained users
- Positive user feedback from target community
- Adoption by accessibility organizations
- Google Play Store release

## Timeline (Estimated)

| Phase | Duration | Activities |
|-------|----------|------------|
| **Phase 1: Foundation** | 2 weeks | ✅ Architecture, pattern system |
| **Phase 2: Core Build** | 3 weeks | ✅ Keyboard, haptic engine, app detection |
| **Phase 3: Training UI** | 2 weeks | 🚧 Flutter training module |
| **Phase 4: Device Study** | 2 weeks | 📋 Measure vibration characteristics |
| **Phase 5: Pilot** | 2 weeks | 📋 Informal testing, pattern refinement |
| **Phase 6: Ethics** | 4-6 weeks | 📋 IRB approval process |
| **Phase 7: Main Study** | 6-8 weeks | 📋 Data collection with target users |
| **Phase 8: Analysis** | 4 weeks | 📋 Statistical analysis, paper writing |
| **Phase 9: Release** | 2 weeks | 📋 Play Store submission, documentation |
| **Total** | **~6 months** | From start to public release |

## Team & Roles

### Current Status: Solo Project
- **Developer:** Building Android app, pattern system
- **Researcher:** Designing study, analysis tools
- **Designer:** UI/UX (basic implementation)

### Desired Collaborations
- **Accessibility Experts** - UX review, user testing guidance
- **Deafblind Community Members** - Design feedback, beta testing
- **Statistician** - Study design and analysis consultation
- **Accessibility Organizations** - Partner for recruitment and testing

## How to Contribute

### As a Developer
1. See `docs/DEVELOPMENT.md` for setup
2. Test on physical Android devices
3. Report bugs or suggest features via GitHub Issues
4. Submit PRs for improvements

### As a Researcher
1. Review research methodology in `SKILL.md`
2. Suggest improvements to study design
3. Contribute analysis techniques
4. Help with ethics approval process

### As a User/Tester
1. Install and try the keyboard
2. Provide feedback on pattern learnability
3. Report usability issues
4. Suggest feature improvements

### As an Accessibility Advocate
1. Connect us with potential users
2. Review for accessibility compliance
3. Help with community outreach
4. Provide domain expertise

## Contact & Links

- **Repository:** [GitHub link to be added]
- **Documentation:** See `docs/` directory
- **Issues:** [GitHub Issues to be added]
- **Research Paper:** [To be published]

## License

[To be determined - considering GPL or MIT with accessibility focus]

## Acknowledgments

This project aims to serve the deafblind and blind communities by leveraging existing smartphone hardware in novel ways. Success depends on collaboration with accessibility experts and rigorous research with target users.

---

**Last Updated:** December 2026  
**Status:** Active Development  
**Version:** 0.1.0-alpha
