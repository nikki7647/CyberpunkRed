package engine.tool.housing

import engine.tool.GameTool
import world.GameState
import world.registry.CharacterRegistry
import world.registry.HousingRegistry

object RemoveHousingTenantTool : GameTool {
    override val name: String = "remove_housing_tenant"
    override val description: String = """
        Removes a non-owner tenant from a housing and synchronizes tenant/housing links.
        Removing owner tenancy without ownership transfer is not allowed.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "housing_id" to mapOf("type" to "string", "description" to "Target housing ID."),
            "character_id" to mapOf("type" to "string", "description" to "Character ID to remove from tenants.")
        ),
        "required" to listOf("housing_id", "character_id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val housingId = args["housing_id"] as? String ?: return "Error: Missing 'housing_id'."
        val characterId = args["character_id"] as? String ?: return "Error: Missing 'character_id'."
        val housing = HousingRegistry.get(housingId) ?: return "Error: No housing found with id '$housingId'."
        val character = CharacterRegistry.get(characterId) ?: return "Error: No character found with id '$characterId'."

        return try {
            if (housing.owner?.id == character.id) {
                return "Error: Cannot remove tenant '$characterId' from housing '$housingId' because they are the current owner. " +
                    "Owners must remain tenants of their owned housing. Transfer or clear ownership with set_housing_owner first."
            }

            val wasTenant = housing.tenants.any { it.id == character.id }
            housing.removeTenant(character)
            if (character.housingCapability?.tenantOf?.id == housing.id) {
                character.housingCapability?.tenantOf = null
            }

            val status = if (wasTenant) "removed" else "already absent"
            "Success: Tenant '$characterId' $status for housing '$housingId'. Updated housing state:\n${housing}"
        } catch (e: Exception) {
            "Error removing tenant '$characterId' from housing '$housingId': ${e.message}"
        }
    }
}

