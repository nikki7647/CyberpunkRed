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
        val housingId = tenantOf?.id ?: "(none)"
        val ownedHousingId = if (tenantOf?.owner?.id == character.id) housingId else "(not owner)"
        return "Housing Capability: tenant_of_housing_id=$housingId | owned_housing_id=$ownedHousingId"
    }
}
