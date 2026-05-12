# Skill Consistency Rule

You must strictly adhere to the consolidated skill list defined in the game engine:

1. **Source of Truth**: Always check `src/main/kotlin/world/character/Skills.kt` and `source_material/homebrew_differences.txt` before implementing any rule that involves skill checks.
2. **Merged Skills**: Use the consolidated names instead of the separate Corebook skills:
    - **FINANCE**: Use for Accounting and Business.
    - **SOCIAL_READING**: Use for Conversation and Human Perception.
    - **PERSUASION**: Use for Persuasion and Bribery.
    - **KNOWLEDGE**: Use for Education and Library Search.
    - **SURVIVAL**: Use for Tracking and Wilderness Survival.
    - **PILOTING**: Use for Pilot Air/Sea Vehicle.
    - **VEHICLE_TECH**: Use for Air/Land/Sea Vehicle Tech.
    - **ARTS**: Use for Paint/Draw/Sculpt, Photography/Film, and Composition.
    - **SLEIGHT_OF_HAND**: Use for Pick Lock and Pick Pocket.
    - **MEDICINE**: Use for First Aid and Paramedic.
    - **APPEARANCE**: Use for Personal Grooming and Wardrobe & Style.
3. **Naming**: Ensure that all narrative descriptions, mechanical triggers, and benefit strings use the exact skill names (matching the `Skill` enum) to avoid confusion.
