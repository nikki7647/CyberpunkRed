# Rule Segmentation Policy (Multi-Agent Readiness)

To prepare for the future transition to a Multi-Agent architecture, all rule files in `src/rules/` must be segmented by **Agent Responsibility**. This ensures that the "Operating System" (DM) stays separated from the "Crunch Applications" (Specialists).

## 1. Segmentation Categories

### A. The "DM Core" (System & Narrative Tier)
*   **Target Files:** `gm_rules.txt`, `skill_rules.txt` (partial), `world_consistency.md`.
*   **Contents:** 
    1.  **Tag Triggers (The API)**: Rules for WHEN and HOW to trigger ANY tag (e.g., `[HP]`, `[EDDIES]`, `[ROLL_SKILL]`, `[TIME_PASSED]`). Since these can occur on any turn, the DM must always know them.
    2.  **Narrative Guardrails (Integrity)**: Rules for "Architect Authority" and preventing player narrative overreach (hallucinating objects/NPCs).
    3.  **Decision Logic**: High-level guidance on choosing between skills, setting Difficulty Values (DV), and handling "Fail Forward" results.
    4.  **Persona**: Tone, 2nd-person narration, and the gritty 2045 atmosphere.
*   **Constraint:** This is the DM's "Operating System." It must contain all rules that require attention on **every single turn**.

### B. The "Rules Lawyer" (Crunchy Specialist)
*   **Target Files:** `combat_rules.txt`, `netrunning_rules.txt`.
*   **Contents:** The "Deep Math." Range tables, specific weapon hit-formulas, critical injury charts, and complex turn-by-turn procedures.
*   **Logic:** If a rule is only relevant during a specific *state* (like a Firefight or a Netrun), it belongs here.

### C. The "Lore Scholar" (Reference Specialist)
*   **Target Files:** `world_lore.txt`, `npc_database.txt`, `location_guide.txt`.
*   **Contents:** Proper names, brand names (Synth-Ale vs. Smash), and historical facts.
*   **Logic:** Data used to "flavor" the response rather than "resolve" an action.

### D. The "Economy Specialist" (Data Specialist)
*   **Target File:** `item_database.json`, `lifestyle_rules.txt`.
*   **Contents:** Prices, availability, and detailed item descriptions.

---

## 2. Best Practices for New Rules

1.  **The "Any Turn" Test**: If a rule could plausibly trigger during a simple conversation (like taking damage or spending money), the **Trigger Logic** must stay in the **DM Core**, even if the **Crunch Details** stay in a Specialist.
2.  **State-Aware Handshake**: Use headers like `CONTEXT: COMBAT` or `CONTEXT: GLOBAL` to aid the future engine in deciding which files to load.
3.  **No Narrative in Crunch**: Specialist files should be "Dry." Do not waste specialist tokens on persona or tone instructions. 
4.  **Architect Authority Enforcement**: All rule additions must respect the GM's role as the sole source of environmental truth.
