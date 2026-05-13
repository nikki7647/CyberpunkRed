package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Lockup is a reinforced room used to securely hold prisoners.
 */
class Lockup(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = mapOf(
        0 to "A soundproof place where a crew can keep a single prisoner. Escape requires BODY 13+",
        1 to "A soundproof facility with separate cells for up to three prisoners. Escape requires " +
             "BODY 13+. Lawmen gain a +2 bonus to Interrogation checks against prisoners held " +
             "here for at least one day."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
