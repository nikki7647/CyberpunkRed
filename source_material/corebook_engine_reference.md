# Cyberpunk RED Corebook: Engine-Oriented Rules Distillation (v1)

Purpose: implementation-focused extraction of mechanics, constraints, and item-effect semantics from `source_material/corebook.pdf`, excluding narrative fiction text and art.

Source baseline:
- Primary source: `source_material/corebook.pdf`
- Extraction working text: `tmp/corebook_raw.txt` and chapter slices in `tmp/`

Important:
- This file is a normalized engineering reference, not a verbatim transcription.
- For exact numeric tables, treat cited page sections as canonical and ingest directly.

## 1) Core Resolution Model

Book refs: `Getting it Done` (~p.125+), `Resolving Actions with Skills` (~p.128+), extracted anchors in `tmp/corebook_rules_mechanics.txt`.

- Default check model: `STAT + Skill + 1d10` versus a GM-set DV or opposed roll.
- Opposed checks: both sides roll relevant `STAT + Skill + 1d10`; higher total wins (defender wins ties where stated by subsystem).
- Critical success/failure:
  - Critical success: natural 10 on d10, roll extra d10 and add.
  - Critical failure: natural 1 on d10, roll extra d10 and subtract.
- Complementary skill flow: one successful related check can grant a bonus to a subsequent check when the relation is valid.
- Retry policy is contextual; repeated attempts are not free by default and should usually require changed circumstances.

Engine mapping:
- Deterministic: formula resolution, DV comparison, crit math.
- AI-assist: picking skill candidate from player intent + fiction.
- Hybrid: fail-forward consequence text after deterministic result.

## 2) Character State and Derived Stats

Book refs: `Fitted for the Future` (~p.71+).

- Track base STATs (INT, REF, DEX, TECH, COOL, WILL, LUCK, MOVE, BODY, EMP).
- Derived state includes at minimum:
  - HP
  - Wound thresholds/state
  - Death Save basis
  - Humanity (HUM)
- Humanity rule:
  - Initial HUM = `EMP * 10`.
  - As HUM drops, EMP drops whenever HUM crosses down into a lower tens bracket.
- Armor penalties can reduce REF/DEX/MOVE by worn armor class penalty; apply most severe current penalty once.

Engine mapping:
- Deterministic: derived-stat computation, threshold transitions.
- AI-assist: narration of social/emotional effects from low EMP/HUM.

## 3) Cyberware System Semantics

Book refs: `Putting the Cyber into the Punk` (~p.107+), table anchors around Cyberware pages (~p.110+).

Canonical cyberware fields to persist:
- `name`
- `category` (Fashionware, Neuralware, Cyberoptics, Cyberaudio, Internal, External, etc.)
- `install_tier` (`Mall`, `Clinic`, `Hospital`)
- `cost_eb` + `price_category`
- `humanity_loss` (preset at chargen, dice-based post-chargen)
- `prerequisites` (e.g., foundational ware requirements)
- `option_slots_used`
- `option_slots_capacity` (foundational ware and category caps)
- `stacking_rule` (many effects do not stack unless explicitly allowed)

Critical behavior:
- Foundational dependencies exist (e.g., Neural Link for many Neuralware options).
- Option-slot economy is a hard constraint.
- Some options must be paired (notably certain eye/ear options).
- Cannot install cyberware while suffering a related Critical Injury.
- Humanity loss is a first-class mechanical effect.
- Medical-grade replacement ware can be no-HL in specified contexts; model separately from enhancement ware.

Engine mapping:
- Deterministic: prerequisite graph, slot accounting, HL/EMP/HUM transitions.
- AI-assist: non-numeric ability interpretation when data entry says “permits X”.

## 4) Combat Engine Rules (Friday Night Firefight)

Book refs: `Friday Night Firefight` (~p.167+), with additional injury/healing rules in `Trauma Team` (~p.219+).

Core flow:
- Turn-based action economy.
- Hit resolution against range-based DV (or opposed defense where applicable).
- Damage reduced by target SP at hit location.
- On penetrating damage, armor ablation applies by location.
- Wound states update from current HP.
- Mortally wounded state invokes repeated Death Saves.

Key special mechanics:
- Aimed shots: target specific location with harder hit requirements and location-specific outcomes.
- Autofire:
  - Consumes higher ammo per attack.
  - Uses Autofire range DV table.
  - Damage scaling tied to margin over DV and weapon autofire multiplier cap.
  - Cannot be used for aimed shots.
- Suppressive fire: area control forcing targets to react/move/take hits per resolution rules.
- Grenades/explosives: area checks, cover interaction, and special ammo payload effects.
- Martial arts/special move rules can inflict specific critical injuries or armor interactions.

Armor model:
- SP tracked separately for head/body (and vehicle where relevant).
- Highest SP source per location applies; SP does not stack in same location.
- Heavier armor imposes REF/DEX/MOVE penalties.
- Some damage sources bypass armor.

Engine mapping:
- Deterministic: DV hit math, damage pipeline, ablation, wound-state transitions, death saves.
- AI-assist: tactical/narrative description only after engine result.

## 5) Critical Injuries, Stabilization, Healing, Drugs

Book refs: `Trauma Team` (~p.219+), with combat cross-links.

- Critical injury trigger and lookup is deterministic by attack conditions/table results.
- Critical injuries have:
  - immediate effects
  - optional bonus damage
  - treatment DV
  - possible surgery DV
  - permanent or temporary flags
  - death-save penalty modifiers for many injuries
- Mortally wounded characters:
  - roll Death Save each round/interval per rules
  - failure is lethal
  - escalating Death Save penalty until stabilized to safe threshold
- Stabilization starts natural healing or pulls target out of immediate mortal collapse.
- Healing includes:
  - natural healing rates
  - pharmaceuticals (e.g., Speedheal/Antibiotics) with explicit constraints
  - hospital/therapy pathways and cost gates
- Poisons/drugs use Resist Torture/Drugs checks versus effect DV.

Engine mapping:
- Deterministic: injury registry, treatment/surgery gating, death-save loop.
- AI-assist: symptom flavor and medical scene prose.

## 6) Netrunning and NET Architecture

Book refs: `Netrunning` (~p.195+).

Core modeled entities:
- Cyberdeck with slots + installed programs/hardware
- Architecture floors/nodes (password, file, control node, black ICE, etc.)
- Interface action set and per-turn NET actions
- Per-node DVs and contested control logic

Key semantics:
- Control nodes have takeover DVs and can be contested.
- Cloak/Pathfinder/Virus behaviors generate stateful net-combat and stealth interactions.
- Some cyberdeck access paths include biometric or security-tech DV bypass routes.

Engine mapping:
- Deterministic: node state machine + DV checks + effect application.
- AI-assist: environment presentation and non-critical descriptive pacing.

## 7) Economy, Availability, Markets, and Lifestyle

Book refs: `Everyday Life` (~p.315+), `The New Street Economy` (~p.333+), `Night Market` (~p.337+), `Lifestyle & Housing` (~p.377+), `Making a Living` (~p.381+).

Price category model (must be canonical enum):
- `Cheap` (~10eb)
- `Everyday` (~20eb)
- `Costly` (~50eb)
- `Premium` (~100eb)
- `Expensive` (~500eb)
- `Very Expensive` (~1,000eb)
- `Luxury` (~5,000eb)
- `Super Luxury` (~10,000eb+)

Availability logic:
- Not all items are always normally purchasable.
- Night Markets and Fixer reach materially alter what can be sourced.
- Midnight Markets are higher-tier rare sourcing events.
- Treat market generation as deterministic tables + seeded randomness.

Lifestyle/housing:
- Monthly lifestyle and rent are persistent upkeep mechanics.
- Starting assumptions vary by role/context (e.g., non-Exec baseline container + kibble; Exec corporate housing/lifestyle constraints).
- Missed upkeep should have deterministic downstream consequences (degradation/pressure hooks).

Income:
- Hustles and role-based earning are structured mechanics, not freeform narrative grants.

Engine mapping:
- Deterministic: monthly ledger ticks, sourcing rules, market generation.
- AI-assist: offer framing, seller flavor, and consequence narration.

## 8) Weapon, Armor, Cyberware, Gear Data: Ingestion Targets

To fully implement “quantifiable + operational” rules, ingest all row data from these sections into structured data files:

1. Weapons and armor base lists (`Fitted for the Future`, ~p.91+)
2. Cyberware tables and option trees (`Putting the Cyber into the Punk`, ~p.110+)
3. Night Market appendix item master list (`The New Street Economy`, ~p.340+)
4. Lifestyle & Housing tables (~p.377+)
5. Drug/medical tables (~p.227+, ~p.222+ contexts)

Suggested schema per row:
- `id`
- `name`
- `type`
- `subtype`
- `price_category`
- `cost_eb`
- `availability_gate` (always / market / fixer-rank / GM-choice)
- `prerequisites`
- `mechanical_effects` (machine-readable)
- `ai_effect_notes` (short non-deterministic interpretation hints)
- `source_page`

## 9) AI-Assist Boundary Rules (for Engine-First Consistency)

Use AI only for:
- choosing prose and NPC/world reactions
- interpreting intentionally open-text item effects into pre-approved effect tags
- proposing candidate skill when multiple skills are plausible

Do not use AI for:
- state mutation without engine validation
- hidden math or off-ledger resource changes
- deciding availability/cost outside table-driven rules

## 10) Open Extraction Work Needed for “All Values Complete”

This v1 distillation captures the rule architecture and deterministic semantics.  
To reach full implementation completeness, next step is a strict table transcription pass into machine data:

- `weapons.csv/json`
- `armor.csv/json`
- `cyberware.csv/json`
- `gear.csv/json`
- `ammo_and_mods.csv/json`
- `lifestyle_housing.csv/json`
- `medical_and_drugs.csv/json`

All rows should carry `source_page` for auditability.

