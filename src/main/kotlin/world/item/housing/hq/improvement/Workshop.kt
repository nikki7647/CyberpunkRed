package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Workshop is a high-tech facility that allows Techs to work on multiple projects 
 * simultaneously with increased efficiency.
 */
class Workshop(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "Whenever a Tech crew member uses Upgrade, Fabrication, or Invention Maker " +
             "Expertise in the Workshop, they can assign an equal amount of time to a second " +
             "project without spending additional downtime.",
        1 to "Whenever a Tech crew member uses Upgrade, Fabrication, or Invention Maker " +
             "Expertise in the Workshop, they can assign an equal amount of time to a second " +
             "AND a third project without spending additional downtime."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
