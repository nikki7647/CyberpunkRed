package engine.processor

import world.GameState
import engine.tool.ToolRegistry

object ToolProcessor {
    /**
     * Dispatches a tool call from the AI to the appropriate engine logic.
     */
    fun process(toolName: String, args: Map<String, Any>, gameState: GameState): String {
        val tool = ToolRegistry.getTool(toolName)
        return tool?.execute(args, gameState) ?: "Error: Unknown tool '$toolName'"
    }
}
