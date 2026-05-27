# Tentative Multi-Agent Plan (Exploratory)

## Status
This document is a **maybe-plan**, not a committed architecture decision.
It captures a possible direction for reducing GM tool-context burden while preserving engine-first consistency.

## Why This Came Up
As the tool catalog grows, a single GM agent must reason about more tool choices and parameter formats.
That can increase prompt load, tool-selection errors, and response variance.

## Current Thinking
We may move toward a **hybrid model**:
- Keep one GM as the narrative orchestrator.
- Introduce narrow specialist agents (starting with housing) for structured CRUD-style operations.
- Keep Kotlin as the sole authority for state mutation and validation.

## Core Principles (If We Try This)
1. **Engine-first authority remains unchanged**  
   Kotlin tools and validation remain the only state mutation path.

2. **Per-agent tool visibility**  
   Each agent gets only a scoped allowlist of tools (instead of the full catalog).

3. **Shared tools are allowed**  
   Some read tools (for example, housing/character info) can be visible to multiple agents.

4. **Strict machine contract**  
   Specialist output should be parsed/validated (fail-closed) before any state change.

5. **Deterministic defaults in engine**  
   Domain policies (ownership conflict handling, stale guards, idempotency behavior) should be enforced by Kotlin, not improvised per prompt.

## Candidate First Slice
Try a `housing_agent` only, with limited scope:
- `create_housing`
- `update_housing`
- `set_housing_owner`
- `add_housing_tenant`
- `remove_housing_tenant`
- read tools needed for housing decisions

GM would send intent-level requests; housing agent would handle tool choreography within that domain.

### Domain Boundary Clarification
- Housing agent should **not** own NPC creation responsibilities (no `create_npc` in housing toolset).
- Housing workflows should assume owner/tenant character IDs already exist.
- If a referenced character does not exist, housing agent should return a structured `OWNER_NOT_FOUND` / `TENANT_NOT_FOUND` style error.
- For one-shot requests that span domains (for example, "create NPC and assign housing"), the orchestrator should execute a sequenced workflow across specialists rather than expanding housing-agent authority.

## What Would Count as Success
- Lower tool-call error rate
- No regression in narrative/mechanical coherence
- Stable latency and/or cost improvements

## Risks to Watch
- Cross-agent stale state conflicts
- Hidden policy drift between prompts
- Added orchestration complexity without measurable gain

## Proposed Rollout (Non-binding)
1. Add per-agent toolset plumbing while keeping single-agent runtime behavior.
2. Add one specialist agent behind strict validation.
3. A/B compare against single-agent baseline.
4. Expand only if metrics and coherence both improve.

## Decision Note
No final decision yet.  
The default remains the current single-agent runtime until data shows clear benefit.
