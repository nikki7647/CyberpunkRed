# TODO: Housing Mechanics

Implement a housing system that tracks where the player lives and handles monthly rent.

## Proposed Mechanics
- **Housing Tiers**:
    - **Cargo Container**: 0eb (if owned) or 500eb.
    - **Studio Apartment**: 1500eb.
    - **Upscale Apartment**: 7500eb.
- **State Update**: Add `housingTier` to the `Character` class.
- **Economic Integration**: Update `LifestyleManager` (or a new `HousingManager`) to listen for `MonthRolloverEvent` and deduct rent based on the current `housingTier`.
- **Narrative Buffs**: Higher-tier housing should provide narrative bonuses to social standing or safety.

## Rule Reference (Corebook)
> "Rent is paid on the first of every month. If you can't pay, the landlord (or the corp) kicks you to the curb."
