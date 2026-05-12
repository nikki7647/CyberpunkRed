package world.item.housing.hq.improvement

/**
 * Represents an improvement that can be added to a housing property.
 */
abstract class Improvement(
    private val maxUpgradeLevel: Int,
    private val benefitsTable: Map<Int, String>,
    initialUpgradeLevel: Int
) {

    companion object {
        /**
         * The standard cost for acquiring or upgrading an improvement.
         */
        const val IMPROVEMENT_AND_UPGRADE_IP_COST = 40
    }

    /**
     * @return true if this improvement can be refunded for its cost, false otherwise.
     */
    abstract fun isRefundable(): Boolean

    /**
     * The current level of upgrades applied to this improvement.
     */
    var upgradeLevel: Int = initialUpgradeLevel
        private set

    /**
     * Calculates the total IP value/cost of this improvement based on its current level.
     */
    fun getIpValue(): Int = IMPROVEMENT_AND_UPGRADE_IP_COST * (upgradeLevel + 1)

    /**
     * Retrieves the narrative or mechanical benefit associated with the current upgrade level.
     * @throws RuntimeException if the benefits table does not contain an entry for the current level.
     */
    fun getBenefit(): String {
        return benefitsTable[upgradeLevel]
            ?: throw RuntimeException("${this::class.simpleName} benefit table missing entry for level: $upgradeLevel")
    }

    /**
     * Attempts to upgrade the improvement.
     * @return true if the upgrade was successful, false if the maximum level has already been reached.
     */
    fun upgrade(): Boolean {
        return if (upgradeLevel < maxUpgradeLevel) {
            upgradeLevel++
            true
        } else {
            false
        }
    }
}
