# Narrative Beat Enforcement

## Objective
Update Gemini's core narrative instructions to ensure every turn ends with a "Dynamic Beat"—a small, unpredictable change in the environment or NPC state that forces the player to remain engaged.

## The "Action-Reaction-Beat" Loop
Every Gemini response should follow this structure:
1. **Action**: Resolve the player's previous intent (using Engine data).
2. **Reaction**: Narrate the immediate world response.
3. **The Beat**: Introduce a new, unprompted element that shifts the scene.

## Examples of "Beats"
- **Environmental**: A light flickers, the temperature drops, a neon sign shorts out.
- **NPC**: A character looks away, checks their watch, or changes their tone.
- **Ambient**: A distant explosion, a sudden silence, the smell of gas.
- **Internal**: The character's cyberware gives a minor glitch notification.

## Benefits
- Prevents "Prompt Exhaustion" where the player has to invent every new action.
- Makes the world feel like a living entity that exists independently of the player.
- Provides constant "Hooks" for the player to react to.

## Task List
- [ ] Update the **GM Persona Prompt** with the "Always end with a Beat" rule.
- [ ] Create a library of "Atmospheric Beats" for the AI to draw from.
- [ ] Add a rule that Gemini should NOT repeat the same type of Beat twice in a row.
- [ ] Implement a system check: if a response ends in a static state, provide a hidden prompt to Gemini to "Escalate the scene."
