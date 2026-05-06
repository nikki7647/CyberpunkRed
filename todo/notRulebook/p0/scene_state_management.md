# Scene State Management

## Objective
Implement a robust synchronization mechanism between the Gemini narrative and the Kotlin Engine to ensure scene consistency, track environment "props," and handle location transitions.

## Technical Workflow
1. **Scene Initialization**: Gemini emits `[ENTER_SCENE: "Location Name"]` when the party arrives at a new place.
2. **Engine Synchronization**:
    - Engine clears the "Current Scene Props" list.
    - Engine loads "Mechanical Anchors" for the new location (e.g., Security Level, Cover Availability, Ambient Noise).
    - Engine updates the `GameState` (Location, Time, potentially Weather).
3. **Prop Locking**:
    - Gemini can dynamically invent "Props" (e.g., a "chrome bar stool").
    - Gemini emits `[SCENE_PROPS: ["prop1", "prop2"]]` to "lock" these items into the engine's memory.
    - Subsequent player actions are validated against this list.

## Tags & Signals
- `[ENTER_SCENE: "Name"]`: Triggered on arrival at a new major location.
- `[EXIT_SCENE]`: Triggered when leaving a location (e.g., getting into a car).
- `[SCENE_PROPS: List]`: Injected into the engine to track established details.

## Benefits
- **Persistent Memory**: The engine remembers if Gemini mentioned a "broken window" three turns ago, even if Gemini's context window gets crowded.
- **Automated Time/Resource Tracking**: Entering a scene can automatically trigger travel-time calculations or "LifeStyle" check-ins.

## Task List
- [ ] Define the `SceneState` data class in `StateManager.kt`.
- [ ] Implement the `[ENTER_SCENE]` and `[SCENE_PROPS]` parsers in `GameStateManager`.
- [ ] Create a "Scene Buffer" in the engine to store established props.
- [ ] Add logic to the engine to "Inject" current scene state into every prompt sent to Gemini.
- [ ] Implement a system error message if Gemini describes a new scene without the proper tags.
