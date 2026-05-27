package world.item.implementable

import utils.NaturalInt

/**
 * A trait for items that can be stacked together in an inventory.
 */
interface Stacked {
    /**
     * The number of items in this stack.
     */
    var stackSize: NaturalInt
}
