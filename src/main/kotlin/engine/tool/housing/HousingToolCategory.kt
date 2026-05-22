package engine.tool.housing

import engine.tool.GameTool
import engine.tool.ToolCategory

object HousingToolCategory : ToolCategory {
    override val tools: List<GameTool> = listOf(
        GetHousingTemplatesTool,
        GetHousingInfoTool,
        UpdateHousingTool,
        CreateHousingTool
    )

    override fun getFunctionDeclarations(): List<Map<String, Any>> {
        return tools.map { it.getDeclaration() }
    }
}
