package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Lounge is a comfortable area designed for social interaction and business negotiations.
 */
class Lounge(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.LOUNGE_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
