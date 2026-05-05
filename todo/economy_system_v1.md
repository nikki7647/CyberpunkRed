# Economy System (The Flexible Banker)

## Objective
Implement a "Suggest & Verify" economy model where Gemini handles the narrative pricing while the Kotlin Engine acts as the authoritative "Banker" for balance updates and price validation.

## Core Roles
- **Gemini (The Merchant)**:
    - Identifies item categories.
    - Adjusts prices based on narrative context (Scarcity, Reputation, Location).
    - Emits the `[TRANSACTION]` tag to trigger a purchase or sale.
- **Engine (The Banker)**:
    - Stores the **Base Price Database** (`data/prices.json`).
    - Validates that Gemini's suggested price is within "Reasonable Bounds" (e.g., +/- 50% of the category base).
    - Deducts/Adds Eddies to the `Character` state.
    - Automatically adds/removes items from the `Inventory` state.

## Technical Components
### 1. Price Database (`data/prices.json`)
A structured list of standard Cyberpunk Red gear and their base price categories:
- **Cheap**: 10eb
- **Costly**: 50eb
- **Premium**: 100eb
- **Expensive**: 500eb
- **Very Expensive**: 1,000eb
- **Luxury**: 5,000eb+

### 2. The Transaction Tag
`[TRANSACTION: { "item": "Heavy Pistol", "price": 600, "action": "buy" }]`

### 3. Automated Sinks
- **Lifestyle & Rent**: Automated deduction every 30 in-game days.
- **Ammunition**: Bulk restocking tags (e.g., `[RESTOCK: "pistol_ammo"]`).

## Task List
- [ ] Create `data/prices.json` with corebook item categories.
- [ ] Implement `TransactionHandler` in `GameStateManager`.
- [ ] Add `eddies` and `inventory` fields to the `Character` Kotlin model.
- [ ] Implement the "Reasonable Bounds" validation logic to prevent economy-breaking hallucinations.
- [ ] Add instructions to `data/rules/economy_rules.txt` (NEW) for Gemini on how to haggle and use the tags.
