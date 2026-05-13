package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Server Room provides the HQ with a dedicated NET Architecture and facilities for 
 * cyberdeck and program development.
 */
class ServerRoom(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "The HQ now has a NET Architecture (20,000eb budget).",
        1 to "The HQ now has a NET Architecture (20,000eb budget). Additionally, a Netrunner " +
             "crew member can use Electronics/Security Tech to Upgrade, Fabricate, and Invent " +
             "Cyberdecks, Cyberdeck Hardware, and Cyberdeck Programs as if they were a Tech " +
             "using the Maker Role Ability. The Netrunner's Upgrade, Fabrication, or Invention " +
             "Expertise is equal to their Interface Rank for this purpose."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
