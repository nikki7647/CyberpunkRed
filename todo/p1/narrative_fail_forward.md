# Narrative "Fail Forward" Mechanics

## Objective
Implement a "Success at a Cost" or "Failure with a Twist" model for skill checks. This ensures that a mechanical failure in the Kotlin Engine does not lead to a narrative dead end, but instead escalates the drama or changes the situation.

## Core Concepts
- **Success at a Cost**: The player achieves their goal, but suffers a complication (e.g., they open the door but trip an alarm).
- **Failure with a Twist**: The player fails their goal, but the situation changes in a way that opens new opportunities or introduces new threats (e.g., you fail to hack the camera, but you accidentally intercept a private radio transmission).
- **Momentum Preservation**: The game should never stop moving because of a single bad roll.

## Implementation Plan
1. **GM Instructions**: Update `data/rules/skill_rules.txt` to explicitly instruct Gemini on how to handle engine-reported failures.
2. **Consequence Categories**: Provide Gemini with a list of "Consequence Types" to draw from:
   - **Resource Loss**: Ammo spent, eddies lost, gear damaged.
   - **Time Pressure**: The task took too long, and now the patrol is closer.
   - **Social Heat**: Rep damage or suspicion from NPCs.
   - **Physical Harm**: Taking a small amount of damage or a minor injury.
3. **Engine Integration**: If a "Success at a Cost" occurs, the engine might need to track the consequence (e.g., deducting eddies or flagging an alarm).

## Task List
- [ ] Add "Fail Forward" section to `data/rules/skill_rules.txt`.
- [ ] Create narrative examples for common skill failures (Hacking, Stealth, Persuasion).
- [ ] Implement engine-side "Consequence Hooks" (e.g., a way for Gemini to signal the engine to trigger an alarm).
- [ ] Add a "GM Tip" to the narrative prompt to remind the AI of this philosophy.
