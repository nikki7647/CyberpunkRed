package world.character.capability

/**
 * Represents economy/inventory capability.
 *
 * @param eddies Current Eurodollar balance.
 * @param inventory Item identifiers currently held.
 */
data class EconomyCapability(
    var eddies: Int = 0,
    val inventory: MutableList<String> = mutableListOf()
) {
    override fun toString(): String {
        val renderedInventory = if (inventory.isEmpty()) "(empty)" else inventory.joinToString(", ")
        return "Economy Capability: eddies=$eddies | inventory=$renderedInventory"
    }
}
