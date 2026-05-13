package world.item.housing.hq.improvement

import world.util.NaturalInt

/** Represents an improvement that can be added to a housing property. */
abstract class Improvement(
        /** The maximum level this improvement can be upgraded to. */
        private val maxUpgradeLevel: NaturalInt,

        /** A mapping of upgrade levels to their respective narrative or mechanical benefits. */
        private val benefitsTable: Map<Int, String>,

        /** The starting upgrade level for this improvement instance. */
        initialUpgradeLevel: NaturalInt
) {
    init {
        require(initialUpgradeLevel.value <= maxUpgradeLevel.value) {
            "Initial upgrade level ($initialUpgradeLevel) cannot exceed max upgrade level " +
                    "($maxUpgradeLevel) for ${this::class.simpleName}."
        }
    }

    companion object {
        /** The standard cost for acquiring or upgrading an improvement. */
        const val IMPROVEMENT_AND_UPGRADE_IP_COST = 40
    }

    /** The current level of upgrades applied to this improvement. */
    var upgradeLevel: NaturalInt = initialUpgradeLevel
        private set

    /** Calculates the total IP value/cost of this improvement based on its current level. */
    fun getIpValue(): Int = IMPROVEMENT_AND_UPGRADE_IP_COST * (upgradeLevel.value + 1)

    /**
     * Retrieves the narrative or mechanical benefit associated with the current upgrade level.
     * @throws RuntimeException if the benefits table does not contain an entry for the current
     * level.
     */
    fun getBenefit(): String {
        return benefitsTable[upgradeLevel.value]
                ?: throw RuntimeException(
                        "${this::class.simpleName} benefit table missing entry for level: $upgradeLevel"
                )
    }

    /**
     * Attempts to upgrade the improvement.
     * @throws IllegalStateException if the maximum upgrade level has already been reached.
     */
    fun upgrade() {
        check(upgradeLevel.value < maxUpgradeLevel.value) {
            "Cannot upgrade ${this::class.simpleName}: Maximum upgrade level (${maxUpgradeLevel.value}) has already been reached."
        }
        upgradeLevel = NaturalInt(upgradeLevel.value + 1)
    }
}
