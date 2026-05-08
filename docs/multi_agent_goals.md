# Multi-Agent RP System: Core Goals

## 1. Primary Goal
*   **Zero-Tolerance for Inconsistency and Incoherence**: The fundamental objective of this architecture is to provide a perfectly consistent and coherent Roleplay experience. Every design decision, schema, and agent role is a tool to prevent narrative drift, mechanical contradictions, and logical "hallucinations."

## 2. Supporting Goals
*   **Mechanics-First Simulation**: The Kotlin engine is the absolute source of truth. AI agents are subordinate to the engine's mathematical state to prevent mechanical inconsistency.
*   **Deterministic Logic Partitioning**: Anything that can be solved with "cold, hard logic" (math, state transitions, rule validation) MUST be handled by Kotlin. AI should only be used for tasks requiring "intelligence" and creative improvisation.
*   **Complex Gamestate Schemas**: Support for high-fidelity data structures (e.g., layered armor, complex status effects, inventory durability, and faction reputation) to provide a grounded reality.
*   **Context-Aware State Injection**: While the engine tracks all state persistently, it must provide a high-fidelity "slice" of the world relevant to the current decision, supporting **Role-Specific Perspectives**.
*   **Strict Rule Enforcement**: Adherence to Cyberpunk Red core rules, preventing "AI Drift" where the model ignores mechanical constraints.
*   **Intelligent Agency**: Each agent is responsible for a specific domain (to be defined). For an agent to act "intelligently," it requires (1) **Well-Defined Rules** and (2) **Grounded Context** supplied by the Kotlin engine.
*   **Prioritized Narrative Validation**: While total validation is the ideal, high-impact narrative beats (e.g., character death, critical failures, major loot) must be prioritized for automated verification against the Kotlin state to prevent unrecoverable immersion breaks.
*   **Graceful Error Recovery**: In the event of an unavoidable inconsistency, the system must have mechanisms to "re-align" the narrative with the engine state (e.g., via a "Chronicler" correction or a retcon prompt) to maintain long-term coherence.
