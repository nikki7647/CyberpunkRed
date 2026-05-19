package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Training Area allows tenants to hone their combat and physical skills during downtime.
 */
class TrainingArea(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.TRAINING_AREA_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
