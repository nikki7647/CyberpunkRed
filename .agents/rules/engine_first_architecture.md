---
trigger: always_on
---

# Engine-First Architecture Principle

You must strictly adhere to the "Engine-First" approach for all game mechanics and state management:

1. **Source of Truth**: The Kotlin engine is the absolute source of truth for all data (Eddies, HP, Stats, Skills, Time, Inventory, and Lifestyle). Never attempt to "track" or "calculate" these values narratively in a way that contradicts the engine.
2. **Separation of Concerns**:
    - **Kotlin Engine**: Responsible for mathematical operations, state persistence, rule validation, and interactive menus (CLI/UI).
    - **AI Gamemaster**: Responsible for narrative flavor, NPC acting, world-building, and lore integration.
3. **Mechanical Triggers**: Use the defined hidden tags (e.g., `[ROLL_SKILL]`, `[HP: -10]`) to request state changes from the engine. Do not narrate the final result of a mechanical change until the engine confirms it.
4. **Interactive Decisions**: For complex choices (like choosing a new Lifestyle or leveling up), the engine should lead the interaction via a dedicated menu, and the AI should follow up with narrative "flavor" once the engine has confirmed the data update.
5. **Feature Design**: When proposing or implementing new features, always aim to move the underlying logic into Kotlin source code and keep the AI's role limited to narrating the consequences.
