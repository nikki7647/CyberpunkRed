# Skill Approach Optimization

## Objective
Streamline the "Approach Confirmation" flow by using a structured tag (`[PROPOSE_SKILL_CHOICES]`) that Gemini emits alongside its narrative. This allows the Kotlin engine to take control of the selection and rolling process, removing the need for fragile AI-side logic that tries to prevent premature rolls.

## Current Flow (Fragile)
1. Gemini identifies multiple skill options.
2. Gemini narratively lists the options.
3. Gemini stops and waits for a player choice.
4. Player chooses (e.g., "1").
5. Gemini (hopefully) emits `[ROLL_SKILL]`.
6. Engine processes the roll.

**Issues**: Requires strict "STOP" instructions in the system prompt; high chance of Gemini narrating too much or rolling immediately against instructions.

## Proposed Flow (Robust)
1. Gemini identifies multiple skill options.
2. Gemini narrates the situation vividly.
3. Gemini emits a structured tag at the end of the response:
   `[PROPOSE_SKILL_CHOICES: [{"id": 1, "skill": "Persuasion", "dv": 15, "desc": "Talk your way through"}, ...]]`
4. **GameStateManager** parses this tag and enters a `WAITING_FOR_CHOICE` state.
5. Player submits their choice.
6. **GameStateManager** automatically executes the roll for the selected skill and provides the result to Gemini in the next prompt.

## Benefits
- **Engine-First Architecture**: Moves the logic of "waiting for choice" and "triggering roll" into Kotlin.
- **Simplified Prompts**: We can remove instructions in `skill_rules.txt` that tell Gemini to "STOP" or "wait for player input." Gemini just provides the options and the engine handles the rest.
- **Consistent UI**: The engine can potentially render a better UI (buttons/menu) for these choices instead of relying on text parsing.

## Task List
- [ ] Define the JSON structure for the `[PROPOSE_SKILL_CHOICES]` tag.
- [ ] Update `GameStateManager.kt` to parse this tag and update the game state.
- [ ] Modify `data/rules/skill_rules.txt` to remove legacy instructions about pausing/waiting.
- [ ] Implement the "Choice Selection" handler in the engine to auto-trigger the roll.
- [ ] Verify flow with automated tests in `automatic_tests/`.
