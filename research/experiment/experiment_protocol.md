# HapticType Experiment Protocol

## Study Design

**Type:** Within-subject, counterbalanced  
**Independent Variable:** Vibration code (A, B, C)  
**Dependent Variables:** Accuracy, response time, learning rate

## Participants

### Inclusion Criteria
- Blind or deafblind adults (18+)
- Proficient smartphone users
- No severe peripheral neuropathy affecting fingertip sensitivity

### Recruitment
- Partner with accessibility organizations
- N = 15-30 participants (target)
- Counterbalanced order assignment to control for learning effects

### Ethics
- IRB/Ethics approval required before recruitment
- Informed consent (audio format)
- Right to withdraw at any time
- Compensation for time

## Equipment

### Required
- 3+ Android devices with different motor types
  - 1× older device with ERM motor (e.g., Samsung Galaxy S7)
  - 2× newer devices with LRA motor (e.g., Pixel 6, Samsung S21)
- Headphones (noise-canceling) for sighted participants
- Comfortable seating
- Recording device for verbal responses

### Software
- HapticType keyboard app installed
- Research mode enabled for data logging

## Procedure

### Session 1: Training (60 minutes)
1. **Introduction (10 min)**
   - Explain study purpose and procedure
   - Confirm consent
   - Demonstrate feel-before-commit interaction
   
2. **Code Assignment (5 min)**
   - Assign participant to Code order (e.g., A→B→C, B→C→A, etc.)
   - Set comfortable speed and intensity
   
3. **Training Phase (30 min)**
   - Learn 26 letters with Code A (or first assigned code)
   - Quiz mode: random letter presented, participant identifies
   - Feedback on correct/incorrect
   - Continue until 80% accuracy or 30 minutes
   
4. **Break (5 min)**

5. **Testing Phase 1 (10 min)**
   - 52 trials: each letter presented twice, random order
   - No feedback during test
   - Record responses and timing

### Session 2 & 3: Additional Codes (45 minutes each)
1. **Training with new code (20 min)**
2. **Break (5 min)**
3. **Testing with new code (10 min)** - 52 trials
4. **Comparison task (10 min)**
   - Mixed letter and app patterns
   - Classify as "letter" or "app"

### Session 4: Typing Task (30 minutes)
1. **Free typing (15 min)**
   - Compose short messages using best-performing code
   - Measure: WPM, error rate
2. **Interview (15 min)**
   - Subjective preference
   - Difficulty ranking
   - Suggestions for improvement

## Data Collection

### Automated Logging (per trial)
- `participant_id` (anonymous UUID)
- `device_model`
- `code` (A, B, C)
- `session_number` (1-4)
- `trial_number`
- `pattern_shown` (letter A-Z or app/event name)
- `pattern_answered` (what participant said)
- `response_time_ms` (from pattern end to answer)
- `timestamp`

### Manual Recording
- Subjective difficulty ratings (1-5 scale)
- Preference ranking (1st, 2nd, 3rd)
- Qualitative feedback (open-ended)

## Counterbalancing

Order of code presentation:

| Group | Session 1 | Session 2 | Session 3 |
|-------|-----------|-----------|-----------|
| 1     | A         | B         | C         |
| 2     | A         | C         | B         |
| 3     | B         | A         | C         |
| 4     | B         | C         | A         |
| 5     | C         | A         | B         |
| 6     | C         | B         | A         |

## Analysis Plan

### Primary Outcomes
1. **Accuracy**: % correct identification per code
2. **Speed**: Average response time per code
3. **Learning rate**: Sessions to reach 90% accuracy

### Statistical Tests
- Friedman test for overall code comparison
- Wilcoxon signed-rank for pairwise code comparisons
- Confusion matrix analysis for letter-pair similarity
- Mixed-effects model for learning curves

### Secondary Analyses
- Device type (ERM vs LRA) × Code interaction
- Correlation: subjective preference vs objective accuracy
- Frequency-weighted accuracy (more weight on common letters)

## Safety & Comfort

- Limit sessions to 60 minutes maximum
- Mandatory 5-minute breaks
- Ask about fingertip fatigue
- Allow adjustment of vibration intensity
- Stop immediately if participant reports discomfort

## Pilot Study

Before main study:
1. Run 3-5 sighted participants (eyes closed, headphones)
2. Identify obvious confusions
3. Refine patterns if needed
4. Confirm procedure timing

## Data Management

- Store data encrypted
- Anonymize participant IDs
- Separate consent forms from data files
- Backup to secure server daily
- Destroy identifying data after study completion per ethics protocol

## Expected Timeline

- Ethics approval: 4-6 weeks
- Pilot study: 2 weeks
- Main data collection: 6-8 weeks
- Analysis & write-up: 4-6 weeks
- **Total: 4-6 months**
