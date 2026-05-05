# Todo Priority Ranking Heuristics

When sorting or adding files to the `todo` directory, use the following priority tiers and heuristics to determine the correct subfolder (`p0`, `p1p2`, or `p4`).

## Priority Tiers (The "Play-Test Filter")

### [P0] - Engine Integrity (Game-Breakers)
**Heuristic:** "Can I play a high-stakes session without this?" -> **NO.**
**Criteria:**
1.  **Logic Holes**: Fixes behaviors that make the game trivial or nonsensical (e.g., Immortality/Death Saves, Infinite roll spamming).
2.  **AI Amnesia**: Features that prevent the AI from forgetting the scene state, location, or present NPCs.
3.  **Core Loop**: Elements absolutely required for the basic "Act -> Roll -> Consequence" loop to feel real.

### [P1] - High-Impact Logic (Engine Polish)
**Heuristic:** "Does this make the engine feel significantly smarter?" -> **YES.**
**Criteria:**
1.  **Interaction Depth**: Improvements to how skills are chosen or how narrative "Fail Forward" logic is applied.
2.  **Essential Consequences**: Major mechanical feedback like Wound States or critical injuries (important, but technically survivable for a short test).

### [P2] - Rulebook Crunch (Isolated Completeness)
**Heuristic:** "Can I play a fun 4-hour session without this?" -> **YES.**
**Criteria:**
1.  **Isolated Mechanics**: Deep corebook rules that add "crunch" but can be hand-waved or simplified for now (e.g., Armor Ablation, Aimed Shots, Head Armor, Skill Specializations).
2.  **Established Systems**: Fleshing out the Economy or Gang lore.

### [P3] - Niche & Isolated (Fluff)
**Heuristic:** "Is this a brand new module with zero current overlap?" -> **YES.**
**Criteria:**
1.  **New Layers**: Entirely new systems like Housing, Fatigue, or Starvation.
2.  **Meta-Tools**: Random event oracles or non-mechanical narrative aids.

## Decision Flow
- **Is it easy?** -> Move Up (e.g., P2 to P1).
- **Does it finish a broken/half-implemented feature?** -> Move Up (e.g., P1 to P0).
- **Is it a completely separate module?** -> Move Down (e.g., P1 to P3).
