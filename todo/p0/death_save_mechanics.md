# TODO: Death Save Mechanics

Implement the "Roll Under" system for surviving Mortally Wounded states.

## Proposed Mechanics
- **Mortally Wounded State**: Define a condition where HP reaches 0.
- **Death Save Roll**: 
    - At the start of every turn while Mortally Wounded, the player must roll a 1d10.
    - **Success**: If the roll is **LESS THAN** the character's BODY Stat.
    - **Failure**: If the roll is equal to or greater than the BODY Stat, the character dies.
- **Scaling Difficulty**: Each subsequent Death Save increases the "Death Count," effectively reducing the threshold for success.
- **System Tag**: `[ROLL_DEATH_SAVE]`

## Rule Reference (Corebook)
> "When you are Mortally Wounded, you must make a Death Save at the start of every turn... Roll a 1d10. If you roll under your BODY, you live to see another turn."
