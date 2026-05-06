# Rule Segmentation Policy (Multi-Agent Readiness)

To prepare for the future transition to a Multi-Agent architecture, all rule files in `src/rules/` must be segmented by **Agent Responsibility**. This ensures that each file can eventually be served to a specialized agent without causing "Context Bloat."

## 1. Segmentation Categories

### A. The "DM Core" (Narrative Tier)
*   **Target File:** `gm_rules.txt`
*   **Contents:** Rules regarding tone, persona, 2nd-person narration, time tracking, and **mandatory tag formatting**.
*   **Constraint:** This file must remain small enough to fit in the Primary DM's permanent system instruction.

### B. The "Rules Lawyer" (Crunchy Tier)
*   **Target Files:** `combat_rules.txt`, `skill_rules.txt`, `netrunning_rules.txt`.
*   **Contents:** DVs (Difficulty Values), mathematical formulas, weapon stats, damage tables, and movement costs.
*   **Logic:** If a baseline human can't "narrate" the outcome without looking at a table, it belongs here.

### C. The "Lore Scholar" (Reference Tier)
*   **Target Files:** `world_lore.txt`, `npc_database.txt`, `location_guide.txt`.
*   **Contents:** History, proper names of places/drinks/gangs, and "flavor" facts.
*   **Logic:** Facts that don't change the game state but change the "feel" of the description.

### D. The "Economy Specialist" (Transaction Tier)
*   **Target File:** `economy_rules.txt`, `lifestyle_rules.txt`.
*   **Contents:** Pricing, item availability, and cost-of-living mechanics.

---

## 2. Best Practices for New Rules

1.  **Strict Isolation**: When adding a rule (e.g., "Aimed Shots"), ask: *"Can a Combat Agent understand this rule without reading the Economy file?"* If the answer is No, decouple the rule.
2.  **Tag Ownership**: Any rule that generates a `[TAG]` (e.g., `[HP: -10]`) must be documented in the **DM Core** (so the DM knows to output it) AND in the **Specialist Agent** (so the Specialist knows what value to provide).
3.  **No Narrative in Crunch**: Specialist files should be "Dry." Do not include tone or persona instructions in `combat_rules.txt`. Keep it purely mechanical to save tokens.
4.  **State-Triggered Labels**: Every rule file should start with a clear header: `CONTEXT: COMBAT` or `CONTEXT: NETRUNNING`. This will eventually tell the Kotlin engine which `GameState` flag triggers the loading of this file.
