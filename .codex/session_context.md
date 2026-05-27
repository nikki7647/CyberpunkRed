---
inclusion: always
---

# Session Context

Updated: 2026-05-27 (America/Los_Angeles)

## What We Did This Session

1. Role and hustle domain model introduced.
- Added `world/character/role/Role.kt` with:
  - `RoleType` enum
  - `RoleRank` (1..10)
  - `Role` with `ipCostForNextRank()`
- Added `world/hustle/HustleResult.kt` and `world/hustle/RoleAbilityResolver.kt`.
- `RoleAbilityResolver` changed from interface to object and uses corebook hustle payout tables.

2. Character capability refactor.
- Added `IPCapability`.
- Split `EconomyCapability` into:
  - `EddiesCapability` (now `Int`, allows negative)
  - `InventoryCapability`
- Updated `Character`, `Player`, `NPCFactory`, and related tool references accordingly.

3. NPC tooling expanded.
- Added `update_npc` tool:
  - scalar updates, list set/add/remove by indices
  - `eddies_set` vs `eddies_change` (mutually exclusive)
  - `role` + `role_level` paired updates
- `NPCFactory.createInstance()` now supports optional role/roleLevel.
- `create_npc` schema updated to accept `role` + `role_level`.

4. Player ID clarity added.
- System instruction now states canonical player character ID: `player` (`Player.PLAYER_ID`).
- Added `src/rules/character_player_rules.txt`.

5. Hustle tool workflow implemented.
- Added `hustle` tool (`HustleTool`), registered under character tools.
- On success:
  - resolves hustle
  - adds payout to target character eddies
  - advances world time by 7 days
  - returns narration payload
- Missing capability handling:
  - aggregated missing-capability message (`RoleCapability`, `EddiesCapability`)
  - one remediation retry tracked inside `HustleTool`
  - second failure returns terminal message with “do not retry”.
- Added guard text on success:
  - “Narrate only, do not pass additional time, do not change eddies again.”

6. Message prefix normalization centralized.
- Added `engine/core/SystemMessageUtil.ensureSystemPrefix()`.
- `ToolProcessor` now prefixes tool results centrally.
- `Main.processInterruptions()` now prefixes handler follow-ups centrally.
- Removed hardcoded `[System]` prefixes from tool/handler return payloads.

7. Gemini API transient retry/backoff added.
- Added `engine/core/GeminiRetryPolicy.kt`.
- `GeminiClient.executeApiCall()` now retries transient failures:
  - HTTP 429/500/502/503/504
  - retryable network exceptions
  - exponential backoff + jitter + Retry-After support
- Existing 400/403/404 rule-file reupload logic preserved.
- Retry logs now explicitly print retry number + error code/type.

8. Rules updates.
- Added `src/rules/hustle_rules.txt` (AI-facing usage guidance for any character).
- Updated `src/rules/economy_rules.txt`:
  - Hustle no longer uses `increase_player_eddies`
  - canonical income paths are `JOB`, `SELL`, `HUSTLE`
  - guidance to explain these when player wonders how to make money.
- Updated `src/rules/character_npc_rules.txt` for `update_npc`/`hustle`.

9. Natural healing handler behavior changed.
- `NaturalHealingHandler` now always returns `null`.
- Healing message is printed to console only (no AI follow-up string).

10. Commits made in this phase
- `f480eb1` - Add NPC update tool and player ID rules
- `d1b3dd6` - Refine hustle flow messaging and add concise hustle usage rules
- `a00496a` - Refine AI/system messaging and hush natural healing follow-up

## Where We Left Off

Current state:
- Tool/handler AI-facing prefixing is centralized through `SystemMessageUtil`.
- Hustle has engine-side resolution and retry/remediation flow.
- Economy rules now separate hustle from `increase_player_eddies`.
- Natural healing no longer sends AI follow-up prompts.

Known issue still observed in live run:
- Possible double time progression during hustle turn (tool time advance + additional time path).  
  Guard text added, but hard engine-side suppression for same-turn duplicate time mutation is not yet implemented.

## Planned Next (Future Work)

1. Add hard engine guard to prevent duplicate time/eddies mutation in a hustle-resolved turn.
2. Add tests for:
- hustle success/retry/fail flow
- aggregated missing-capability errors
- tool/handler centralized `[System]` prefix behavior
- double-time regression case
3. Optional cleanup:
- remove minor Kotlin warnings (unchecked casts / redundant initializer).

## Important Notes

- `EddiesCapability` is intentionally signed (`Int`) to permit debt/negative balances.
- `hustle` can target any character in registry; player default ID is `player`.
- `update_npc` is now the remediation path for missing NPC role/eddies capabilities.
