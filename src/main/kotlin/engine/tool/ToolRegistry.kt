package engine.tool

import engine.tool.skill.SkillToolCategory

object ToolRegistry {
    // Future tool categories (like HousingTools) can be added to this list
    private val categories: List<ToolCategory> = listOf(
        SkillToolCategory
    )

    private val toolsByName: Map<String, GameTool> = categories
        .flatMap { it.tools }
        .associateBy { it.name }

    /**
     * Returns the list of tool definitions for the Gemini API.
     * These follow the Google Gemini Function Calling schema.
     */
    fun getToolDefinitions(): List<Map<String, Any>> {
        val allDeclarations = categories.flatMap { it.getFunctionDeclarations() }
        return listOf(
            mapOf("functionDeclarations" to allDeclarations)
        )
    }

    /**
     * Retrieves a tool by its registered name.
     */
    fun getTool(name: String): GameTool? = toolsByName[name]
}
