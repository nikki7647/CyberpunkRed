package world.character.capability

import world.character.Character
import world.item.housing.Housing

/**
 * Represents a character's housing association capability.
 *
 * @param tenantOf Housing this character is associated with.
 */
data class HousingCapability(
    override val character: Character,
    var tenantOf: Housing?
) : CharacterCapability(character) {
    override fun toString(): String {
        val currentHousing = tenantOf
        val housingId = currentHousing?.id ?: "(none)"
        val ownerStatus = when {
            currentHousing == null -> "Homeless"
            currentHousing.owner?.id == character.id -> "Is owner"
            else -> "Not owner"
        }
        return "Housing Capability: lives_in_housing_id=$housingId | $ownerStatus"
    }
}
