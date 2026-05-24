package world.character.capability

/**
 * Represents equipped armor capability.
 *
 * @param equippedArmor Equipped armor ID, or null when none equipped.
 */
data class ArmorCapability(
    var equippedArmor: String? = null
) {
    override fun toString(): String {
        return "Armor Capability: equipped_armor=${equippedArmor ?: "(none)"}"
    }
}
