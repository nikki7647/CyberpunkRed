package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.item.housing.HousingFactory

object GetHousingTemplatesTool : GameTool {
    override val name = "get_housing_templates"
    override val description = "Retrieves all registered housing templates with their baseline mechanical profiles and restrictions."

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to emptyMap<String, Any>()
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        return try {
            val metadata = HousingFactory.getTemplatesMetadata()
            ToolResult.Success("Available Housing Templates:\n" + metadata.joinToString("\n") { map ->
                "- ${map["category"]}: Price=${map["purchasePrice"]}eb, Size=${map["size"]}, " +
                "Rent=${map["monthlyRentOrMaintenance"]}eb, Occupancy=${map["maxOccupancy"]}, " +
                "SecurityDV=${map["baseSecurityDV"]}, MaxImprovements=${map["maxImprovements"]}, " +
                "Allowed=${map["allowedImprovements"]}"
            })
        } catch (e: Exception) {
            ToolResult.Failure("Error querying templates: ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }
}



