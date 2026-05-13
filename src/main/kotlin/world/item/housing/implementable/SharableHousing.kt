package world.item.housing.implementable

import world.character.Character
import world.util.PositiveInt

/**
 * An interface for housing that can be shared between multiple characters (tenants).
 * This manages occupancy limits and tenant tracking.
 */
interface SharableHousing {
    /**
     * The maximum number of people who can live here comfortably before overcrowding penalties
     * apply.
     */
    val maxOccupancy: PositiveInt

    /**
     * A narrative description or identifier of the rental or maintenance contract.
     */
    var monthlyRentOrHQMaintenanceContract: String

    /**
     * The set of characters currently residing in this housing property. 
     * This should typically be initialized as an [OccupancySet].
     */
    val tenants: OccupancySet

    /**
     * A specialized MutableSet that enforces a maximum size based on a limit provider.
     */
    class OccupancySet private constructor(
        private val limitProvider: () -> PositiveInt,
        private val innerSet: MutableSet<Character> = mutableSetOf()
    ) : MutableSet<Character> by innerSet {

        init {
            val limit = limitProvider()
            require(innerSet.size <= limit.value) {
                "Cannot initialize OccupancySet: initial size (${innerSet.size}) exceeds limit ($limit)"
            }
        }

        companion object {
            /**
             * Creates an [OccupancySet] with the given limit and initial set.
             * Throws [IllegalArgumentException] if the [innerSet] size already exceeds the limit.
             */
            fun create(
                limitProvider: () -> PositiveInt,
                innerSet: MutableSet<Character> = mutableSetOf()
            ): OccupancySet {
                return OccupancySet(limitProvider, innerSet)
            }
        }

        override fun add(element: Character): Boolean {
            if (!innerSet.contains(element)) {
                check(innerSet.size < limitProvider().value) {
                    "Cannot add tenant: Housing has reached its maximum occupancy of ${limitProvider().value}."
                }
            }
            return innerSet.add(element)
        }

        override fun addAll(elements: Collection<Character>): Boolean {
            val newElementsCount = elements.count { !innerSet.contains(it) }
            check(innerSet.size + newElementsCount <= limitProvider().value) {
                "Cannot add all tenants: Adding $newElementsCount characters would exceed the limit of ${limitProvider().value} (Current: ${innerSet.size})."
            }
            return innerSet.addAll(elements)
        }
    }
}
