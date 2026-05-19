package engine.tool

/**
 * Represents a logical grouping of tool definitions for the Gemini API.
 */
interface ToolCategory {
    /** Returns a list of the tool objects within this category. */
    val tools: List<GameTool>

    /** Returns a list of Gemini function declaration maps for this category. */
    fun getFunctionDeclarations(): List<Map<String, Any>>
}
