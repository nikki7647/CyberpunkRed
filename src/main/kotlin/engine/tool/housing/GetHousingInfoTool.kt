package engine.tool.housing

import engine.tool.GameTool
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

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val id = args["id"] as? String ?: return "Error: Missing 'id'."
        val housing = HousingRegistry.get(id) ?: return "Error: No housing found with id '$id'."
        return HousingInfoFormatter.format(housing).text
    }
}
