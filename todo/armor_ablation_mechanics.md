# TODO: Armor Ablation Mechanics

Implement the Cyberpunk RED rules for armor degradation when taking damage.

## Proposed Mechanics
- **Tracking Ablation**: Add `headAblation` and `bodyAblation` variables to the `Character` class to track permanent SP loss.
- **Ablation Trigger**: Update the `StateManager` to handle an `[ABLATE_ARMOR: head/body]` tag, which the AI DM should emit whenever a character takes damage that exceeds their current SP.
- **Computed SP**: Update `getEffectiveArmorSP()` to subtract the relevant ablation value from the base SP of the gear/cyberware.
- **Repair Rules**: Add logic or tags for repairing ablated armor (e.g., using a Tech skill or paying eddies at a Fixer).

## Rule Reference (Corebook)
> "Whenever damage exceeds your Armor's SP, you take the damage and your armor is ablated, reducing its SP by 1 point until it is repaired."
