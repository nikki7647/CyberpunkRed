package engine.tool

import world.GameState

/**
 * Encapsulates both the Gemini API schema definition and the mechanical execution
 * logic for a specific tool available to the AI.
 */
interface GameTool {
    val name: String
    val description: String

    /**
     * Defines the "parameters" object for the Gemini function declaration.
     * This describes the schema of arguments the AI should provide.
     */
    fun getParametersSchema(): Map<String, Any>

    /**
     * Generates the full Gemini function declaration map.
     */
    fun getDeclaration(): Map<String, Any> {
        return mapOf(
            "name" to name,
            "description" to description,
            "parameters" to getParametersSchema()
        )
    }

    /**
     * Executes the mechanical logic of this tool.
     * @param args The JSON arguments provided by the AI.
     * @param gameState The current state of the game.
     * @return Structured success/failure result to be fed back to the AI.
     */
    fun execute(args: Map<String, Any>, gameState: GameState): ToolResult
}
