package engine.tool.skill

import engine.tool.GameTool
import engine.tool.ToolCategory

object SkillToolCategory : ToolCategory {
    override val tools: List<GameTool> = listOf(
        RollSkillTool,
        RollStatTool,
        ContestedRollTool,
        ProposeSkillChoicesTool
    )

    override fun getFunctionDeclarations(): List<Map<String, Any>> {
        return tools.map { it.getDeclaration() }
    }
}
