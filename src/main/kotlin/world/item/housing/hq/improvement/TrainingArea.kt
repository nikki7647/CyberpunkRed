package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Training Area allows crew members to hone their combat and physical skills during downtime.
 */
class TrainingArea(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "Crew members can use one week of downtime to Practice one Skill: Athletics, " +
             "Archery, Autofire, Brawling, Evasion, Handgun, Heavy Weapons, Martial Arts, " +
             "Melee Weapon, or Shoulder Arms. Gains a +1 bonus until next IP reward or " +
             "until Practicing again.",
        1 to "Crew members can use one week of downtime to Practice one Skill (Athletics, " +
             "Archery, Autofire, Brawling, Evasion, Handgun, Heavy Weapons, Martial Arts, " +
             "Melee Weapon, or Shoulder Arms) for a +1 bonus. Additionally, Solo crew members " +
             "can select two different Skills from the list; both are considered Practiced."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
