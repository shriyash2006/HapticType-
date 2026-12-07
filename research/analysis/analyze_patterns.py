#!/usr/bin/env python3
"""
Pattern Analysis Tool for HapticType Research
Analyzes confusion matrices, accuracy, and learning curves
"""

import json
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import seaborn as sns
from pathlib import Path
from typing import Dict, List, Tuple
from scipy import stats
from sklearn.metrics import confusion_matrix, accuracy_score

# Set up plotting style
sns.set_style("whitegrid")
plt.rcParams['figure.figsize'] = (12, 8)


class PatternAnalyzer:
    """Analyzes experimental data for pattern recognition."""
    
    def __init__(self, data_path: str):
        """
        Initialize analyzer with data file.
        
        Args:
            data_path: Path to CSV file with columns:
                - participant_id
                - device_model
                - code (A, B, or C)
                - session_number
                - trial_number
                - pattern_shown
                - pattern_answered
                - response_time_ms
                - timestamp
        """
        self.df = pd.read_csv(data_path)
        self.validate_data()
    
    def validate_data(self):
        """Check that required columns exist."""
        required = ['participant_id', 'code', 'pattern_shown', 
                   'pattern_answered', 'response_time_ms']
        missing = [col for col in required if col not in self.df.columns]
        if missing:
            raise ValueError(f"Missing required columns: {missing}")
    
    def calculate_accuracy_per_code(self) -> pd.DataFrame:
        """Calculate overall accuracy for each code."""
        self.df['correct'] = self.df['pattern_shown'] == self.df['pattern_answered']
        
        accuracy = self.df.groupby('code').agg({
            'correct': ['mean', 'sum', 'count'],
            'response_time_ms': 'mean'
        }).round(3)
        
        accuracy.columns = ['accuracy', 'correct_count', 'total_trials', 'avg_response_time']
        return accuracy
    
    def calculate_accuracy_per_letter(self, code: str) -> pd.DataFrame:
        """Calculate accuracy for each letter in a specific code."""
        code_data = self.df[self.df['code'] == code]
        code_data['correct'] = code_data['pattern_shown'] == code_data['pattern_answered']
        
        letter_accuracy = code_data.groupby('pattern_shown').agg({
            'correct': ['mean', 'sum', 'count']
        }).round(3)
        
        letter_accuracy.columns = ['accuracy', 'correct_count', 'total_trials']
        return letter_accuracy.sort_values('accuracy')
    
    def generate_confusion_matrix(self, code: str) -> Tuple[np.ndarray, List[str]]:
        """
        Generate confusion matrix for a specific code.
        
        Returns:
            Tuple of (confusion_matrix, labels)
        """
        code_data = self.df[self.df['code'] == code]
        
        # Get all unique letters (shown or answered)
        all_letters = sorted(set(
            list(code_data['pattern_shown'].unique()) +
            list(code_data['pattern_answered'].unique())
        ))
        
        cm = confusion_matrix(
            code_data['pattern_shown'],
            code_data['pattern_answered'],
            labels=all_letters
        )
        
        return cm, all_letters
    
    def plot_confusion_matrix(self, code: str, output_path: str = None):
        """Plot and optionally save confusion matrix heatmap."""
        cm, labels = self.generate_confusion_matrix(code)
        
        # Normalize by row (true label)
        cm_normalized = cm.astype('float') / cm.sum(axis=1)[:, np.newaxis]
        
        plt.figure(figsize=(14, 12))
        sns.heatmap(cm_normalized, annot=True, fmt='.2f', cmap='Blues',
                   xticklabels=labels, yticklabels=labels,
                   cbar_kws={'label': 'Proportion'})
        plt.title(f'Confusion Matrix - Code {code}', fontsize=16)
        plt.xlabel('Predicted Letter', fontsize=12)
        plt.ylabel('True Letter', fontsize=12)
        plt.tight_layout()
        
        if output_path:
            plt.savefig(output_path, dpi=300, bbox_inches='tight')
            print(f"Confusion matrix saved to: {output_path}")
        else:
            plt.show()
        
        plt.close()
    
    def find_most_confused_pairs(self, code: str, top_n: int = 10) -> pd.DataFrame:
        """Find the most frequently confused letter pairs."""
        cm, labels = self.generate_confusion_matrix(code)
        
        # Collect off-diagonal confusions
        confusions = []
        for i, true_letter in enumerate(labels):
            for j, pred_letter in enumerate(labels):
                if i != j and cm[i, j] > 0:
                    confusions.append({
                        'true_letter': true_letter,
                        'predicted_as': pred_letter,
                        'count': cm[i, j],
                        'rate': cm[i, j] / cm[i, :].sum()
                    })
        
        df_confusions = pd.DataFrame(confusions)
        return df_confusions.sort_values('count', ascending=False).head(top_n)
    
    def calculate_learning_curve(self, code: str) -> pd.DataFrame:
        """Calculate accuracy over session numbers."""
        code_data = self.df[self.df['code'] == code].copy()
        code_data['correct'] = code_data['pattern_shown'] == code_data['pattern_answered']
        
        learning = code_data.groupby('session_number').agg({
            'correct': ['mean', 'std', 'count'],
            'response_time_ms': 'mean'
        }).round(3)
        
        learning.columns = ['accuracy', 'std', 'n_trials', 'avg_response_time']
        return learning
    
    def plot_learning_curves(self, output_path: str = None):
        """Plot learning curves for all codes."""
        fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5))
        
        for code in self.df['code'].unique():
            learning = self.calculate_learning_curve(code)
            
            # Accuracy plot
            ax1.plot(learning.index, learning['accuracy'], marker='o', label=f'Code {code}')
            ax1.fill_between(learning.index,
                            learning['accuracy'] - learning['std'],
                            learning['accuracy'] + learning['std'],
                            alpha=0.2)
            
            # Response time plot
            ax2.plot(learning.index, learning['avg_response_time'], marker='s', label=f'Code {code}')
        
        ax1.set_xlabel('Session Number', fontsize=12)
        ax1.set_ylabel('Accuracy', fontsize=12)
        ax1.set_title('Learning Curve: Accuracy', fontsize=14)
        ax1.legend()
        ax1.grid(True, alpha=0.3)
        ax1.set_ylim(0, 1.1)
        
        ax2.set_xlabel('Session Number', fontsize=12)
        ax2.set_ylabel('Response Time (ms)', fontsize=12)
        ax2.set_title('Learning Curve: Speed', fontsize=14)
        ax2.legend()
        ax2.grid(True, alpha=0.3)
        
        plt.tight_layout()
        
        if output_path:
            plt.savefig(output_path, dpi=300, bbox_inches='tight')
            print(f"Learning curves saved to: {output_path}")
        else:
            plt.show()
        
        plt.close()
    
    def compare_codes_statistical(self) -> Dict:
        """
        Perform statistical comparison between codes.
        Uses Friedman test (non-parametric alternative to repeated-measures ANOVA).
        """
        # Calculate accuracy per participant per code
        participant_accuracy = self.df.copy()
        participant_accuracy['correct'] = (
            participant_accuracy['pattern_shown'] == participant_accuracy['pattern_answered']
        )
        
        pivot = participant_accuracy.groupby(['participant_id', 'code'])['correct'].mean().unstack()
        
        # Friedman test
        codes = pivot.columns.tolist()
        samples = [pivot[code].dropna().values for code in codes]
        
        if len(samples) >= 2 and all(len(s) > 0 for s in samples):
            statistic, p_value = stats.friedmanchisquare(*samples)
            
            # Pairwise comparisons (Wilcoxon signed-rank test)
            pairwise = {}
            for i, code1 in enumerate(codes):
                for code2 in codes[i+1:]:
                    # Match participants
                    paired_data = pivot[[code1, code2]].dropna()
                    if len(paired_data) >= 5:
                        stat, p = stats.wilcoxon(paired_data[code1], paired_data[code2])
                        pairwise[f'{code1}_vs_{code2}'] = {'statistic': stat, 'p_value': p}
            
            return {
                'friedman_statistic': statistic,
                'friedman_p_value': p_value,
                'pairwise_comparisons': pairwise,
                'mean_accuracy_by_code': pivot.mean().to_dict()
            }
        else:
            return {'error': 'Insufficient data for statistical comparison'}
    
    def generate_full_report(self, output_dir: str = 'results'):
        """Generate complete analysis report with plots and tables."""
        output_path = Path(output_dir)
        output_path.mkdir(parents=True, exist_ok=True)
        
        print("=" * 60)
        print("HapticType Pattern Analysis Report")
        print("=" * 60)
        
        # Overall accuracy by code
        print("\n1. Overall Accuracy by Code:")
        print(self.calculate_accuracy_per_code())
        
        # Statistical comparison
        print("\n2. Statistical Comparison:")
        stats_results = self.compare_codes_statistical()
        if 'error' not in stats_results:
            print(f"   Friedman test: χ² = {stats_results['friedman_statistic']:.3f}, "
                  f"p = {stats_results['friedman_p_value']:.4f}")
            print("\n   Pairwise comparisons (Wilcoxon):")
            for pair, result in stats_results['pairwise_comparisons'].items():
                print(f"      {pair}: W = {result['statistic']:.1f}, p = {result['p_value']:.4f}")
        else:
            print(f"   {stats_results['error']}")
        
        # Per-code analysis
        for code in self.df['code'].unique():
            print(f"\n3. Code {code} - Letter-Level Accuracy (bottom 10):")
            letter_acc = self.calculate_accuracy_per_letter(code)
            print(letter_acc.head(10))
            
            print(f"\n4. Code {code} - Most Confused Pairs:")
            confused = self.find_most_confused_pairs(code)
            print(confused.to_string(index=False))
            
            # Generate confusion matrix plot
            cm_path = output_path / f'confusion_matrix_code_{code}.png'
            self.plot_confusion_matrix(code, str(cm_path))
        
        # Learning curves
        learning_path = output_path / 'learning_curves.png'
        self.plot_learning_curves(str(learning_path))
        
        print(f"\n{'=' * 60}")
        print(f"Analysis complete. Results saved to: {output_path}")
        print(f"{'=' * 60}")


def main():
    """Main entry point."""
    import argparse
    
    parser = argparse.ArgumentParser(description='Analyze HapticType experimental data')
    parser.add_argument('data_file', help='Path to CSV data file')
    parser.add_argument('--output', '-o', default='results', help='Output directory for results')
    
    args = parser.parse_args()
    
    analyzer = PatternAnalyzer(args.data_file)
    analyzer.generate_full_report(args.output)


if __name__ == '__main__':
    main()
