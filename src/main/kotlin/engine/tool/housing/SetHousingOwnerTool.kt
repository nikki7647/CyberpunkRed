package engine.tool.housing

import engine.tool.GameTool
import world.GameState
import world.character.capability.HousingCapability
import world.registry.CharacterRegistry
import world.registry.HousingRegistry

object SetHousingOwnerTool : GameTool {
    override val name: String = "set_housing_owner"
    override val description: String = """
        Sets, transfers, or clears ownership of a housing object and synchronizes tenant/housing links.
        Requires housing_id. If new_owner_character_id is omitted/null/blank, the housing becomes unowned.
        Optional stale-write guard: expected_current_owner_id must match the current owner (or be blank/null for unowned).
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "housing_id" to mapOf(
                "type" to "string",
                "description" to "Target housing ID whose ownership should be changed."
            ),
            "new_owner_character_id" to mapOf(
                "type" to "string",
                "description" to "Character ID of the new owner. Omit or pass null/blank to set housing as unowned."
            ),
            "expected_current_owner_id" to mapOf(
                "type" to "string",
                "description" to "Optional stale-write guard. If provided, this must match the current owner ID. " +
                    "Pass null/blank to assert the housing is currently unowned."
            )
        ),
        "required" to listOf("housing_id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val housingId = args["housing_id"] as? String ?: return "Error: Missing 'housing_id'."
        val housing = HousingRegistry.get(housingId)
            ?: return "Error: No housing found with id '$housingId'."
        val requestedOwnerId = (args["new_owner_character_id"] as? String)?.trim()?.ifBlank { null }
        val hasExpectedOwnerArg = args.containsKey("expected_current_owner_id")
        val expectedOwnerId = (args["expected_current_owner_id"] as? String)?.trim()?.ifBlank { null }
        val newOwner = requestedOwnerId?.let { ownerId ->
            CharacterRegistry.get(ownerId)
                ?: return "Error: No character found with id '$ownerId'."
        }

        return try {
            val oldOwner = housing.owner
            if (hasExpectedOwnerArg) {
                val actualOwnerId = oldOwner?.id
                if (actualOwnerId != expectedOwnerId) {
                    val expectedLabel = expectedOwnerId ?: "(none)"
                    val actualLabel = actualOwnerId ?: "(none)"
                    return "Error: Stale ownership state for housing '$housingId'. " +
                        "Expected current owner '$expectedLabel', but actual is '$actualLabel'. " +
                        "Re-run get_housing_info and retry."
                }
            }

            oldOwner?.let { owner ->
                housing.removeTenant(owner)
                val ownerHousing = owner.housingCapability?.tenantOf
                if (ownerHousing?.id == housing.id) {
                    owner.housingCapability?.tenantOf = null
                }
            }

            if (newOwner == null) {
                housing.owner = null
                val oldOwnerId = oldOwner?.id ?: "(none)"
                return "Success: Housing '$housingId' is now unowned. Previous owner: $oldOwnerId. Updated housing state:\n${housing}"
            }

            val housingCapability = newOwner.housingCapability ?: HousingCapability(newOwner, null).also {
                newOwner.housingCapability = it
            }
            val previousHousing = housingCapability.tenantOf

            if (previousHousing != null && previousHousing.id != housing.id) {
                previousHousing.removeTenant(newOwner)
                if (previousHousing.owner?.id == newOwner.id) {
                    previousHousing.owner = null
                }
            }

            housing.addTenant(newOwner)
            housing.owner = newOwner
            housingCapability.tenantOf = housing

            val previousOwnerId = oldOwner?.id ?: "(none)"
            val previousHousingId = previousHousing?.id ?: "(none)"

            "Success: Housing '$housingId' owner set to '${newOwner.id}'. " +
                "Previous owner: $previousOwnerId. " +
                "New owner's previous housing: $previousHousingId. " +
                "Updated housing state:\n${housing}"
        } catch (e: Exception) {
            "Error setting housing owner for '$housingId': ${e.message}"
        }
    }
}
