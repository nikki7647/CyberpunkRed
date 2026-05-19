package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Medbay provides advanced medical facilities for healing and drug synthesis.
 */
class Medbay(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.MEDBAY_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
