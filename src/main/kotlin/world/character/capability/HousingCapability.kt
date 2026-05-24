package world.character.capability

/**
 * Represents a character's housing association capability.
 *
 * @param tenantOfHousingId Housing ID this character is associated with.
 */
data class HousingCapability(
    var tenantOfHousingId: String
) {
    override fun toString(): String {
        val housingId = tenantOfHousingId.ifBlank { "(none)" }
        return "Housing Capability: tenant_of_housing_id=$housingId"
    }
}
