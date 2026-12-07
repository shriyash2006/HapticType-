#!/usr/bin/env python3
"""
Pattern Generator for HapticType
Generates and validates vibration patterns from group definitions
"""

import json
import sys
from typing import Dict, List, Any
from pathlib import Path


def generate_group_based_patterns(config: Dict[str, Any]) -> Dict[str, List[int]]:
    """
    Generate full letter patterns from group definitions (Code B style).
    
    Args:
        config: Pattern configuration with groups
        
    Returns:
        Dictionary mapping letters to full vibration arrays
    """
    if 'groups' not in config:
        return config.get('letters', {})
    
    timing = config['timing']
    tick = timing['tick']
    tick_gap = timing['tickGap']
    prefix_gap = timing['prefixGap']
    
    letters = {}
    
    for group_name, group_data in config['groups'].items():
        signature = group_data['signature']
        group_letters = group_data['letters']
        
        for position, letter in enumerate(group_letters, start=1):
            # Build pattern: signature + gap + position_ticks
            pattern = signature.copy()
            pattern.append(prefix_gap)
            
            # Add position ticks
            for tick_num in range(position):
                pattern.append(tick)
                if tick_num < position - 1:  # Don't add gap after last tick
                    pattern.append(tick_gap)
            
            letters[letter] = pattern
    
    return letters


def generate_morse_patterns(config: Dict[str, Any]) -> Dict[str, List[int]]:
    """
    Generate Morse code patterns for consonants (Code A style).
    
    Args:
        config: Pattern configuration with timing
        
    Returns:
        Dictionary mapping letters to Morse vibration arrays
    """
    timing = config['timing']
    dot = timing.get('dot', 70)
    dash = timing.get('dash', 230)
    gap = timing.get('gap', 110)
    
    # International Morse Code
    morse_map = {
        'A': '.-', 'B': '-...', 'C': '-.-.', 'D': '-..', 'E': '.',
        'F': '..-.', 'G': '--.', 'H': '....', 'I': '..', 'J': '.---',
        'K': '-.-', 'L': '.-..', 'M': '--', 'N': '-.', 'O': '---',
        'P': '.--.', 'Q': '--.-', 'R': '.-.', 'S': '...', 'T': '-',
        'U': '..-', 'V': '...-', 'W': '.--', 'X': '-..-', 'Y': '-.--',
        'Z': '--..'
    }
    
    patterns = {}
    for letter, morse in morse_map.items():
        pattern = []
        for i, char in enumerate(morse):
            if char == '.':
                pattern.append(dot)
            elif char == '-':
                pattern.append(dash)
            
            # Add gap between elements (but not after last)
            if i < len(morse) - 1:
                pattern.append(gap)
        
        patterns[letter] = pattern
    
    return patterns


def generate_braille_patterns(config: Dict[str, Any]) -> Dict[str, List[int]]:
    """
    Generate Braille six-dot rhythm patterns (Code C style).
    
    Args:
        config: Pattern configuration with braille dots and timing
        
    Returns:
        Dictionary mapping letters to Braille vibration arrays
    """
    if 'brailleDots' not in config:
        return config.get('letters', {})
    
    timing = config['timing']
    dot_present = timing.get('dotPresent', 80)
    dot_absent = timing.get('dotAbsent', 80)
    
    braille_dots = config['brailleDots']
    patterns = {}
    
    for letter, dots in braille_dots.items():
        pattern = []
        # Six dot positions
        for dot_position in range(1, 7):
            if dot_position in dots:
                pattern.append(dot_present)
            else:
                # Absent dot: add 0 duration pulse (pause)
                if pattern:  # Don't start with pause
                    pattern.append(0)
                pattern.append(dot_absent)
        
        patterns[letter] = pattern
    
    return patterns


def calculate_pattern_duration(pattern: List[int]) -> int:
    """Calculate total duration of a pattern in milliseconds."""
    return sum(pattern)


def calculate_edit_distance(pattern1: List[int], pattern2: List[int]) -> int:
    """
    Calculate Levenshtein edit distance between two patterns.
    
    Returns minimum number of insertions, deletions, or substitutions
    needed to transform one pattern into another.
    """
    m, n = len(pattern1), len(pattern2)
    dp = [[0] * (n + 1) for _ in range(m + 1)]
    
    for i in range(m + 1):
        dp[i][0] = i
    for j in range(n + 1):
        dp[0][j] = j
    
    for i in range(1, m + 1):
        for j in range(1, n + 1):
            if pattern1[i-1] == pattern2[j-1]:
                dp[i][j] = dp[i-1][j-1]
            else:
                dp[i][j] = 1 + min(dp[i-1][j], dp[i][j-1], dp[i-1][j-1])
    
    return dp[m][n]


def validate_pattern(pattern: List[int], code_name: str) -> List[str]:
    """
    Validate a pattern for usability issues.
    
    Returns list of warning messages.
    """
    warnings = []
    
    # Check total duration
    duration = calculate_pattern_duration(pattern)
    if duration > 2000:
        warnings.append(f"Pattern too long: {duration}ms (recommend < 2000ms)")
    
    # Check for very short pulses that may not be felt
    for i, value in enumerate(pattern):
        if i % 2 == 0 and 0 < value < 40:  # Vibrate pulses
            warnings.append(f"Very short pulse at position {i}: {value}ms (may not be felt)")
    
    # Check for very short gaps
    for i, value in enumerate(pattern):
        if i % 2 == 1 and 0 < value < 50:  # Gap pulses
            warnings.append(f"Very short gap at position {i}: {value}ms (may blur together)")
    
    # Check alternating structure (should start with vibrate)
    if len(pattern) > 0 and pattern[0] == 0:
        warnings.append("Pattern starts with pause (should start with vibration)")
    
    return warnings


def analyze_code(config: Dict[str, Any]) -> Dict[str, Any]:
    """
    Analyze a pattern code for quality metrics.
    
    Returns analysis dictionary with durations, distances, etc.
    """
    letters = config.get('letters', {})
    
    if not letters or len(letters) < 26:
        return {'error': 'Incomplete letter set'}
    
    # Calculate durations
    durations = {letter: calculate_pattern_duration(pattern) 
                 for letter, pattern in letters.items()}
    
    avg_duration = sum(durations.values()) / len(durations)
    max_duration = max(durations.values())
    min_duration = min(durations.values())
    
    # Calculate minimum edit distance between all pairs
    min_edit_distance = float('inf')
    most_similar_pair = None
    
    letter_list = sorted(letters.keys())
    for i, letter1 in enumerate(letter_list):
        for letter2 in letter_list[i+1:]:
            dist = calculate_edit_distance(letters[letter1], letters[letter2])
            if dist < min_edit_distance:
                min_edit_distance = dist
                most_similar_pair = (letter1, letter2)
    
    # Collect warnings
    all_warnings = {}
    for letter, pattern in letters.items():
        warnings = validate_pattern(pattern, config['code'])
        if warnings:
            all_warnings[letter] = warnings
    
    return {
        'code': config['code'],
        'description': config.get('description', ''),
        'durations': {
            'average_ms': round(avg_duration, 1),
            'min_ms': min_duration,
            'max_ms': max_duration,
            'per_letter': durations
        },
        'edit_distance': {
            'minimum': min_edit_distance,
            'most_similar_pair': most_similar_pair
        },
        'warnings': all_warnings,
        'total_letters': len(letters)
    }


def main():
    """Main entry point for pattern generation and analysis."""
    if len(sys.argv) < 2:
        print("Usage: pattern_generator.py <input_json> [--analyze] [--output <file>]")
        sys.exit(1)
    
    input_file = Path(sys.argv[1])
    if not input_file.exists():
        print(f"Error: File not found: {input_file}")
        sys.exit(1)
    
    with open(input_file, 'r') as f:
        config = json.load(f)
    
    # Determine code type and generate patterns if needed
    code = config.get('code', 'A')
    
    if code == 'B' and 'groups' in config:
        # Regenerate patterns from groups
        generated_letters = generate_group_based_patterns(config)
        config['letters'] = generated_letters
        print(f"Generated {len(generated_letters)} letter patterns from groups")
    
    # Analyze patterns
    if '--analyze' in sys.argv:
        analysis = analyze_code(config)
        print("\n=== Pattern Analysis ===")
        print(f"Code: {analysis['code']}")
        print(f"Description: {analysis['description']}")
        print(f"\nDurations:")
        print(f"  Average: {analysis['durations']['average_ms']}ms")
        print(f"  Range: {analysis['durations']['min_ms']}ms - {analysis['durations']['max_ms']}ms")
        print(f"\nEdit Distance:")
        print(f"  Minimum: {analysis['edit_distance']['minimum']}")
        print(f"  Most similar pair: {analysis['edit_distance']['most_similar_pair']}")
        
        if analysis['warnings']:
            print(f"\nWarnings found for {len(analysis['warnings'])} letters:")
            for letter, warnings in list(analysis['warnings'].items())[:5]:
                print(f"  {letter}: {warnings[0]}")
            if len(analysis['warnings']) > 5:
                print(f"  ... and {len(analysis['warnings']) - 5} more")
        else:
            print("\nNo warnings found!")
    
    # Output to file if requested
    if '--output' in sys.argv:
        output_idx = sys.argv.index('--output') + 1
        if output_idx < len(sys.argv):
            output_file = Path(sys.argv[output_idx])
            with open(output_file, 'w') as f:
                json.dump(config, f, indent=2)
            print(f"\nOutput written to: {output_file}")


if __name__ == '__main__':
    main()
