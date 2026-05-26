package engine.tool.economy

import engine.tool.GameTool
import engine.tool.ToolCategory

object EconomyToolCategory : ToolCategory {
    override val tools: List<GameTool> = listOf(
        AdjustPlayerEddiesTool
    )

    override fun getFunctionDeclarations(): List<Map<String, Any>> {
        return tools.map { it.getDeclaration() }
    }
}
