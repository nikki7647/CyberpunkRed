---
inclusion: always
---

# Project Agent Rules

All rules governing development on this project live in `.agents/rules/`. Before making any suggestion, architectural decision, or code change, read the relevant rule files from that directory.

The following rules are in effect at all times:

- `.agents/rules/adhere_to_core_goals.md` — constitutional alignment with `docs/core_goals.md`
- `.agents/rules/api_model_stability.md` — never change the Gemini model name
- `.agents/rules/completion_chime.md` — play chime on task completion
- `.agents/rules/corebook.md` — "corebook" means `source_material/corebook.pdf`
- `.agents/rules/engine_first_architecture.md` — Kotlin engine is source of truth
- `.agents/rules/explicit_permission_required.md` — never modify code without explicit user approval
- `.agents/rules/git_workflow.md` — commit as-is, no auto-commits
- `.agents/rules/homebrew_tracking.md` — update `source_material/homebrew_differences.txt` for rule deviations
- `.agents/rules/interruption_handlers.md` — pattern for all interactive CLI mechanics
- `.agents/rules/rule_segmentation_policy.md` — segment rules by agent responsibility
- `.agents/rules/run_command_rules.md` — use `./gradlew run --console=plain` to run the game
- `.agents/rules/skill_consistency.md` — use consolidated skill names from `Skills.kt`
- `.agents/rules/todo_features.md` — cross-reference todo items against corebook and homebrew
- `.agents/rules/todo_priority_rules.md` — P0/P1/P2/P3 priority classification
- `.agents/rules/type_safe_math.md` — use `NaturalInt`/`PositiveInt` for all domain numerics
