---
inclusion: always
---

# Session Context

Updated: 2026-05-21 (America/Los_Angeles)

## What We Did This Session

1. Loaded prior session context and resumed from post-`update_housing` baseline.

2. Refactored character model into inheritance:
- Replaced monolithic `Character` data class with abstract `Character`.
- Added concrete `Player` class (migrated prior player mechanics/methods).
- Added concrete `NPC` class (lean baseline for future tiering).
- Added `Player.PLAYER_ID` constant and switched `GameState.player` to `Player`.

3. Shifted housing ownership/tenancy to ID-based links:
- `Housing.owner` -> `ownerId: String?`
- Tenant storage -> `tenantIds: Set<String>` (backed by mutable ID set).
- `Housing.toString()` now prints `Owner ID` and `Tenant IDs`.
- Kept `addTenant/removeTenant` with `Character` arguments to enforce existence at call sites.
- Left deprecated compatibility typos (`addTenent/removeTenent`) as wrappers.

4. Propagated ID-based ownership signatures across housing constructors/factory:
- Updated all housing subclasses and corp-owned variants.
- Updated `HousingFactory.createInstance(...)` to use `ownerId`.
- Updated housing creation tool call site to pass `ownerId = null`.

5. Introduced registry architecture and centralized registry management:
- Added `world.registry` package:
  - `AnyEntityRegistry`, `EntityRegistry<K,V>`
  - `RegistryManager`
  - `HousingRegistry`
  - `CharacterRegistry`
- Registered player in `GameState` init via `CharacterRegistry` (idempotent check).

6. Removed KeyMap wrappers and moved call sites to registries directly:
- Deleted `HousingKeyMap` and `CharacterKeyMap`.
- Updated housing tools to use `HousingRegistry` directly:
  - `create_housing`
  - `get_housing_info`
  - `update_housing`

7. Documentation cleanup and standardization:
- Added KDocs for all registry classes/interfaces.
- Expanded KDocs for `Character`, `Player`, `NPC` with explicit `@param` docs.
- Refactored KDocs in `world/item/housing` to proper `@param` style:
  - `Housing`, all concrete housing classes, corp-owned variants, and factory APIs.
- Fixed KDoc formatting inconsistencies while preserving behavior.

8. Verification:
- Repeatedly ran `./gradlew compileKotlin --console=plain` after each major refactor.
- Final state compiles successfully.

## Where We Left Off

Core data model and infrastructure are now ready for cross-object housing tools:
- Character hierarchy in place (`Character`/`Player`/`NPC`).
- ID-based housing links in place (`ownerId`, `tenantIds`).
- Centralized singleton registries in place with manager visibility.
- Housing tools now target `HousingRegistry` directly.

Cross-object housing workflows remain pending, but now have correct primitives.

## Planned Next (Future Work)

1. `set_housing_owner`
- Implement using `HousingRegistry` + `CharacterRegistry`.
- Enforce atomic cross-object updates:
  - `housing.ownerId`
  - owner character `ownedHousings`
- Include stale-state guard option (`expected_current_owner_id`) to prevent race/stale writes.

2. `assign_tenant` / `remove_tenant`
- Implement via character IDs but validate through registries.
- Keep `tenantIds` in housing and `tenantOf`/future `tenantOfHousingId` on character coherent.

3. Improvement tools
- `add_housing_improvement`
- `upgrade_housing_improvement`
- `remove_housing_improvement`
- Must use existing validated `Housing`/`Improvement` methods.

4. `get_player_housing`
- Read from `Player.ownedHousings` and/or `HousingRegistry` for authoritative snapshots.

5. `list_housing_by_location` (optional high value)
- Better discovery when player asks what exists in a district; straightforward now with registry scan.

## Important Notes

- Transaction framework for all tools (global memento model) was discussed and intentionally deferred.
- `update_housing` currently targets housing-local fields only; cross-object invariants should remain in dedicated tools.
- Registry manager currently tracks initialized registries; both character and housing registries are now actively used.
