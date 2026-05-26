---
inclusion: always
---

# Session Context

Updated: 2026-05-24 (America/Los_Angeles)

## What We Did This Session

1. Implemented `set_housing_owner` tool end-to-end in housing tool pipeline.
- Added `src/main/kotlin/engine/tool/housing/SetHousingOwnerTool.kt`.
- Registered it in `HousingToolCategory` so it is exposed through `ToolRegistry`.
- Supports both:
  - ownership transfer (`housing_id` + `new_owner_character_id`)
  - de-own/unowned (`housing_id` only, or null/blank `new_owner_character_id`).

2. Enforced bidirectional consistency during owner changes.
- On ownership change:
  - old owner is removed from housing tenants
  - old owner `housingCapability.tenantOf` is nulled if it points at that housing
  - new owner is attached as tenant and owner
  - new owner previous housing is detached; if they owned previous housing, previous housing owner is nulled.
- If new owner has no `housingCapability`, tool creates one.

3. Refactored housing capability model to object reference.
- `HousingCapability` changed from `tenantOfHousingId: String` to `tenantOf: Housing?`.
- `HousingCapability.toString()` still prints only housing ID for AI readability.
- `Player` compatibility accessors updated so `tenantOfHousingId` still works via `HousingRegistry` lookup.

4. Updated AI rule guidance for housing ownership workflows.
- `src/rules/housing_rules.txt` now explicitly states:
  - ownership changes must use `set_housing_owner` in all scenarios (not only purchase)
  - creating housing does not set owner
  - if AI wants newly created housing to be owned, call `set_housing_owner` immediately after `create_housing`
  - de-own behavior is available through `set_housing_owner`.

5. Ran gameplay verification in `--debug` mode with transcript capture.
- Verified actual tool calls in runtime logs:
  - `create_npc`
  - `create_housing`
  - `set_housing_owner` to NPC
  - `set_housing_owner` transfer to player after sale agreement
- Verified purchase flow deducted eddies (`5,000,000 -> 4,940,000`).
- Added captured runs:
  - `tmp/debug_run_output.txt`
  - `tmp/debug_run_transfer_output.txt`
  - `tmp/debug_run_with_input.txt`
  - `tmp/debug_run_with_input_sale_complete.txt`

6. Committed all related code/rule updates.
- Commit: `77524d4`
- Message: `Add set_housing_owner transfer/de-own flow and update housing rules`

7. Verification
- `./gradlew compileKotlin --console=plain` passes after tool and model updates.

## Where We Left Off

Housing ownership pipeline is now operational in tools + rules:
- AI can create NPC/housing and assign owner.
- AI can transfer ownership to another character.
- AI can de-own housing.
- Character-housing linkage is synchronized during ownership changes.

## Planned Next (Future Work)

1. Optional: add stale-write guard to `set_housing_owner` (`expected_current_owner_id`).
2. Optional: add dedicated housing tenant tools if needed beyond owner-driven tenancy.
3. Continue character capability/tool expansions as requested.

## Important Notes

- `set_housing_owner` currently handles ownership/tenant linkage only; money movement remains separate.
- `update_housing` remains scoped to housing-local mutable fields.
