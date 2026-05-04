# TODO: Aimed Shots & Location Damage

Implement the rules for targeting specific body parts and tracking location-specific armor.

## Proposed Mechanics

### 1. Dual-Location Armor
- **State Update**: Split `equippedArmor` into `equippedHeadArmor` and `equippedBodyArmor`.
- **SP Tracking**:
    - `headSP`: Computed based on headgear + cyberware (e.g., Subdermal Armor).
    - `bodySP`: Computed based on body armor + cyberware.
- **Prompting**: Update the system instruction so Gemini knows exactly what the SP is for both locations.

### 2. Aimed Shot Execution
- **Aimed Shot (Head)**:
    - Penalty: -8 to the attack roll.
    - Effect: If damage exceeds SP, the remaining damage is multiplied by 2.
- **Aimed Shot (Hand/Leg)**:
    - Penalty: -8 to the attack roll.
    - Effect: Disarm or Movement penalty if damage penetrates SP.

## Rule Reference (Corebook)
> "Aimed Shots are made at a -8 penalty... Aimed Shot to the Head: If the damage penetrates SP, the damage is multiplied by 2."
