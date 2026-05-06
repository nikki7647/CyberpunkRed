# Skill Retry Enforcement (Hard DM)

## Objective
Implement the "Trying Again" rule (Corebook Page 130) to prevent players from repeating failed skill checks without a significant and mechanical change in circumstances.

## Core Rules (Homebrew Adjusted)
- **No LUCK**: The LUCK stat is removed; it cannot be used to justify a retry.
- **No Extra Time**: The "4x Time for +1" rule is removed; simply waiting longer does not grant a retry or a bonus.
- **Hard Refusal**: If a player attempts the exact same action after a failure, the DM must narratively refuse the roll and explain why the situation is still stuck.
- **Valid Retries**: Only allowed if the player:
  1. Uses a **significantly different approach** (e.g., switching from Soothe to Intimidate).
  2. Obtains **new tools/equipment** that provide a clear mechanical advantage.
  3. Receives a successful **Complementary Check** from an ally.

## Implementation Options

### Option A: AI-Level Enforcement
- **Mechanism**: Strict instructions in `skill_rules.txt` to refuse repeated roll attempts.
- **Pros**: Handles narrative nuance (the AI understands if a new approach is "different enough").
- **Cons**: Subject to "narrative drift" or the AI being too "nice" to the player.

### Option B: Engine-Level Enforcement
- **Mechanism**: The `GameState` tracks a list of `failedChecks` (mapping `Skill` to a `TargetID` or `SceneDescription`). If a `[ROLL_SKILL]` tag is emitted for a blocked combination, the engine intercepts it and returns a system error.
- **Pros**: Absolute mechanical consistency; zero chance of accidental re-rolls.
- **Cons**: Requires a way to "reset" the block when circumstances legitimately change.

## Task List
- [x] Document Homebrew differences (Luck and Time removal).
- [ ] Refine `skill_rules.txt` to align with "Hard DM" persona.
- [ ] Decide on Engine-level tracking of failed actions.
- [ ] Add "Retry Blocked" narrative examples to the GM rules.
