package world.item.housing.implementable

import world.util.NaturalInt

/**
 * An interface for housing that is owned or sponsored by a Corporation.
 * This introduces narrative "strings" and conditions that the player must follow
 * to maintain their residency.
 */
interface CorpOwnedHousing {
    /**
     * The monthly cost of the housing under the corporate contract.
     */
    val monthlyCostCorpOwned: NaturalInt

    /**
     * The list of specific rules, obligations, or narrative constraints 
     * associated with this corporate housing contract.
     */
    val contractConditions: MutableList<String>
}
