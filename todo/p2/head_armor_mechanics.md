# TODO: Head Armor Mechanics

Decouple Head and Body armor to support the Cyberpunk RED dual-location system.

## Proposed Mechanics

### 1. State Changes
- **Character.kt**: 
    - Replace `equippedArmor` with `equippedBodyArmor` and `equippedHeadArmor`.
    - Replace `armorSP` with `bodySP` and `headSP` (computed properties).
- **StateManager.kt**:
    - Update `[EQUIP_ARMOR]` to handle a `location` parameter (e.g., `[EQUIP_ARMOR: Kevlar, location: head]`).
    - Default to `body` if no location is specified.

### 2. Item Database
- Update `ItemDatabase.kt` to categorize armor by location (Head vs. Body).
- Ensure some items (like the Armored Trenchcoat) are flagged correctly (Head+Body coverage vs single location).

### 3. Prompt Awareness
- Update the Gemini system instruction to display the status clearly:
    > `Armor: Body SP 7 (Kevlar) | Head SP 0 (None)`

## Rule Reference (Corebook)
> "Armor is tracked separately for the Head and Body. If you aren't wearing a helmet, your Head SP is 0."
