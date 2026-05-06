# Random Event Oracle

## Objective
Implement a "Random Event" system (The Oracle) that injects unpredictable, engine-generated incidents into the game world to keep the player reactive and the story moving.

## Core Components
- **Event Tables**: Create JSON-based tables for different contexts:
    - `city_events.json`: General Night City chaos.
    - `combat_events.json`: Mid-fight twists (jammed guns, environmental hazards).
    - `social_events.json`: Interpersonal complications (old flames, nosy reporters).
- **The Oracle Hook**: A function in Kotlin that rolls on these tables.
- **Prompt Injection**: The Engine injects `[ORACLE_EVENT: "Event Description"]` into the Gemini prompt.

## Trigger Logic
- **Time-Based**: Every 4 hours of in-game time.
- **Scene-Based**: Every time a new scene is initialized.
- **Luck-Based**: When a player rolls a "Critical Failure" (Natural 1), the Oracle might trigger a specific negative event.

## Task List
- [ ] Design the schema for JSON event tables.
- [ ] Populate `data/oracle/` with initial event data.
- [ ] Implement the `OracleEngine` class in Kotlin.
- [ ] Add the `[ORACLE_EVENT]` tag handler to the Gemini instruction set.
- [ ] Implement a "Safety Check" to ensure random events don't break the main plot continuity.
