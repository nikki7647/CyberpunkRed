package world.character.capability

import world.character.Character

data class InventoryCapability(
    override val character: Character,
    val inventory: MutableList<String> = mutableListOf()
) : CharacterCapability(character) {
    override fun toString(): String {
        val renderedInventory = if (inventory.isEmpty()) "(empty)" else inventory.joinToString(", ")
        return "Inventory Capability: inventory=$renderedInventory"
    }
}
