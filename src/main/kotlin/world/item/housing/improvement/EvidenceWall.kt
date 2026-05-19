package world.item.housing.improvement

import world.util.NaturalInt

/**
 * An Evidence Wall allows the tenants to organize clues, strings, and photos to solve complex mysteries.
 */
class EvidenceWall(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.EVIDENCE_WALL_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
