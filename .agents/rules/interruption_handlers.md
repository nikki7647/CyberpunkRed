---
trigger: always_on
---

# Interruption Handler Implementation Guide

When implementing a new interactive mechanic (e.g., Cyberdeck programs, Aimed Shots, Humanity loss), follow this pattern:

1. **Define a GameEvent**: Add a new event type to `GameEvent.kt` that carries the necessary data for the interaction.
2. **Implement InterruptionHandler**: Create a new singleton `object` (e.g., `CombatHandler`) that implements the `InterruptionHandler` interface.
3. **Subscribe to Event**: In the `init` block of the handler, subscribe to the relevant `GameEvent`. Set a internal `pending` flag to `true` when the event is received.
4. **Register the Handler**: Add a call to `register(YourHandler)` in `HandlerRegistry.init()`. This is critical to avoid "Lazy Initialization" bugs where the handler misses events because it hasn't been accessed yet.
5. **Handle Logic**:
    - `hasPendingInterruption()`: Return the `pending` flag.
    - `handle()`: Display the menu using `println`, capture input using the `scanner`, update the `GameState`, reset the `pending` flag, and return a `[System]` string for narration.
6. **Trigger the Event**: In `StateManager.kt` (for AI tags) or other engine logic, use `EventManager.broadcast(YourEvent(...))` to trigger the interaction.

## Anti-Patterns to Avoid
- **Narrative Calculation**: Never let the AI "narrate" the result of a complex mechanical choice before the engine has processed it.
- **Lazy Initialization**: Never rely on a handler being accessed by accident. Always register it in `HandlerRegistry`.
- **Inconsistent Returns**: Ensure the `handle()` method returns a clear, structured system prompt so the AI knows exactly what happened mechanically.
