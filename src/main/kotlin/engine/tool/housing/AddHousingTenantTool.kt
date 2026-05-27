package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import utils.HousingUtil
import world.registry.CharacterRegistry
import world.registry.HousingRegistry

object AddHousingTenantTool : GameTool {
    override val name: String = "add_housing_tenant"
    override val description: String = """
        Adds or moves a character tenancy to a housing and synchronizes tenant/housing links.
        Owners can only be tenants of their own housing.
        Optional stale-write guard: expected_current_housing_id must match the character's current tenancy.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "housing_id" to mapOf("type" to "string", "description" to "Target housing ID."),
            "character_id" to mapOf("type" to "string", "description" to "Character ID to add as tenant."),
            "expected_current_housing_id" to mapOf(
                "type" to "string",
                "description" to "Optional stale-write guard. If provided, must match the character's current tenant housing ID. Pass null/blank to assert currently not tenanting any housing."
            )
        ),
        "required" to listOf("housing_id", "character_id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val housingId = args["housing_id"] as? String ?: return ToolResult.Failure("Missing 'housing_id'.", ToolResultCode.VALIDATION_ERROR)
        val characterId = args["character_id"] as? String ?: return ToolResult.Failure("Missing 'character_id'.", ToolResultCode.VALIDATION_ERROR)
        val housing = HousingRegistry.get(housingId) ?: return ToolResult.Failure("No housing found with id '$housingId'.", ToolResultCode.NOT_FOUND)
        val character = CharacterRegistry.get(characterId) ?: return ToolResult.Failure("No character found with id '$characterId'.", ToolResultCode.NOT_FOUND)

        val hasExpectedArg = args.containsKey("expected_current_housing_id")
        val expectedCurrentHousingId = (args["expected_current_housing_id"] as? String)?.trim()?.ifBlank { null }

        return try {
            val currentHousing = character.housingCapability?.tenantOf
            if (hasExpectedArg) {
                val actualCurrentHousingId = currentHousing?.id
                if (actualCurrentHousingId != expectedCurrentHousingId) {
                    val expectedLabel = expectedCurrentHousingId ?: "(none)"
                    val actualLabel = actualCurrentHousingId ?: "(none)"
                    return ToolResult.Failure(
                        "Stale tenancy state for character '$characterId'. " +
                            "Expected current housing '$expectedLabel', but actual is '$actualLabel'. " +
                            "Re-run get_character_info/get_housing_info and retry.",
                        code = ToolResultCode.STALE_STATE,
                        retryable = true
                    )
                }
            }

            HousingUtil.assignTenant(character, housing)

            val previousHousingId = currentHousing?.id ?: "(none)"
            ToolResult.Success(
                "Character '$characterId' is now a tenant of housing '$housingId'. " +
                    "Previous tenant housing: $previousHousingId. Updated housing state:\n${housing}"
            )
        } catch (e: Exception) {
            ToolResult.Failure("Error adding tenant '$characterId' to housing '$housingId': ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }

}



