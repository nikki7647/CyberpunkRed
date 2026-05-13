package world.item.implementable

import world.util.NaturalInt

/**
 * A trait for items that can be stacked together in an inventory.
 */
interface Stacked {
    /**
     * The number of items in this stack.
     */
    var stackSize: NaturalInt
}
