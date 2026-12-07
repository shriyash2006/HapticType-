![HapticType Banner](images/haptictype_hero.png)

# HapticType — Use Cases, Applications & Deployment Scenarios

This document details **who HapticType is built for**, **real-world use cases**, **how each software module maps to user needs**, and **practical deployment profiles** for individuals, educators, and accessibility researchers.

![HapticType Use Cases Matrix](images/use_cases_matrix.png)

---

## 1. Core Value Proposition

| Traditional Assistive Solution | Limitation | HapticType Approach |
|---|---|---|
| Dedicated Refreshable Braille Display | Costs \$1,500–\$5,000+, requires carrying/charging separate hardware | Uses the **built-in vibration motor** already inside any Android 8.0+ smartphone |
| Audio Screen Readers (TalkBack) | Unusable for deafblind users; audible in quiet/public spaces without earphones | **Purely tactile key exploration** (Feel-Before-Commit) with zero required audio |
| Standard Soft Keyboards | Single identical 10–20 ms tap buzz; typing happens immediately on touch, causing errors | **Unique 26-letter waveforms** + **300 ms Feel-Before-Commit** prevents accidental commits |

---

## 2. Detailed Use Cases

### Use Case 1: Independent Communication for Deafblind Users
- **User Profile:** Individuals with dual sensory loss (visual + auditory) who rely entirely on touch.
- **Scenario:** Reading or composing a message in SMS or WhatsApp without external Braille hardware.
- **Active Modules:**
  - `HapticKeyboardService`: Enables safe blind exploration of the QWERTY grid (`MotionEvent.ACTION_DOWN` plays the pattern; double-tap within 300 ms commits the character and plays `SENT`).
  - `AppDetectionService`: Confirms app context automatically when switching between Phone (`[300, 150, 300, 150, 300]`), Messages (`[80, 100, 80, 100, 300]`), WhatsApp (`[80, 100, 80, 100, 400]`), and Settings (`[500, 200, 100]`).
  - `HapticEngine`: Speed adjustable down to `0.50x` and Intensity up to `100%` for maximum tactile clarity.

### Use Case 2: Discreet, Privacy-Preserving Typing for Blind Users
- **User Profile:** Blind smartphone users who rely on screen readers daily.
- **Scenario:** Typing passwords, banking PINs, or private messages on public transit or in meetings where spoken TalkBack announcements would compromise privacy or require headphones.
- **Active Modules:**
  - `HapticKeyboardService` + `Code A` (Morse) or `Code B` (Grouped Alphabet): Confirms exact letters silently via rhythm before committing.
  - `MainActivity`: Allows tuning `Vibration Intensity` down to `30%–50%` on LRA-equipped phones so nearby people cannot hear motor buzzes.

### Use Case 3: Tactile Confirmation for Deaf & Hard-of-Hearing Users
- **User Profile:** Deaf users who do not benefit from auditory key clicks or audio notifications.
- **Scenario:** Drafting emails or notes quickly while receiving unambiguous tactile confirmation for deletions, newlines, spaces, errors, and app transitions.
- **Active Modules:**
  - Event Patterns (`SPACE`, `DELETE`, `ENTER`, `ERROR`, `SENT`) give each control action a distinct rhythmic feel instead of a generic tap buzz.
  - `AppDetectionService` announces foreground app transitions through touch.

### Use Case 4: Situational Eyes-Free & Low-Visibility Environments
- **User Profile:** Sighted users temporarily constrained by darkness, glare, or noise.
- **Scenario:** Taking quick notes in a dark lecture hall, theater, or noisy industrial floor where looking at the phone or relying on voice dictation is impractical.
- **Active Modules:**
  - `HapticEngine` at `1.50x–2.00x` speed lets practiced users verify keys rapidly by touch without bright screen attention.

### Use Case 5: HCI & Assistive Technology Research Labs
- **User Profile:** Accessibility researchers, graduate students, and UX engineers studying cutaneous/haptic perception.
- **Scenario:** Running controlled studies to determine whether Morse (`Code A`), 5-Group position counting (`Code B`), or 6-Dot Braille rhythms (`Code C`) yield the highest identification accuracy, fastest learning curve, and lowest letter confusion across ERM vs. LRA motors.
- **Active Modules:**
  - `patterns/*.json` + `patterns_schema.json` for reproducible stimulus definitions
  - `patterns/generator/pattern_generator.py` for pre-study quality checks (duration bounds, Levenshtein edit distance)
  - `research/experiment/experiment_protocol.md` for counterbalanced 4-session study execution
  - `research/analysis/analyze_patterns.py` for automated confusion matrices, learning curves, and Friedman/Wilcoxon statistical testing

---

## 3. Comparing Pattern Codes by Use Case

![Pattern Duration and Trade-off Analysis](images/code_comparison_metrics.png)

| Use Case / User Background | Best-Fit Code | Why |
|---|---|---|
| **General users & Morse learners** | **Code A** (`code_a_morse.json`) | Fastest vowel identification (`380 ms` buzz + `1..5` ticks) paired with familiar Morse consonants; balanced `780.8 ms` average duration. |
| **First-time tactile learners (no Morse/Braille background)** | **Code B** (`code_b_groups.json`) | Only 5 group prefixes (`G1–G5`) plus counting `1–6` ticks; higher minimum edit distance (`2`) reduces confusion, at the trade-off of longer patterns (`1131.2 ms` avg). |
| **Braille-literate users (research/experimental)** | **Code C** (`code_c_braille.json`) | Maps directly to 6-dot Braille cells (`363.1 ms` avg). *Note: requires pause-separator refinement before daily production use because `B` and `L` currently overlap in `v0.1.0-alpha`.* |

---

## 4. Recommended Deployment Profiles

1. **Individual Accessibility Setup:** Install APK → Enable & Select `HapticType Keyboard` → Enable `HapticType App Detector` → Set Speed `0.65x`, Intensity `90%` → Practice vowels (`A, E, I, O, U`) for 10 minutes/day.
2. **Classroom / Training Center Setup:** Install on 2+ phone models (ideally one LRA device like Pixel/OnePlus and one older ERM device) so trainers can observe motor differences and calibrate speed per student.
3. **Research Lab Setup:** Clone full repo → validate custom JSON codes with `pattern_generator.py` → execute `experiment_protocol.md` → analyze participant CSVs with `analyze_patterns.py`.

---

For complete step-by-step installation, screenshots, and usage instructions, see **[DOCUMENTATION.md](DOCUMENTATION.md)**.
