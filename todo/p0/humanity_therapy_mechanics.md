# TODO: Humanity Therapy Mechanics

Implement the "Therapy" system to allow characters to recover Humanity lost to cyberware or trauma.

## Proposed Mechanics

### 1. Therapy Types (Economy Sinks)
- **Standard Therapy**: 500eb. Recovers `2d6` Humanity. Requires 1 week of downtime.
- **Professional Therapy**: 1000eb. Recovers `4d6` Humanity. Requires 1 week of downtime.
- **Extreme Therapy**: 5000eb. Recovers `8d6` Humanity. Requires 2 weeks of downtime.

### 2. Implementation
- **New Tag**: `[START_THERAPY: "Type"]`
- **Engine Logic**: 
    - `GameStateManager` validates the eddies and sets a `therapyCompletionTime`.
    - `TimeManager` checks for completion during time-skips.
    - Characters cannot install new cyberware while in therapy.

### 3. Lifestyle Synergy
- High-end Lifestyles (Fresh Food/Luxury) provide a +2 bonus to the Humanity recovered during Therapy sessions.

## Rule Reference (Corebook)
> "Therapy is the only way to regain Humanity lost to cyberware. It costs time and money and represents intensive counseling and psychological re-alignment."
