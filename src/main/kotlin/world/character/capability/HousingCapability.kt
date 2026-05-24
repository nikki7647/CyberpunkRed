package world.character.capability

import world.item.housing.Housing

/**
 * Represents a character's housing association capability.
 *
 * @param tenantOf Housing this character is associated with.
 */
data class HousingCapability(
    var tenantOf: Housing?
) {
    override fun toString(): String {
        val housingId = tenantOf?.id ?: "(none)"
        return "Housing Capability: tenant_of_housing_id=$housingId"
    }
}
