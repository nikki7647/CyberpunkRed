package world.character.capability

import world.character.Character

/**
 * Represents economy/inventory capability.
 *
 * @param eddies Current Eurodollar balance.
 * @param inventory Item identifiers currently held.
 */
data class EconomyCapability(
    override val character: Character,
    var eddies: Int = 0,
    val inventory: MutableList<String> = mutableListOf()
) : CharacterCapability(character) {
    override fun toString(): String {
        val renderedInventory = if (inventory.isEmpty()) "(empty)" else inventory.joinToString(", ")
        return "Economy Capability: eddies=$eddies | inventory=$renderedInventory"
    }
}
