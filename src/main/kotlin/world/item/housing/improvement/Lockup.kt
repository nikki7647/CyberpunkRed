package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Lockup is a reinforced room used to securely hold prisoners.
 */
class Lockup(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.LOCKUP_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
