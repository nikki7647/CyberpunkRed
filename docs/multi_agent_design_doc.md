# Multi-Agent Architecture: Cyberpunk Red DM

## 1. Core Goals
*   **Mechanics-First Simulation**: The Kotlin engine is the absolute source of truth. AI agents are subordinate to the engine's mathematical state.
*   **Deterministic Logic Partitioning**: Anything that can be solved with "cold, hard logic" (math, state transitions, rule validation) MUST be handled by Kotlin. AI should only be used for tasks requiring "intelligence" and creative improvisation.
*   **Complex Gamestate Schemas**: Support for high-fidelity data structures (e.g., layered armor, complex status effects, inventory durability, and faction reputation).
*   **Context-Aware State Injection**: While the engine tracks all state persistently, it must provide a high-fidelity "slice" of the world relevant to the current decision, supporting **Role-Specific Perspectives**. An NPC agent receives a "Local" view (appearance, shared history, immediate environment), while a Game Master agent receives an "Omniscient" view (hidden plot hooks, secret character motivations, global faction states), ensuring every agent acts with the appropriate level of information.
*   **Strict Rule Enforcement**: Adherence to Cyberpunk Red core rules, preventing "AI Drift" where the model ignores mechanical constraints.
*   **Dynamic Narrative Agency**: Agents must be able to "read" the complex state and spontaneously generate NPCs, events, and plot advancements that are logically consistent with that state.
