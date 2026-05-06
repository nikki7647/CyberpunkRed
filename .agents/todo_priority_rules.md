# Todo Priority Ranking Heuristics

When sorting or adding files to the `todo` directory, follow this two-step classification process.

## Step 1: Category Selection
Determine if the task belongs in the **Rulebook** or **notRulebook** branch.

*   **`rulebook/`**: Direct mechanical implementations from the Cyberpunk RED Corebook. If you are coding a specific table, skill, or combat rule found in the book, it goes here.
*   **`notRulebook/`**: Architectural changes, AI behavior improvements, narrative systems, or "Engine-First" logic that isn't a direct book rule (e.g., Multi-Agent refactoring, Narrative Fail-Forward, DM Persona).

## Step 2: Priority Tiering
Place the file into the corresponding `p0`, `p1`, `p2`, or `p3` subfolder based on these heuristics.

### [P0] - Critical Path (Showstoppers)
**Heuristic:** "Is the game fundamentally broken or unplayable without this?" -> **YES.**
*   **Logic Holes**: Fixes behaviors that make the game trivial or nonsensical.
*   **Core Loop**: Elements required for the basic "Act -> Roll -> Consequence" loop to function.
*   **Critical Bugs**: Crashes or state-corruption fixes.

### [P1] - High-Impact (Engine Polish)
**Heuristic:** "Does this make the engine feel significantly smarter or more 'Cyberpunk'?" -> **YES.**
*   **Interaction Depth**: Improvements to how the AI selects skills or narrates consequences.
*   **Essential Feedback**: Major mechanical feedback like Wound States or critical injuries.

### [P2] - Rulebook Crunch & Optimization
**Heuristic:** "Can I play a fun 4-hour session without this?" -> **YES.**
*   **Isolated Mechanics**: Deep rules that add "crunch" but can be hand-waved for now (e.g., Armor Ablation, Aimed Shots).
*   **Technical Evolution**: Major architectural shifts that improve cost/performance but aren't urgent (e.g., Multi-Agent).

### [P3] - Niche & Fluff
**Heuristic:** "Is this a brand new module with zero current overlap?" -> **YES.**
*   **New Layers**: Systems like Housing, Fatigue, or Starvation.
*   **Meta-Tools**: Random event oracles or non-mechanical narrative aids.

## Decision Flow
- **Is it easy?** -> Move Up (e.g., P2 to P1).
- **Does it finish a half-implemented feature?** -> Move Up (e.g., P1 to P0).
- **Is it an optimization for a future problem?** -> Move Down (e.g., P1 to P2).
