package engine.tool.character

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.registry.CharacterRegistry

object GetCharacterInfoTool : GameTool {
    override val name = "get_character_info"
    override val description = "Returns the full current state of a character object by its world ID, " +
        "including identity, status, location, and mechanical fields. " +
        "Call this before making character-specific mechanical decisions."

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "id" to mapOf(
                "type" to "string",
                "description" to "The unique world ID of the character (e.g., 'npc_watson_fixer_mara_01')."
            )
        ),
        "required" to listOf("id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val id = args["id"] as? String
            ?: return ToolResult.Failure("Missing 'id'.", ToolResultCode.VALIDATION_ERROR)
        val character = CharacterRegistry.get(id)
            ?: return ToolResult.Failure("No character found with id '$id'.", ToolResultCode.NOT_FOUND)
        return ToolResult.Success(character.toString())
    }
}



