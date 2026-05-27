package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.item.housing.HousingFactory
import world.registry.HousingRegistry

object CreateHousingTool : GameTool {
    override val name = "create_housing"
    override val description = """
        Creates a Housing object and registers it in the world housing registry.
        This tool ONLY instantiates the property — it does NOT transfer ownership, deduct Eddies,
        or add anything to the player's inventory. Use a separate ownership tool for that.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                // Required narrative fields
                "id"       to mapOf("type" to "string",  "description" to "Unique world ID, e.g., 'rusty_container_01'"),
                "category" to mapOf("type" to "string",  "description" to "Template category, e.g., 'CargoContainer'"),
                "name"     to mapOf("type" to "string",  "description" to "Narrative name, e.g., 'The Stack-Nest'"),
                "flavor"   to mapOf("type" to "string",  "description" to "Sensory description of the property"),
                "descriptors" to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Aesthetic or environmental tags"
                ),
                "location"  to mapOf("type" to "string",  "description" to "Location in Night City"),
                "is_rented" to mapOf("type" to "boolean", "description" to "True if the property is a rental; false if purchasable outright"),
                "is_corp_owned"           to mapOf("type" to "boolean", "description" to "True if this property is corp-sponsored; false otherwise."),

                // Optional constructor overrides (1:1 with Housing fields)
                "value"                       to mapOf("type" to "integer", "description" to "Optional: override purchase price in Eurobucks"),
                "size"                        to mapOf("type" to "integer", "description" to "Optional: override physical size"),
                "monthly_rent_or_maintenance" to mapOf("type" to "integer", "description" to "Optional: override monthly rent or maintenance cost"),
                "max_occupancy"               to mapOf("type" to "integer", "description" to "Optional: override max occupancy"),
                "base_security_dv"            to mapOf("type" to "integer", "description" to "Optional: override security DV"),
                "additional_mechanics"        to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: custom mechanic/rule strings"
                ),

                // Optional corporate configuration
                "monthly_cost_corp_owned" to mapOf("type" to "integer", "description" to "Optional: monthly cost under the corporate contract"),
                "contract_conditions"     to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: narrative obligations/conditions of the corporate contract"
                )
            ),
            "required" to listOf("id", "category", "name", "flavor", "descriptors", "location", "is_rented", "is_corp_owned")
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val id       = args["id"]        as? String  ?: return ToolResult.Failure("Missing 'id'.", ToolResultCode.VALIDATION_ERROR)
        val category = args["category"]  as? String  ?: return ToolResult.Failure("Missing 'category'.", ToolResultCode.VALIDATION_ERROR)
        val name     = args["name"]      as? String  ?: return ToolResult.Failure("Missing 'name'.", ToolResultCode.VALIDATION_ERROR)
        val flavor   = args["flavor"]    as? String  ?: return ToolResult.Failure("Missing 'flavor'.", ToolResultCode.VALIDATION_ERROR)
        val location = args["location"]  as? String  ?: return ToolResult.Failure("Missing 'location'.", ToolResultCode.VALIDATION_ERROR)
        val isRented = args["is_rented"] as? Boolean ?: return ToolResult.Failure("Missing 'is_rented'.", ToolResultCode.VALIDATION_ERROR)
        val descriptors = args["descriptors"] as? List<String> ?: listOf()

        // Optional constructor overrides
        val valueOverride     = (args["value"] as? Number)?.toInt()
        val sizeOverride      = (args["size"] as? Number)?.toInt()
        val rentOverride      = (args["monthly_rent_or_maintenance"] as? Number)?.toInt()
        val occupancyOverride = (args["max_occupancy"] as? Number)?.toInt()
        val securityOverride  = (args["base_security_dv"] as? Number)?.toInt()
        val additionalMechanics = args["additional_mechanics"] as? List<String> ?: listOf()

        // Optional corporate configuration
        val isCorpOwned        = args["is_corp_owned"] as? Boolean ?: return ToolResult.Failure("Missing 'is_corp_owned'.", ToolResultCode.VALIDATION_ERROR)
        val corpCostOverride   = (args["monthly_cost_corp_owned"] as? Number)?.toInt()
        val contractConditions = args["contract_conditions"] as? List<String> ?: listOf()

        // Prevent duplicate IDs in the world registry
        if (HousingRegistry.contains(id)) {
            return ToolResult.Failure("A housing with ID '$id' already exists in the world registry.", ToolResultCode.CONFLICT)
        }

        return try {
            val housing = HousingFactory.createInstance(
                category                 = category,
                id                       = id,
                name                     = name,
                flavor                   = flavor,
                descriptors              = descriptors,
                location                 = location,
                isRented                 = isRented,
                value                    = valueOverride,
                size                     = sizeOverride,
                monthlyRentOrMaintenance = rentOverride,
                maxOccupancy             = occupancyOverride,
                baseSecurityDV           = securityOverride,
                additionalMechanics      = additionalMechanics,
                isCorpOwned              = isCorpOwned,
                monthlyCostCorpOwned     = corpCostOverride,
                contractConditions       = contractConditions
            )

            // Register the new housing object in the global world registry
            HousingRegistry.register(housing)

            val corpFlag = if (isCorpOwned) " [Corporate-Owned]" else ""
            ToolResult.Success(
                "Housing '$name' ($category)$corpFlag has been created and registered in the world registry with ID '$id'. " +
                    "Value: ${housing.value.value}eb, Rent: ${housing.monthlyRentOrMaintenance.value}eb/month, " +
                    "Security DV: ${housing.baseSecurityDV}, Occupancy: ${housing.maxOccupancy.value}. " +
                    "No ownership has been assigned. Use a dedicated ownership tool to transfer this property to a character."
            )
        } catch (e: Exception) {
            ToolResult.Failure("Error creating housing: ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }
}



