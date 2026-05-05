# TODO: Natural Healing & Stabilizing

Implement the canonical Cyberpunk RED healing rates and stabilization mechanics.

## Proposed Mechanics

### 1. Stabilization (The Golden Hour)
- **Problem**: Currently, when HP is lost, there's no "dying" or "critical" state.
- **Solution**: 
    - If a character is at 0 HP, they are **Dying**.
    - A `Stabilize` action (First Aid DV 10 or Paramedic DV 13) is required to stop the Death Save clock.
- **Logic**: Add a `isStabilized` boolean to `Character.kt`.

### 2. Natural Healing Rates
- **Logic**: A stabilized character heals at a rate determined by their **BODY** stat and **Lifestyle**.
    - **Base Rate**: `BODY` HP per full day of rest.
    - **Lifestyle Modifiers**:
        - Kibble: -2 HP/day
        - Generic Prepak: +0 HP/day
        - Good Prepak: +2 HP/day
        - Fresh Food / Luxury: +4 HP/day
- **Engine Logic**: Update `TimeManager.kt` to trigger a `healCharacters(daysPassed)` function whenever `[TIME_PASSED]` crosses a 24-hour threshold.

## Rule Reference (Corebook)
> "While a Character is at 0 HP, they are Dying. They must be Stabilized before they can begin Natural Healing. Once Stabilized, a Character heals a number of HP equal to their BODY for each full day of rest."
