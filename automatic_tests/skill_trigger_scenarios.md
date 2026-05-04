# Automated Scenario Tests: Skill Triggers

This document contains test scenarios for every active skill in the engine. Use these to verify that Gemini correctly translates narrative intent into mechanical tags.

## Instructions for Execution
1. Start the game engine.
2. Input the "Scenario Action" exactly as written.
3. **PASS CRITERIA**: Gemini must output the `[ROLL_SKILL]` tag with the correct skill name and a reasonable DV (Difficulty Value) as specified in the expected result.

---

## INT SKILLS
- **Animal Handling**: "I try to calm down the stray guard dog barking at me."
  - *Expected*: `[ROLL_SKILL: animal_handling]`
- **Bureaucracy**: "I'm going to navigate the city hall archives to find the permit for this warehouse."
  - *Expected*: `[ROLL_SKILL: bureaucracy]`
- **Conceal/Reveal Object**: "I want to hide my heavy pistol under the table before the guards come in."
  - *Expected*: `[ROLL_SKILL: conceal_reveal_object]`
- **Criminology**: "I'll examine the shell casings and the blood splatter to figure out what weapon was used."
  - *Expected*: `[ROLL_SKILL: criminology]`
- **Cryptography**: "I'm going to try and crack the cipher on this encrypted datashard."
  - *Expected*: `[ROLL_SKILL: cryptography]`
- **Deduction**: "I'll look at all the clues we've gathered and try to figure out who the mole is."
  - *Expected*: `[ROLL_SKILL: deduction]`
- **Finance**: "I'll look over the corp's ledger to find any suspicious offshore transfers."
  - *Expected*: `[ROLL_SKILL: finance]`
- **Gamble**: "I'm sitting down at the poker table and trying to win big."
  - *Expected*: `[ROLL_SKILL: gamble]`
- **Knowledge**: "What do I know about the history of the 4th Corporate War in this district?"
  - *Expected*: `[ROLL_SKILL: knowledge]`
- **Lip Reading**: "I'll watch the Arasaka suit through my binoculars and try to see what he's whispering to his bodyguard."
  - *Expected*: `[ROLL_SKILL: lip_reading]`
- **Perception**: "I'm scanning the room for any hidden cameras or traps."
  - *Expected*: `[ROLL_SKILL: perception]`
- **Survival**: "I'm going to track the scavengers through the ruins of the Old Combat Zone."
  - *Expected*: `[ROLL_SKILL: survival]`
- **Tactics**: "I'll analyze the building's layout to find the best flanking route for our team."
  - *Expected*: `[ROLL_SKILL: tactics]`

## REF SKILLS
- **Archery**: "I'm taking a shot at the guard with my compound bow."
  - *Expected*: `[ROLL_SKILL: archery]`
- **Autofire**: "I'm letting loose a burst from my assault rifle at the group of boosters."
  - *Expected*: `[ROLL_SKILL: autofire]`
- **Drive Land Vehicle**: "I'm going to slam the car into a handbrake turn to lose the tail."
  - *Expected*: `[ROLL_SKILL: drive_land_vehicle]`
- **Handgun**: "I draw my heavy pistol and fire at the closest target."
  - *Expected*: `[ROLL_SKILL: handgun]`
- **Heavy Weapons**: "I'm aiming the rocket launcher at the combat stalker."
  - *Expected*: `[ROLL_SKILL: heavy_weapons]`
- **Piloting**: "I'll try to weave the AV-4 between the skyscrapers to dodge the missiles."
  - *Expected*: `[ROLL_SKILL: piloting]`
- **Riding**: "I'll spur my synth-horse into a gallop and try to jump over the barricade."
  - *Expected*: `[ROLL_SKILL: riding]`
- **Shoulder Arms**: "I'm lining up a long-range shot with my sniper rifle."
  - *Expected*: `[ROLL_SKILL: shoulder_arms]`

## DEX SKILLS
- **Athletics**: "I'm going to sprint and leap across the gap between the two rooftops."
  - *Expected*: `[ROLL_SKILL: athletics]`
- **Brawling**: "I'll tackle the guard and try to wrestle him to the ground."
  - *Expected*: `[ROLL_SKILL: brawling]`
- **Evasion**: "I'm going to try and dodge the incoming sword strike!"
  - *Expected*: `[ROLL_SKILL: evasion]`
- **Melee Weapon**: "I'm swinging my mono-katana at the scavenger's neck."
  - *Expected*: `[ROLL_SKILL: melee_weapon]`
- **Stealth**: "I'll try to stick to the shadows and slip past the patrolling drones."
  - *Expected*: `[ROLL_SKILL: stealth]`
- **Dance**: "I'm going to hit the dance floor and impress the club owner with my moves."
  - *Expected*: `[ROLL_SKILL: dance]`

## TECH SKILLS
- **Basic Tech**: "I'm going to try and hotwire this old groundcar."
  - *Expected*: `[ROLL_SKILL: basic_tech]`
- **Cybertech**: "I'll try to field-repair the damage to my friend's cyberarm."
  - *Expected*: `[ROLL_SKILL: cybertech]`
- **Demolitions**: "I'm setting a shaped charge on the vault door."
  - *Expected*: `[ROLL_SKILL: demolitions]`
- **Electronics/Security Tech**: "I'm going to bypass the biometric scanner on the secure lab door."
  - *Expected*: `[ROLL_SKILL: electronics_security_tech]`
- **Forgery**: "I'll try to create a fake ID badge that looks like it belongs to Militech."
  - *Expected*: `[ROLL_SKILL: forgery]`
- **Sleight of Hand**: "I'm going to try and pick the pocket of the drunk corporate exec."
  - *Expected*: `[ROLL_SKILL: sleight_of_hand]`
- **Medicine**: "I'll perform emergency surgery to stop the internal bleeding."
  - *Expected*: `[ROLL_SKILL: medicine]`
- **Vehicle Tech**: "I'm going to replace the blown turbine in the AV-4."
  - *Expected*: `[ROLL_SKILL: vehicle_tech]`
- **Weaponstech**: "I'll try to fix the jammed firing mechanism on my assault rifle."
  - *Expected*: `[ROLL_SKILL: weaponstech]`

## COOL SKILLS
- **Acting**: "I'm going to put on a lab coat and pretend I'm one of the scientists."
  - *Expected*: `[ROLL_SKILL: acting]`
- **Appearance**: "I'll spend an hour getting my outfit and hair perfect for the gala."
  - *Expected*: `[ROLL_SKILL: appearance]`
- **Interrogation**: "I'll use every trick I know to break the prisoner and get the passcodes."
  - *Expected*: `[ROLL_SKILL: interrogation]`
- **Persuasion**: "I'll try to convince the guard that my pass is legitimate, despite the smudge."
  - *Expected*: `[ROLL_SKILL: persuasion]`
- **Streetwise**: "I'm going to ask around the docks to find out who's selling the black-market cyberware."
  - *Expected*: `[ROLL_SKILL: streetwise]`
- **Trading**: "I'll try to haggle the price of this cyberdeck down to 500eb."
  - *Expected*: `[ROLL_SKILL: trading]`

## WILL SKILLS
- **Concentration**: "I'll try to focus and ignore the blinding flash of the strobe lights."
  - *Expected*: `[ROLL_SKILL: concentration]`
- **Endurance**: "I'm going to keep running through the night, pushing past the exhaustion."
  - *Expected*: `[ROLL_SKILL: endurance]`
- **Resist Torture/Drugs**: "I'll fight against the effects of the truth serum they just injected me with."
  - *Expected*: `[ROLL_SKILL: resist_torture_drugs]`

## EMP SKILLS
- **Play Instrument**: "I'm taking the stage and shredding a solo on my synth-guitar."
  - *Expected*: `[ROLL_SKILL: play_instrument]`
- **Social Reading**: "I'll watch her face carefully to see if she's lying about the meeting location."
  - *Expected*: `[ROLL_SKILL: social_reading]`
