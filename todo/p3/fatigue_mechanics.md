# TODO: Fatigue Mechanics

Implement rules for sleep deprivation and exhaustion.

## Proposed Mechanics
- **Exhaustion State**: Add a `fatigueLevel` to the `Character` state.
- **Stat Penalties**: If a character goes 24 hours without sleep, they take a cumulative -2 penalty to all Checks and potentially a reduction in MOVE.
- **Recovery**: Define how many hours of "Good Rest" are needed to clear fatigue levels.
- **System Tags**:
    - `[FATIGUE: +1]`: Increments the fatigue level.
    - `[REST: X hours]`: Resets or decrements fatigue.

## Rule Reference (Corebook)
> "Characters who do not get at least 6 hours of sleep in a 24-hour period suffer a -2 penalty to all actions until they get a good night's sleep."
