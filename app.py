import pandas as pd
import matplotlib.pyplot as plt
import os

def assign_grade(average):
    if average >= 85:
        return "Distinction"
    elif average >= 40:
        return "Pass"
    else:
        return "Fail"

def main():
    print("\n" + "="*60)
    print("Student Performance Analyzer".center(60))
    print("="*60 + "\n")
    
    print("📂 Reading input.csv...")
    try:
        df = pd.read_csv('input.csv')
        print(f"Loaded {len(df)} students\n")
    except FileNotFoundError:
        print("Input.csv not found!")
        return
    except Exception as e:
        print(f"Error reading CSV: {e}")
        return
    
    print("Calculating......")
    
    df['Total'] = df['Math'] + df['Science'] + df['English'] + df['Computer']
    df['Average'] = ((df['Math'] + df['Science'] + df['English'] + df['Computer']) / 4).round(2)
    df['Grade'] = df['Average'].apply(assign_grade)
    
    
    print("✅ Calculations completed\n")
    
    print("="*60)
    print("STUDENT RESULTS".center(60))
    print("="*60)
    print(df.to_string(index=False))
    print("="*60 + "\n")
    
    print("CLASS PERFORMANCE")
    print("-"*60)
    print(f"Total Students:        {len(df)}")
    print(f"Class Average:         {df['Average'].mean():.2f}")
    print(f"Highest Average:       {df['Average'].max():.2f} ({df.loc[df['Average'].idxmax(), 'Name']})")
    print(f"Lowest Average:        {df['Average'].min():.2f} ({df.loc[df['Average'].idxmin(), 'Name']})")
    print(f"Distinction Count:     {len(df[df['Grade'] == 'Distinction'])}")
    print(f"Pass Count:            {len(df[df['Grade'] == 'Pass'])}")
    print(f"Fail Count:            {len(df[df['Grade'] == 'Fail'])}")
    print("-"*60 + "\n")
    
    df.to_csv('output.csv', index=False)
    print("✅ Results saved to output.csv\n")
    
    plt.figure(figsize=(12, 6))
    
    colors = []
    for grade in df['Grade']:
        if grade == 'Distinction':
            colors.append('green')
        elif grade == 'Fail':
            colors.append('red')
        else:
            colors.append('blue')
    
    plt.bar(df['Name'], df['Average'], color=colors, alpha=0.7, edgecolor='black')
    
    plt.xlabel('Student Name', fontsize=12, fontweight='bold')
    plt.ylabel('Average Marks', fontsize=12, fontweight='bold')
    plt.title('Student Performance Chart', fontsize=14, fontweight='bold')
    plt.xticks(rotation=45, ha='right')
    plt.ylim(0, 100)
    
    plt.grid(axis='y', alpha=0.3, linestyle='--')
    
    from matplotlib.patches import Patch
    legend_elements = [
        Patch(facecolor='green', alpha=0.7, label='Distinction (≥85)'),
        Patch(facecolor='blue', alpha=0.7, label='Pass (60-84)'),
        Patch(facecolor='red', alpha=0.7, label='Fail (<60)')
    ]
    plt.legend(handles=legend_elements, loc='upper right')
    
    plt.tight_layout()
    plt.savefig('performance_chart.png', dpi=300, bbox_inches='tight')
    print("Chart saved as performance_chart.png\n")
    
    print("\nGenerated Files:")
    print("  - output.csv (Student results)")
    print("  - performance_chart.png (Performance visualization)")
    print("\n")

if __name__ == "__main__":
    main()
