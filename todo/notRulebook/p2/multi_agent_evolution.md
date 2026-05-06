# TODO: Multi-Agent Evolution Plan

## Objective
Transition the game engine from a "Single-Agent" (where the DM reads all rules every turn) to a "Multi-Agent Council" (DM + Rules Specialist + Lore Specialist). This will maximize story memory (context window) and minimize token costs.

## Implementation Trigger
**CRITICAL:** Do NOT implement this until the combined size of all `.txt` and `.md` files in `src/rules` (or new Lore files) exceeds **130KB (~32,768 tokens)**. 
*Below this size, the Single-Agent approach is more efficient and reliable. Above this size, Context Caching and Multi-Agent savings become significant.*

---

## Phase 1: Architectural Refactor
- [ ] **Multi-Session Support**: Modify `GeminiClient.kt` to handle multiple independent conversation histories.
- [ ] **Agent Definitions**:
    - **Primary DM**: The narrator. Has the full campaign history. No raw rulebooks.
    - **Rules Lawyer**: Context includes all mechanics files. Returns only mechanical resolutions.
    - **Lore Scholar**: Context includes world-building text. Returns only flavor/fact check results.
- [ ] **Tool-Call Handshake**: 
    - Define a Gemini Tool/Function (e.g., `consult_specialist(agent_type, query)`) that the DM can call.
    - Implement the Kotlin side to intercept this call, route the `query` to the correct agent, and return the response to the DM.

## Phase 2: Knowledge Management
- [ ] **The "Cheat Sheet" Prompt**: Create a high-level summary of the Specialist's contents to be permanently kept in the Primary DM's `systemInstruction`. 
    - *Example:* "You have a Rules Lawyer expert in: Combat, Netrunning, Economy. You have a Lore Scholar expert in: Night City Districts, Gangs, Corporate History. If unsure, call them."
- [ ] **Lore Chunking**: If source material becomes massive (MBs), implement a basic text-chunking strategy to feed the Lore Scholar only relevant sections.

## Phase 3: Cost & Performance Optimization
- [ ] **Context Caching Implementation**: 
    - For the **Rules Lawyer** and **Lore Scholar**, implement the `v1beta/cachedContents` API.
    - Set a TTL (Time-To-Live) of 24 hours for the cache to keep rules "warm" and cheap.
- [ ] **Model Tiering**: 
    - Use `gemini-1.5-pro` for the **DM** (high intelligence for story).
    - Use `gemini-1.5-flash` for **Specialists** (fast and cheap for fact-checking).

---

## Technical Notes for Future Self:
- The "Rules Lawyer" should be an `InterruptionHandler` style logic but for AI-to-AI communication.
- Ensure the DM does not "hallucinate" specialist knowledge—it must be forced to ask if the "Cheat Sheet" indicates a potential rule conflict.

## Phase 4: State-Based Rule Injection (The "Module" Tier)
Once the Multi-Agent architecture is stable, implement conditional loading of specialized "Crunchy" rules to maximize efficiency.
- [ ] **Context Segregation**:
    - **Narrative Tier (Always Loaded)**: Move Tone, Persona, and Tag rules to the DM's permanent system instruction.
    - **Combat Tier (Conditional)**: Create a `CombatSpecialist` containing range tables, damage math, and critical injuries.
    - **Netrunning Tier (Conditional)**: Create a `NetrunningSpecialist` for programs and ICE.
- [ ] **State-Aware Handshake**:
    - Modify the `sendPrompt` logic to check `GameState` flags (e.g., `isCombat`, `isJackedIn`).
    - Only attach the relevant Specialist Agent to the prompt when the state is active.
- [ ] **Hybrid Response Logic**: Implement a "Handoff" where the DM can delegate a full turn to a Specialist if the complexity exceeds a certain threshold (e.g., resolving a complex Netrun).
