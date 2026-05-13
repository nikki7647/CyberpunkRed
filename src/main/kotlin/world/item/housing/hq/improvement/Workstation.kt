package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Workstation provides a dedicated space for an Exec's Team Member, allowing them to 
 * develop as a full crew member.
 */
class Workstation(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "Improves one Exec Team Member (chosen when purchased). This Team Member is " +
             "considered a full crew member: they gain IP/Cash alongside their Exec. They " +
             "are loyal to their Exec, not the Corp. If the Workstation is lost, they stop " +
             "gaining IP/Cash but keep previous benefits.",
        1 to "Improved Team Members no longer use the Loyalty System; they remain loyal unless " +
             "actively betrayed. If this Upgraded Workstation is lost, the crew MUST restore " +
             "it before spending HQ IP on anything else. If they fail to do so, the Improved " +
             "Team Member returns to the Corporation and is replaced by a standard Team Member."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
