---
trigger: always_on
---

# Interruption Handler Implementation Guide

When implementing a new interactive mechanic (e.g., Cyberdeck programs, Aimed Shots, Humanity loss), follow this pattern:

1. **Implement InterruptionHandler**: Create a new singleton `object` (e.g., `CombatHandler`) that implements the `InterruptionHandler` interface.
2. **Update GameState**: Add a field to `GameState.kt` (e.g., `pendingAction`) to track the data required for the interaction.
3. **Register the Handler**: Add a call to `register(YourHandler)` in `HandlerRegistry.init()`. This is critical to ensure the engine checks this handler during the game loop.
4. **Trigger the Interaction**: In `StateManager.kt` (for AI tags) or other engine logic, update the relevant field in `GameState` to trigger the handler.
5. **Handle Logic**:
    - `hasPendingInterruption()`: Return true if the relevant `GameState` field is not null or satisfies a condition.
    - `handle()`: Display the menu using `println`, capture input using the `scanner`, update the `GameState`, reset/nullify the trigger field, and return a `[System]` string for narration.

## Anti-Patterns to Avoid
- **Narrative Calculation**: Never let the AI "narrate" the result of a complex mechanical choice before the engine has processed it.
- **Lazy Initialization**: Never rely on a handler being accessed by accident. Always register it in `HandlerRegistry`.
- **Inconsistent Returns**: Ensure the `handle()` method returns a clear, structured system prompt so the AI knows exactly what happened mechanically.
