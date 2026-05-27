package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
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

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val housingId = args["housing_id"] as? String ?: return ToolResult.Failure("Missing 'housing_id'.", ToolResultCode.VALIDATION_ERROR)
        val characterId = args["character_id"] as? String ?: return ToolResult.Failure("Missing 'character_id'.", ToolResultCode.VALIDATION_ERROR)
        val housing = HousingRegistry.get(housingId) ?: return ToolResult.Failure("No housing found with id '$housingId'.", ToolResultCode.NOT_FOUND)
        val character = CharacterRegistry.get(characterId) ?: return ToolResult.Failure("No character found with id '$characterId'.", ToolResultCode.NOT_FOUND)

        return try {
            if (housing.owner?.id == character.id) {
                return ToolResult.Failure(
                    "Cannot remove tenant '$characterId' from housing '$housingId' because they are the current owner. " +
                        "Owners must remain tenants of their owned housing. Transfer or clear ownership with set_housing_owner first.",
                    ToolResultCode.CONFLICT
                )
            }

            val wasTenant = housing.tenants.any { it.id == character.id }
            housing.removeTenant(character)
            if (character.housingCapability?.tenantOf?.id == housing.id) {
                character.housingCapability?.tenantOf = null
            }

            val status = if (wasTenant) "removed" else "already absent"
            ToolResult.Success("Tenant '$characterId' $status for housing '$housingId'. Updated housing state:\n${housing}")
        } catch (e: Exception) {
            ToolResult.Failure("Error removing tenant '$characterId' from housing '$housingId': ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }
}



