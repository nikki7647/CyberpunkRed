package world.character.capability

import world.character.Character

/**
 * Represents equipped armor capability.
 *
 * @param equippedArmor Equipped armor ID, or null when none equipped.
 */
data class ArmorCapability(
    override val character: Character,
    var equippedArmor: String? = null
) : CharacterCapability(character) {
    override fun toString(): String {
        return "Armor Capability: equipped_armor=${equippedArmor ?: "(none)"}"
    }
}
