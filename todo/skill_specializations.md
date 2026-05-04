# Feature: Skill Specialization & Field Requirements

## Description
Certain skills in Cyberpunk RED require choosing a specific field of study. These include:
- **Science**: (e.g., Geology, Chemistry, Mathematics)
- **Local Expert**: (e.g., The Glen, Little China, Watson)
- **Arts**: (e.g., Paint/Draw/Sculpt, Photography/Film, Composition) - *Note: These are currently consolidated into the 'Arts' skill.*
- **Martial Arts**: (e.g., Judo, Karate, Aikido)

*Note: Language skills have been removed per homebrew rules and are not included in this requirement.*

## Implementation Goal
- Modify the `Skills` data class to allow for multiple instances of specialized skills.
- Update `SkillDatabase` to handle field-specific bonuses or requirements.
- Ensure character sheets track which specific field a character has trained in.
