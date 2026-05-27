package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.registry.HousingRegistry

object ClearHousingTenantsTool : GameTool {
    override val name: String = "clear_housing_tenants"
    override val description: String = """
        Removes all non-owner tenants from a housing and synchronizes tenant/housing links.
        Owner tenancy is always preserved.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "housing_id" to mapOf("type" to "string", "description" to "Target housing ID.")
        ),
        "required" to listOf("housing_id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val housingId = args["housing_id"] as? String ?: return ToolResult.Failure("Missing 'housing_id'.", ToolResultCode.VALIDATION_ERROR)
        val housing = HousingRegistry.get(housingId) ?: return ToolResult.Failure("No housing found with id '$housingId'.", ToolResultCode.NOT_FOUND)

        return try {
            val ownerId = housing.owner?.id
            val tenantsBefore = housing.tenants.toList()
            val removedIds = mutableListOf<String>()

            tenantsBefore.forEach { tenant ->
                if (tenant.id == ownerId) return@forEach
                housing.removeTenant(tenant)
                if (tenant.housingCapability?.tenantOf?.id == housing.id) {
                    tenant.housingCapability?.tenantOf = null
                }
                removedIds.add(tenant.id)
            }

            housing.owner?.let { owner ->
                if (housing.tenants.none { it.id == owner.id }) {
                    housing.addTenant(owner)
                }
                if (owner.housingCapability?.tenantOf?.id != housing.id) {
                    owner.housingCapability?.tenantOf = housing
                }
            }

            val removedLabel = if (removedIds.isEmpty()) "(none)" else removedIds.joinToString(", ")
            ToolResult.Success("Cleared non-owner tenants for housing '$housingId'. Removed tenant IDs: $removedLabel. Updated housing state:\n${housing}")
        } catch (e: Exception) {
            ToolResult.Failure("Error clearing tenants for housing '$housingId': ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }
}



