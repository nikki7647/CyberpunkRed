---
inclusion: always
---

# Session Context

This file tracks the current development focus, recent completions, and next steps for the CyberpunkRedDM project. Update it at the end of each session.

---

## Current Focus
Designing and implementing the Housing tool suite — the set of MCP tools that allow the AI Gamemaster to read and mutate Housing objects in the engine.

---

## Recently Completed

### Housing Tool Suite (partial)
- **`GetHousingInfoTool.kt`** — new tool that looks up a housing by ID from `HousingKeyMap` and returns `housing.toString()`
- **`Housing.toString()`** — structured plain-text override added to the abstract `Housing` class. Covers: header, ownership/cost, corp-owned contract, physical stats, improvements with benefits, available slots, descriptors, additional mechanics
- **`HousingToolCategory.kt`** — `GetHousingInfoTool` registered between `GetHousingTemplatesTool` and `CreateHousingTool`
- **`housing_rules.txt` Section 5** — rule added telling the AI when to call `get_housing_info` and that it must never guess housing state from memory

### Architecture Decisions (Housing Tools)
- **Delta patch pattern** chosen over setter tools or reflection for `update_housing`. AI sends only the fields it wants to change; engine applies only those fields using a sealed `HousingPatch` class hierarchy
- **`Housing.toString()`** is the canonical representation for all tool responses — no separate formatter utility
- **Tool response format** is structured plain-text, not JSON — better for Gemini narrative context

---

## Next Up (in order)
1. **`update_housing` tool** — implement using sealed `HousingPatch` delta pattern (see Key Decisions below)
2. **`get_all_housing` tool** — list all registered housing IDs and names from `HousingKeyMap`; referenced in `housing_rules.txt` Section 5 as "to be implemented"
3. **`housing_rules.txt`** — add rules for `update_housing` and `get_all_housing` once those tools are built

---

## Key Decisions & Patterns

### Delta Patch Pattern for `update_housing`
Use a sealed class `HousingPatch` where each subclass represents one mutable field. The tool schema exposes all patchable fields as optional. The `execute()` method only constructs patch entries for keys present in `args`, so the AI sends only what it wants to change.

```kotlin
sealed class HousingPatch {
    data class IsRented(val value: Boolean) : HousingPatch()
    data class MonthlyRent(val value: NaturalInt) : HousingPatch()
    data class BaseSecurityDv(val value: Int) : HousingPatch()
    data class Flavor(val value: String) : HousingPatch()
    data class Location(val value: String) : HousingPatch()
    // one per mutable field on Housing
}
```

The tool returns `housing.toString()` after applying patches so the AI immediately sees the updated state.

### Improvement mutations are separate tools
`addImprovement`, `upgradeImprovement`, `removeImprovement` are distinct tools — they call the existing validated methods on `Housing` (`addImprovement()`, `upgrade()`, `removeImprovement()`) rather than going through the delta patch. This preserves the engine's validation logic (capacity checks, allowed types, duplicate checks).

### Type safety over reflection
Reflection was explicitly rejected. All field mutations go through explicit Kotlin code that wraps raw values in `NaturalInt`/`PositiveInt` as needed. The sealed `HousingPatch` hierarchy means the compiler enforces coverage of all patchable fields.

---

## Project Architecture Reminder
- **Engine-first**: Kotlin engine is source of truth. AI only narrates.
- **Two AI→engine channels**: Tags (`[HP: -5]`, `[PURCHASE: {...}]`) and Tools (Gemini function calls)
- **`HousingKeyMap`**: global singleton registry of all `Housing` instances by string ID
- **`NaturalInt` (≥0) / `PositiveInt` (>0)**: all numeric domain fields use these — never raw `Int` for domain values
- **`InterruptionHandler`**: pattern for any interactive CLI mechanic (menus, choices). Register in `HandlerRegistry.init()`
- **Gemini model**: `gemini-flash-latest`, `v1beta` endpoint — never change this
