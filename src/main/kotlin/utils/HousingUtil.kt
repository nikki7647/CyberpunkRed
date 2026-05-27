package utils

import world.character.Character
import world.character.capability.HousingCapability
import world.item.housing.Housing
import world.registry.HousingRegistry

/**
 * Shared tenancy assignment logic used by tools and bootstrap flows.
 */
object HousingUtil {

    /**
     * Assigns [character] as tenant of [housing], moving them from previous tenancy if needed.
     * Enforces the owner-tenancy invariant: if a character owns a housing, they can only tenant their owned housing.
     */
    fun assignTenant(character: Character, housing: Housing) {
        val capability = character.housingCapability ?: HousingCapability(character, null).also {
            character.housingCapability = it
        }

        val ownedHousing = findOwnedHousing(character.id)
        if (ownedHousing != null && ownedHousing.id != housing.id) {
            throw IllegalStateException(
                "Cannot assign tenant '${character.id}' to housing '${housing.id}' because they already own housing '${ownedHousing.id}'. " +
                    "Owners must tenant their own housing and cannot tenant a different housing."
            )
        }

        val currentHousing = capability.tenantOf
        if (currentHousing != null && currentHousing.id != housing.id) {
            currentHousing.removeTenant(character)
            capability.tenantOf = null
        }

        housing.addTenant(character)
        capability.tenantOf = housing
    }

    private fun findOwnedHousing(characterId: String): Housing? {
        return HousingRegistry.all().values.firstOrNull { it.owner?.id == characterId }
    }
}
