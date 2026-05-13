package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Medbay provides advanced medical facilities for healing and drug synthesis.
 */
class Medbay(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "With access to a Medbay, crew members naturally heal as if their BODY was 2 points higher. " +
             "Medtech crew members gain a +2 bonus to Medicine checks when using this facility.",
        1 to "With access to a Medbay, crew members naturally heal as if their BODY was 2 points higher. " +
             "Medtech crew members gain a +2 bonus to Medicine checks when using this facility and " +
             "can use Science to Upgrade, Fabricate, and Invent Street Drugs as if they were a " +
             "Tech using the Maker Role Ability."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
