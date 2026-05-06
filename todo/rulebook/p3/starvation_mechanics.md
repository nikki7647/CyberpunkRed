# Todo: Starvation and Fatigue Mechanics

## Description
Implement the mechanical consequences of a player being unable to afford their lifestyle or choosing to starve.

## Requirements
- Track consecutive days without food.
- Apply **-2 HP/day** damage for starvation.
- Apply the **Fatigued** condition (-2 to all Actions and Move) when starvation or homelessness rules are triggered.
- Integration with the `lifestyle_rules.txt` for narrative enforcement.
