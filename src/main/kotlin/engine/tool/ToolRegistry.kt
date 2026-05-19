package engine.tool

object ToolRegistry {
    // Future tool categories (like HousingTools) can be added to this list
    private val categories: List<ToolCategory> = listOf(
        SkillTools
    )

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
}
