# Feature: Difficult Skills (x2 Cost)

## Description
In Cyberpunk RED, certain skills are more difficult to learn and cost double (x2) to increase. These include:
- Autofire
- Martial Arts
- Pilot Air Vehicle
- Pilot Sea Vehicle (Consolidated into Piloting)
- Heavy Weapons

## Implementation Goal
- Update `Skill` enum to include a `isDifficult` property.
- Update character advancement logic (when implemented) to charge double for these skills.
- Ensure the DM (Gemini) is aware of these costs for character creation/growth.
