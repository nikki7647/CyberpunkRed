package engine.processor

import engine.tool.ToolResultCode

import world.GameState
import engine.tool.ToolRegistry
import engine.tool.ToolResult

object ToolProcessor {
    /**
     * Dispatches a tool call from the AI to the appropriate engine logic.
     */
    fun process(toolName: String, args: Map<String, Any>, gameState: GameState): ToolResult {
        val tool = ToolRegistry.getTool(toolName)
        return tool?.execute(args, gameState) ?: ToolResult.Failure(
            userMessage = "Unknown tool '$toolName'.",
            code = ToolResultCode.UNKNOWN_TOOL,
            retryable = false,
            details = mapOf("tool_name" to toolName)
        )
    }
}



