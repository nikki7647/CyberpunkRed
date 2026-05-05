# Tension Meter System

## Objective
Implement a hidden "Tension" variable in the Kotlin Engine that tracks the rising stakes of a scene and triggers mechanical or narrative escalations when it reaches specific thresholds.

## Mechanism
- **Tension Tracking**: The `GameState` will maintain a `tensionLevel` (0-100).
- **Increments**:
    - **Passive**: +1 per turn of inactivity or "safe" investigation.
    - **Active**: +5 to +20 for loud actions, failed stealth, or combat.
    - **Critical**: Jumps to 50+ immediately if the alarm is raised.
- **Threshold Triggers**:
    - **Low (25)**: Gemini is instructed to add "Atmospheric Cues" (e.g., distant sirens, nervous NPCs).
    - **Medium (50)**: Gemini must introduce a "Minor Complication" (e.g., a locked door, a nosy neighbor).
    - **High (75)**: Engine injects `[GM_ACTION: ESCALATE]`. Gemini must introduce a direct threat.
    - **Maximum (100)**: Immediate scene transition or lethal escalation.

## Engine Integration
- Add `tensionLevel` to `GameState`.
- Implement `adjustTension(amount: Int)` in `StateManager.kt`.
- Create a logic check in `GameStateManager` that appends `[TENSION_STATUS: level]` to every prompt.

## Task List
- [ ] Add `tension` property to the game state models.
- [ ] Define tension increment rules for different types of actions.
- [ ] Implement the prompt injection logic to notify Gemini of the current tension.
- [ ] Create instructions in the system prompt on how Gemini should narrate based on tension levels.
