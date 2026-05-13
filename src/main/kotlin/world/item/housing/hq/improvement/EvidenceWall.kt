package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * An Evidence Wall allows the crew to organize clues, strings, and photos to solve complex mysteries.
 */
class EvidenceWall(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "Provides a +2 bonus to Criminology, Knowledge, Deduction, Cryptography, Forgery, and " +
             "Arts checks made inside the HQ.",
        1 to "Provides a +3 bonus to Lawman crew members and a +2 bonus to crew members in " +
             "all other roles for Criminology, Knowledge, Deduction, Cryptography, Forgery, and " +
             "Arts checks made in the HQ. Media crew members also gain +1 to Credibility Rank " +
             "(Believability only) for related stories."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
