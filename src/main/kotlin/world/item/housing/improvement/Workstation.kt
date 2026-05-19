package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Workstation provides a dedicated space for an Exec's Team Member, allowing them to 
 * develop as a full tenant.
 */
class Workstation(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.WORKSTATION_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
