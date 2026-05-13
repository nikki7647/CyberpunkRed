package world.item.implementable

import world.util.NaturalInt

/**
 * A trait for items that can contain other items.
 */
interface Storage {
    /**
     * The total internal volume available for storing other items.
     * For reference, 100 represents the total volume a standard character can comfortably carry.
     */
    var storageCapacity: NaturalInt
}
