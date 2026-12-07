---
name: haptictype-overview-research
description: Project overview and research foundation for HapticType, an Android-only haptic keyboard and app-identity system for deafblind, blind and deaf users. Use whenever the user discusses the HapticType project scope, aims, Android vibration research, designing or grouping vibration patterns for letters, vowels, consonants, apps or events, comparing haptic codes (Morse, Braille, group-based), planning pattern experiments, or writing the research section of a report, paper or patent, even if they only say "vibration patterns" or "grouping the keys".
---

# HapticType: Overview and Research Skill (Android)

> Status: living document. The project owner will add materials over time. Always append to the **Decision log** (section 9) instead of silently changing earlier decisions.

## 1. Project overview

**Name:** HapticType
**Platform (current scope):** Android only. iOS is future work.
**One line:** A smartphone keyboard that tells users which key they touched, and which app is open, through vibration alone.

**Who it is for**
- Deafblind users (touch is the only channel).
- Blind users (vibration complements or replaces speech).
- Deaf users (vibration plus visual feedback).

**Mission:** Remove the need for expensive Braille hardware for basic typing and app awareness, using only the phone's vibration motor.

**Core features**
1. Per-letter vibration codes (26 letters).
2. Per-app identity vibration when an app opens.
3. Event vibrations: space, delete, enter, error, sent.
4. Feel-before-commit typing: touch a key to feel it, double-tap to type.
5. Training mode with quiz and scoring.
6. Adjustable speed and intensity.

**Technology (Android)**
- Kotlin, Android Studio.
- `InputMethodService` (the keyboard).
- `VibrationEffect.createWaveform()` and `Vibrator`/`VibratorManager` (the vibration).
- `AccessibilityService` (detect the foreground app).
- JSON pattern file (`patterns.json`) as the single source of truth.
- Flutter for settings and training screens (later phase).

**Out of scope for now:** iOS, Bluetooth Braille displays, cloud sync.

## 2. Research purpose

The project is only useful if people can tell the patterns apart quickly and reliably. The research part answers: **which vibration code, organised in which groups, gives the best accuracy, speed and ease of learning on ordinary Android phones?**

### Research questions
- **RQ1:** How accurately can users identify each of the 26 letter patterns after a short training period?
- **RQ2:** Which grouping of letters (vowel/consonant, alphabet chunks, Morse, Braille) is learned fastest?
- **RQ3:** Which letters are most often confused, and can pattern changes reduce that?
- **RQ4:** Can users tell app-identity patterns apart from letter patterns?
- **RQ5:** How much do results vary across phone models (motor type)?

### Hypotheses (to be tested, not assumed)
- **H1:** A code with a clear group signal plus a within-group count is learned faster than 26 unrelated patterns.
- **H2:** Letters with similar rhythms (for example Morse S and H) are the most confused.
- **H3:** App patterns that are longer and rhythmically distinct from letters are recognised more accurately.

## 3. Haptic design principles (Android)

**What you can control on Android**
- **Duration** of each pulse (ms).
- **Gap** between pulses (ms).
- **Number of pulses.**
- **Rhythm** (the sequence of long and short elements).
- **Amplitude** (1 to 255), only on devices where `hasAmplitudeControl()` is true.
- **Frequency** is generally not controllable. Do not design codes that depend on it.

**Design rules**
1. Use **rhythm and count**, which are reliable. Do not depend on subtle intensity differences.
2. Keep a **clear ratio** between short and long elements (at least about 3 to 1).
3. Keep gaps long enough to be felt as gaps. Very short gaps blur together, especially on older ERM motors.
4. Keep patterns **short** (ideally under 1.5 seconds) so typing stays usable.
5. Make the first 300 ms carry the **group signal**, so users can start identifying before the pattern ends.
6. Keep **app and event patterns structurally different** from letters (different length or a distinct opening).
7. Limit the number of distinct elements. People reliably separate only about 7 to 10 patterns at a time, so group letters instead of memorising 26 unrelated ones.
8. Always make timing user-adjustable.

**Motor caveat:** older phones use ERM motors (slow ramp up and down, blurred short pulses). Newer phones use LRA motors (crisp). Measure on real devices and set a minimum pulse length from the data.

## 4. Candidate codes

Timings in ms. Defaults: dot 70, dash 230, gap 110. Arrays alternate vibrate, pause, vibrate, and so on.

### Code A: Vowel buzz plus Morse (current baseline)
- **Vowels:** long buzz 380, pause 170, then N ticks (60 on, 90 off). A=1, E=2, I=3, O=4, U=5.
- **Consonants:** Morse (dot, dash).
- **Strength:** known system (Morse), vowel/consonant split is felt in the first half second.
- **Risk:** several consonants are long and similar (for example S `...` versus H `....`, and V versus F).

### Code B: Group prefix plus count (grouped alphabet)
Each letter = **group signature** + long pause (250) + **N ticks** (60 on, 90 off) where N is the position in the group.

| Group | Letters | Group signature (ms) | Feel |
|---|---|---|---|
| G1 | A E I O U | `[380]` | one long buzz |
| G2 | B C D F G | `[200,100,200]` | two medium |
| G3 | H J K L M | `[80,100,300]` | short then long |
| G4 | N P Q R S | `[300,100,80]` | long then short |
| G5 | T V W X Y Z | `[150,100,150,100,150]` | three medium |

Examples: A = `[380, 250, 60]`, E = `[380, 250, 60, 90, 60]`, H = `[80,100,300, 250, 60]`.
- **Strength:** learn 5 group signals plus counting, instead of 26 separate patterns. Group alone gives a partial answer.
- **Risk:** longest letters (Z) run about 1.7 seconds. Test whether this slows typing too much. Group signatures G2 and G5 may be confused and must be tested.

### Code C: Braille six-dot rhythm
Six time slots for dots 1 to 6. Present dot = pulse 80, absent dot = silence 80. Users who know Braille transfer directly.

| a 1 | b 1,2 | c 1,4 | d 1,4,5 | e 1,5 | f 1,2,4 | g 1,2,4,5 | h 1,2,5 | i 2,4 |
|---|---|---|---|---|---|---|---|---|
| j 2,4,5 | k 1,3 | l 1,2,3 | m 1,3,4 | n 1,3,4,5 | o 1,3,5 | p 1,2,3,4 | q 1,2,3,4,5 | r 1,2,3,5 |
| s 2,3,4 | t 2,3,4,5 | u 1,3,6 | v 1,2,3,6 | w 2,4,5,6 | x 1,3,4,6 | y 1,3,4,5,6 | z 1,3,5,6 | |

- **Strength:** ideal for Braille readers, fixed length (about 1 second).
- **Risk:** needs Braille knowledge, and similar dot rhythms may blur on weak motors. Consider a second variant that uses a long pulse to mark the column break (dots 1-3, then 4-6).

### Code D: Keyboard position code (optional comparison)
Pulse group 1 = row (1, 2 or 3 pulses), pause, pulse group 2 = position in row (1 to 10). Easy logic, but position counts up to 10 are too long, so evaluate only if A to C fail.

## 5. Grouping strategy for letters

Groupings to compare:
1. **Vowel versus consonant** (Code A).
2. **Alphabet chunks** of about 5 (Code B).
3. **Frequency groups:** put the most frequent English letters (E, T, A, O, I, N, S, R, H) in the shortest, most distinct patterns, so common typing is fast. Measure the average pattern length weighted by letter frequency.
4. **Confusability groups:** after a pilot, cluster letters that users confuse and redesign so each cluster differs in the first 300 ms.

**Pattern quality metrics to compute for every code**
- Total duration per letter and the frequency-weighted average.
- **Edit distance** between every pair of patterns (a larger minimum is better).
- Number of distinct opening signals.
- Confusion matrix from user tests (the real measure).

**Selection rule:** choose the code with the highest accuracy after the training session, then break ties on average duration, then on learning time.

## 6. App identity and event patterns

- Give each app a pattern of 3 to 7 elements with a **distinct opening** that no letter uses (for example, begin with two very long buzzes of 500).
- Group apps by category so related apps share an opening: communication, browsing, media, utility.
- Test app patterns for confusion against letters and events.
- Events are fixed for all users: space, delete, enter, error. Make error the most obviously different (rapid buzzing).

Starting values:

| Item | Pattern |
|---|---|
| Space | `[150,120,150]` |
| Delete | `[60,60,60,60,60]` |
| Enter | `[500]` |
| Error | `[40,40,40,40,40,40,40,40]` |
| Phone | `[300,150,300,150,300]` |
| Messages | `[80,100,80,100,300]` |
| Browser | `[300,100,80,100,80]` |

These are placeholders to be refined by testing.

## 7. Experiment plan

**Step 1: Device measurement.** Use the phone accelerometer to measure actual pulse and gap length, ramp time and touch-to-vibration latency on 3 or more phones. Output: a table of minimum reliable pulse length per device.

**Step 2: Pilot (small, informal).** Sighted participants with eyes closed and headphones, to catch obvious confusions. This is a pilot only and cannot represent deafblind users.

**Step 3: Main study (with ethics approval).**
- Participants: blind and deafblind users, recruited through accessibility organizations.
- Design: within-subject, counterbalanced order of Codes A, B and C.
- Task 1: identify a random pattern (letter). Task 2: type short words. Task 3: identify app versus letter patterns.
- Sessions: short, with rest breaks to prevent fingertip fatigue.

**Step 4: Analysis (Python).**
- Accuracy per letter, per group and per code.
- Confusion matrix and the top 10 confused pairs.
- Time to reach 90% accuracy.
- Typing speed (words per minute) and error rate.
- Simple statistics (paired tests or non-parametric equivalents) for code comparison.
- Optional: information transfer in bits from the confusion matrix, a standard way to compare haptic codes.

**Data to log per trial:** participant id (anonymous), device model, code, pattern shown, answer, response time, session number.

## 8. Shared pattern file format

```json
{
  "version": 1,
  "code": "B",
  "timing": {"tick": 60, "tickGap": 90, "prefixGap": 250},
  "groups": {
    "G1": {"letters": ["A","E","I","O","U"], "signature": [380]},
    "G2": {"letters": ["B","C","D","F","G"], "signature": [200,100,200]},
    "G3": {"letters": ["H","J","K","L","M"], "signature": [80,100,300]},
    "G4": {"letters": ["N","P","Q","R","S"], "signature": [300,100,80]},
    "G5": {"letters": ["T","V","W","X","Y","Z"], "signature": [150,100,150,100,150]}
  },
  "events": {"space": [150,120,150], "delete": [60,60,60,60,60], "enter": [500]},
  "apps": {"com.android.phone": [300,150,300,150,300]}
}
```

A generator script should expand groups into full per-letter arrays, so researchers change a group once and all its letters update.

## 9. Decision log (append only)

| Date | Decision | Reason |
|---|---|---|
| (start) | Android only | Foreground-app detection and flexible keyboard only possible on Android |
| (start) | Compare Codes A, B, C | Different tradeoffs: speed, learnability, Braille transfer |

## 10. Working instructions for Claude

1. Treat this file as the source of truth. When the user provides new material, summarise how it changes sections 4 to 7 and add a row to the decision log.
2. Never invent study results, participant numbers or citations. Use `[TO BE MEASURED]` or `[CITATION NEEDED]`. When citing literature on tactile perception or haptic codes, tell the user to verify each reference.
3. Keep every pattern as an alternating on/off millisecond array, starting with vibrate.
4. When proposing new patterns, compute and report total duration and the minimum edit distance to existing patterns.
5. Respect Android limits (no frequency control, amplitude only on some devices).
6. Be honest about the pilot versus real users: sighted blindfolded testers do not represent deafblind users.
7. Prefer short, runnable steps. For code, give the file path and Kotlin or Python source.
