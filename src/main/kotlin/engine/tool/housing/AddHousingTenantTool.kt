package engine.tool.housing

import engine.tool.GameTool
import world.GameState
import world.character.capability.HousingCapability
import world.item.housing.Housing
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

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val housingId = args["housing_id"] as? String ?: return "Error: Missing 'housing_id'."
        val characterId = args["character_id"] as? String ?: return "Error: Missing 'character_id'."
        val housing = HousingRegistry.get(housingId) ?: return "Error: No housing found with id '$housingId'."
        val character = CharacterRegistry.get(characterId) ?: return "Error: No character found with id '$characterId'."

        val hasExpectedArg = args.containsKey("expected_current_housing_id")
        val expectedCurrentHousingId = (args["expected_current_housing_id"] as? String)?.trim()?.ifBlank { null }

        return try {
            val capability = character.housingCapability ?: HousingCapability(character, null).also {
                character.housingCapability = it
            }

            val ownedHousing = findOwnedHousing(characterId)
            if (ownedHousing != null && ownedHousing.id != housing.id) {
                return "Error: Cannot add tenant '$characterId' to housing '$housingId' because they already own housing '${ownedHousing.id}'. " +
                    "Owners must tenant their own housing and cannot tenant a different housing."
            }

            val currentHousing = capability.tenantOf
            if (hasExpectedArg) {
                val actualCurrentHousingId = currentHousing?.id
                if (actualCurrentHousingId != expectedCurrentHousingId) {
                    val expectedLabel = expectedCurrentHousingId ?: "(none)"
                    val actualLabel = actualCurrentHousingId ?: "(none)"
                    return "Error: Stale tenancy state for character '$characterId'. " +
                        "Expected current housing '$expectedLabel', but actual is '$actualLabel'. " +
                        "Re-run get_character_info/get_housing_info and retry."
                }
            }

            if (currentHousing != null && currentHousing.id != housing.id) {
                currentHousing.removeTenant(character)
                capability.tenantOf = null
            }

            housing.addTenant(character)
            capability.tenantOf = housing

            val previousHousingId = currentHousing?.id ?: "(none)"
            "Success: Character '$characterId' is now a tenant of housing '$housingId'. " +
                "Previous tenant housing: $previousHousingId. Updated housing state:\n${housing}"
        } catch (e: Exception) {
            "Error adding tenant '$characterId' to housing '$housingId': ${e.message}"
        }
    }

    private fun findOwnedHousing(characterId: String): Housing? {
        return HousingRegistry.all().values.firstOrNull { it.owner?.id == characterId }
    }
}

