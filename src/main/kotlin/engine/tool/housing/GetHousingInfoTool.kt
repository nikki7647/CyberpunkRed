package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.registry.HousingRegistry

object GetHousingInfoTool : GameTool {
    override val name = "get_housing_info"
    override val description = "Returns the full current state of a housing object by its world ID, " +
        "including ownership, tenants, monthly cost, security, improvements, and available slots. " +
        "Call this before making any update to a housing object to get accurate current values."

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "id" to mapOf(
                "type" to "string",
                "description" to "The unique world ID of the housing (e.g., 'rusty_container_01')."
            )
        ),
        "required" to listOf("id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val id = args["id"] as? String ?: return ToolResult.Failure("Missing 'id'.", ToolResultCode.VALIDATION_ERROR)
        val housing = HousingRegistry.get(id) ?: return ToolResult.Failure("No housing found with id '$id'.", ToolResultCode.NOT_FOUND)
        return ToolResult.Success(housing.toString())
    }
}



