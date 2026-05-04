# TODO: Pure Stat Mechanics

Implement support for checks that rely solely on a character's raw Statistics without an associated Skill.

## Proposed Mechanics
- **New Tag**: `[ROLL_STAT: STAT_NAME, DV: X]`
- **Engine Logic**: 
    - Update `StateManager` to parse the new tag.
    - Implement a `rollStat(statName: String)` method in `Character.kt` that returns `STAT + 1d10`.
- **Stat Mapping**: Support all core stats (INT, REF, DEX, TECH, COOL, WILL, MOVE, BODY, EMP).

## Rule Reference (Corebook)
> "When a task is a matter of raw ability... the GM may call for a Stat Check. Roll 1d10 + the character's appropriate Statistic."
