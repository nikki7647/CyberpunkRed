package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Garage provides secure parking and a workspace for vehicles.
 */
class Garage(
    initialUpgradeLevel: NaturalInt = NaturalInt(0)
) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.GARAGE_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
