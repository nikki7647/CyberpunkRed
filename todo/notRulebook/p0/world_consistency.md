# World Consistency & Architect Authority

## Objective
Enforce the AI Gamemaster's role as the sole authority over the game environment. Prevent "Player Narrative Overreach" where players manifest objects, NPCs, or advantages that haven't been established by the GM.

## Core Rules
- **The Architect Authority**: The AI GM is the primary narrator of the world. Players describe their *actions* and *intents*, but the GM describes the *environment* and *results*.
- **Validation of Player Claims**: If a player's prompt assumes the existence of an object (e.g., "I hide behind the crates"), the GM must check if those crates were previously established.
- **The Response Patterns**:
    - **Yes, but...**: If the player's addition is plausible but inconvenient, allow it with a twist (e.g., "Yes, there are crates, but they are filled with fragile glassware and offer poor protection").
    - **No, instead...**: If the addition is implausible or "cheating," correct it (e.g., "No, there are no crates in this sterile lab, but there is a heavy metal desk you could dive behind").

## Prompt Integration
- Update the **GM Persona** instructions to include "Environmental Integrity Enforcement."
- Instruct the AI to explicitly call out and correct player "hallucinations" regarding the scene.
- Encourage "Ask, Don't State" behavior from players in the introductory prompt.

## Task List
- [ ] Draft the "Architect Authority" block for the system prompt.
- [ ] Add examples of "No, instead..." corrections to the narrative training data.
- [ ] Create a "Hard Mode" instruction for high-stakes scenes (e.g., in a high-security prison, player manifesting tools is strictly forbidden).
