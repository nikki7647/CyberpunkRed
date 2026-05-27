package engine.tool.character

import engine.tool.GameTool
import engine.tool.ToolCategory

object CharacterToolCategory : ToolCategory {
    override val tools: List<GameTool> = listOf(
        CreateNpcTool,
        UpdateNpcTool,
        UpdatePlayerLocationTool,
        HustleTool,
        ListCharactersTool,
        GetCharacterInfoTool
    )

    override fun getFunctionDeclarations(): List<Map<String, Any>> {
        return tools.map { it.getDeclaration() }
    }
}
