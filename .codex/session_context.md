---
inclusion: always
---

# Session Context

Updated: 2026-05-27 (America/Los_Angeles)

## What We Did This Session

1. Migrated economy mutations from tags to tools and then split into two tools.
- Removed `[EDDIES]` and `[PURCHASE]` tag processing paths from engine state mutation.
- Removed purchase handshake path (`pendingPurchase`, `PurchaseHandler`, handler registration).
- Added:
  - `increase_player_eddies`
  - `decrease_player_eddies`
- Current policy:
  - `increase_player_eddies` requires `source_type` in `JOB | HUSTLE | SELL`.
  - `decrease_player_eddies` supports `allow_negative_balance` and no longer requires `source_type`.

2. Updated economy/GM/lifestyle rules to match engine-first tool flow.
- Reworked `src/rules/economy_rules.txt` to:
  - engine-first pricing lookup, category fallback
  - explicit meanings for `JOB/HUSTLE/SELL`
  - guardrail against re-labeling non-edgerunner income as allowed source types
- Updated `gm_rules.txt` and `lifestyle_rules.txt` references from old economy tool naming to new tools.

3. Added housing monthly billing interruption flow.
- Added `HousingCostHandler` and registered it.
- Added `monthsPendingHousingCost` in `GameState`.
- Month rollover now sets both `monthsPendingLifestyle` and `monthsPendingHousingCost` in `TagProcessor`.
- Handler order updated so `HousingCostHandler` runs before `LifestyleChoiceHandler`.
- `processInterruptions` now aggregates all handler results and sends the combined follow-up to AI.

4. Added HQ maintenance payment state.
- `HQ` now has `isMaintenancePaid` (default `true`).
- Housing payment outcomes update this flag for owner scenarios.
- If owner housing cost is `0`, flow auto-sets `isMaintenancePaid=true` (reset behavior).

5. Improved lifestyle selection affordability handling.
- `LifestyleChoiceHandler` now only shows options the player can afford.
- If no lifestyle is affordable, immediate game-over path triggers.

6. Added startup housing bootstrap for player tenancy.
- On `GameState` init:
  - creates/registers starter rented Cargo Container if missing
  - assigns player as tenant
- Shared tenancy logic extracted and reused.

7. Consolidated util packages and moved housing tenancy helper.
- Consolidated `world/util` into `utils` (`MathTypes` now in `utils` package/path).
- Replaced `HousingTenancyService` with `utils.HousingUtil` and updated references.

8. Moved lifestyle model package.
- `Lifestyle` moved from `world.character` to `world.lifestyle`.
- Updated imports across handlers/capabilities/player.

9. Verification
- Repeated `./gradlew compileKotlin` checks passed after each major change set.

10. Commits made during this session
- `17024fa` - Replace EDDIES/PURCHASE tags with economy tool flow
- `a2e65ba` - Add housing cost interruption flow and aggregate interruption results
- `a022eea` - Consolidate util packages and move tenancy helper to HousingUtil
- `93e8a95` - Refine economy pricing rules to engine-first with category fallback
- `35e4bc0` - Move Lifestyle model to world.lifestyle package

## Where We Left Off

Current state:
- Economy now uses `increase_player_eddies` / `decrease_player_eddies` tools (no EDDIES/PURCHASE tags).
- Income source-type restriction is on `increase_player_eddies`.
- Housing monthly billing interruption is active and integrated with month rollovers.
- Player starts with rented starter cargo-container tenancy at GameState initialization.

## Planned Next (Future Work)

1. Add targeted tests for:
- housing billing flow (owner/non-owner, insufficient funds, zero-cost reset behavior),
- interruption aggregation behavior,
- split economy tools and source_type validation semantics.
2. Reconcile any rule wording drift with current tool contracts after future economy refactors.
3. Continue integrating edgerunner-income enforcement as needed with stricter engine-side workflows.

## Important Notes

- `decrease_player_eddies` currently enforces balance policy via `allow_negative_balance`.
- `increase_player_eddies` currently enforces source type policy (`JOB/HUSTLE/SELL`).
- Existing older entries in commit history may include unrelated staged workspace changes, as commits were requested “as-is”.
