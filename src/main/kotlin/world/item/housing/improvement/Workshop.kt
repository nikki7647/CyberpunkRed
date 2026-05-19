package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Workshop is a high-tech facility that allows Techs to work on multiple projects 
 * simultaneously with increased efficiency.
 */
class Workshop(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.WORKSHOP_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
