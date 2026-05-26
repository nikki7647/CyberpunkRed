---
inclusion: always
---

# Session Context

Updated: 2026-05-25 (America/Los_Angeles)

## What We Did This Session

1. Added stale-write guard to ownership transfer tool.
- `set_housing_owner` now supports optional `expected_current_owner_id`.
- If provided and mismatched against actual owner, tool fails with a stale-state error and performs no mutation.
- Existing behavior remains unchanged when the field is omitted.

2. Implemented dedicated tenant management tools.
- Added:
  - `src/main/kotlin/engine/tool/housing/AddHousingTenantTool.kt`
  - `src/main/kotlin/engine/tool/housing/RemoveHousingTenantTool.kt`
  - `src/main/kotlin/engine/tool/housing/ClearHousingTenantsTool.kt`
- Registered all three in `HousingToolCategory`.

3. Enforced owner/tenant invariants in tool logic.
- Owner cannot be removed as tenant via tenant tools.
- `clear_housing_tenants` always preserves owner tenancy.
- If a character owns a housing, they cannot be added as tenant to a different housing.
- Character tenancy remains max-1; valid `add_housing_tenant` moves tenancy from previous housing to target.
- `add_housing_tenant` supports optional stale-write guard `expected_current_housing_id`.

4. Refactored capability model to shared parent class.
- Added `src/main/kotlin/world/character/capability/CharacterCapability.kt` with `val character: Character`.
- All `*Capability` classes now subclass `CharacterCapability`.
- `HousingCapability.toString()` now includes:
  - `tenant_of_housing_id`
  - `owned_housing_id` (or `(not owner)`).

5. Rewired character capability construction to support bidirectional references.
- `Player` now constructs all capabilities with `this`.
- `NPC` now constructs its capabilities in `init` with `this`.
- `NPCFactory` now passes raw capability inputs into `NPC` constructor instead of prebuilding capability instances.
- `SetHousingOwnerTool` now creates missing housing capability via `HousingCapability(newOwner, null)`.

6. Updated housing AI rules.
- `src/rules/housing_rules.txt` now documents:
  - tenant tool responsibilities
  - mandatory owner-tenancy behavior
  - owner cross-housing restriction
  - stale-write/retry guidance for both ownership and tenancy changes.

7. Verification
- `./gradlew compileKotlin --console=plain` passed after changes.

8. Committed the full change set.
- Commit: `70190cc`
- Message: `Add tenant management tools and character capability base class`

## Where We Left Off

Housing ownership + tenancy pipeline is now operational in tools + rules:
- AI can set/transfer/clear ownership with stale-write protection.
- AI can add/remove/clear non-owner tenants through dedicated tenant tools.
- Owner-tenancy and cross-housing ownership constraints are enforced at tool level.
- Character capability model now has back-reference (`CharacterCapability.character`) and housing ownership visibility in `HousingCapability.toString()`.

## Planned Next (Future Work)

1. Add targeted tests for tenant tool invariants and stale-write guard paths.
2. Optionally add stale-write guard for tenant removal/clear operations if concurrency pressure rises.
3. Continue housing/economy integration work (ownership changes still do not transfer money automatically).

## Important Notes

- `set_housing_owner` and tenant tools handle linkage/state invariants only; money movement remains separate.
- `update_housing` remains scoped to housing-local mutable fields.
