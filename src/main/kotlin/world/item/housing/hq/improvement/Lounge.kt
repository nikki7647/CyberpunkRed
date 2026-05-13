package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Lounge is a comfortable area designed for social interaction and business negotiations.
 */
class Lounge(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "During in-person meetings held in the Lounge, Fixer crew members gain a +2 bonus to " +
             "Bureaucracy, Finance, Persuasion, Social Reading, and Trading checks.",
        1 to "During in-person meetings held in the Lounge, Fixer crew members gain a +2 bonus to " +
             "Bureaucracy, Finance, Persuasion, Social Reading, and Trading checks. Additionally, " +
             "Fixer and Media crew members gain a +2 bonus to all checks made to set up meetings " +
             "with their professional networks (Contacts, Clients, Access, or Sources)."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
