# MVP Multi-Sprint Plan (Corebook-Accurate, Engine-First)

This plan aligns with:
- `docs/core_goals.md`
- `docs/mcp_architecture_plan.md`

Planning assumption:
- MVP means a fully rules-valid core gameplay loop where Kotlin is the source of truth, and AI narrative can only affect mechanics through MCP tools/resources.

## Sprint 0 (Foundation / 1 week)

1. Lock architecture contracts: Kotlin sovereignty, MCP gatekeeper, AI as narrative-only actor.
2. Define canonical IDs, enums, and typed primitives (`NaturalInt`, `PositiveInt`, bounded stats).
3. Create rule-source map from `corebook_engine_reference.md` to implementation modules.
4. Define invariants and failure model (exception-first, no silent correction).

Exit criteria:
- Architecture decision doc, schema baseline, and invariant checklist approved.

## Sprint 1 (State Model + Persistence / 1 week)

1. Implement complete `GameState` domain model: character, stats, HUM/EMP, HP, wound states, inventory, eddies, housing/lifestyle, cyberware, reputation/time.
2. Add persistent storage with migration-safe versioning.
3. Build deterministic state mutation API in Kotlin only.

Exit criteria:
- Load/save roundtrip and invariant test suite pass.

## Sprint 2 (MCP Layer + Tool Contracts / 1 week)

1. Implement MCP wrapper server.
2. Expose mechanical operations as strict tools (e.g., `roll_check`, `apply_damage`, `stabilize`, `buy_item`, `install_cyberware`, `advance_time`).
3. Expose read-only resources for role/context-specific state slices.
4. Add schema validation and recoverable error surfaces for AI tool callers.

Exit criteria:
- AI can mutate state only through MCP tools; direct mutation paths blocked.

## Sprint 3 (Resolution Engine / 1 week)

1. Implement universal check resolver (`STAT + Skill + 1d10`), including crit success/failure and opposed checks.
2. Add DV handling and retry constraints.
3. Add auditable roll logs to preserve narrative-mechanical symmetry.

Exit criteria:
- Deterministic replay of roll sequences matches expected outcomes.

## Sprint 4 (Combat + Injury + Healing / 2 weeks)

1. Implement Friday Night Firefight pipeline: action economy, range DV, aimed shots, autofire, suppressive fire, armor/SP/ablation.
2. Implement wound states, critical injuries, death saves, escalation.
3. Implement stabilization, treatment, surgery, natural healing, and drug/poison resist checks.
4. Integrate `InterruptionHandler` flows for all interactive mechanics.

Exit criteria:
- End-to-end combat scenarios pass golden tests without state drift.

## Sprint 5 (Cyberware + Humanity + Medical / 1 week)

1. Implement cyberware install system: prerequisites, foundational ware, option slots, pairing constraints, install tiers.
2. Implement HL logic (chargen preset + post-chargen dice), HUM/EMP coupling.
3. Implement medical-grade replacement exceptions and cyberpsychosis-related threshold flags.

Exit criteria:
- Install/remove/upgrade flows enforce all constraints and update state correctly.

## Sprint 6 (Economy + Inventory + Lifestyle + Markets / 1 week)

1. Implement item master ingestion (weapons, armor, gear, cyberware, ammo/mods).
2. Implement price categories, sourcing gates, and Night Market/Midnight Market generation.
3. Implement monthly rent/lifestyle ledger and consequences for non-payment.
4. Implement hustle/income loops.

Exit criteria:
- Monthly simulation ticks produce correct ledger and state transitions.

## Sprint 7 (Netrunning MVP-Complete / 1 week)

1. Implement cyberdeck/program/hardware slots.
2. Implement architecture nodes, control DVs, NET actions, and contest logic.
3. Implement net-combat state transitions with deterministic outcomes.

Exit criteria:
- Playable netrun loop with validated transitions and logs.

## Sprint 8 (Narrative Integration + Validation Harness / 1 week)

1. Build AI runtime policy: mechanical changes must be requested via MCP tools only.
2. Add high-impact narrative validators (death, critical injuries, major loot, economy shifts).
3. Add chronicler/retcon correction path for mismatch recovery.
4. Add role-scoped context slicing for epistemic integrity.

Exit criteria:
- Integration suite confirms narrative output does not contradict engine state.

## Sprint 9 (Hardening + MVP Release / 1 week)

1. Run full regression across all implemented systems.
2. Add property-based tests for invariants (no negative currency, illegal slots, invalid wound transitions, etc.).
3. Add observability: mutation logs, tool traces, mismatch alerts.
4. Run performance/stability pass for long sessions.

Exit criteria:
- Release candidate passes gates and includes known-issues list.

## Cross-Sprint Workstream: Data Transcription (Sprints 1–6)

In parallel with implementation:

1. Convert corebook tables into structured data files (`json`/`csv`) with `source_page`.
2. Add import validators and schema checks.
3. Keep `source_material/homebrew_differences.txt` updated for intentional deviations.

## MVP Done Definition

1. Every consequential narrative event has a mechanical trace.
2. AI cannot perform unschematized or untyped mechanical state changes.
3. Core loops are playable and deterministic: action resolution, combat, healing, cyberware lifecycle, economy/lifestyle, and netrunning.
4. High-impact contradictions are automatically detected and corrected.
5. Implemented behavior is auditable to source rules/page references.

