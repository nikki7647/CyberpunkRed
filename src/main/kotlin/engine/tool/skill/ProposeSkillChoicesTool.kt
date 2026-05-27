package engine.tool.skill

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.SkillChoice

object ProposeSkillChoicesTool : GameTool {
    override val name = "propose_skill_choices"
    override val description = "Presents the player with multiple different skill approaches to a situation. Suspends narration until the player chooses."

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                "choices" to mapOf(
                    "type" to "array",
                    "items" to mapOf(
                        "type" to "object",
                        "properties" to mapOf(
                            "id" to mapOf("type" to "number"),
                            "skill" to mapOf("type" to "string"),
                            "dv" to mapOf("type" to "number"),
                            "desc" to mapOf("type" to "string", "description" to "Narrative description of this specific approach.")
                        ),
                        "required" to listOf("id", "skill", "dv", "desc")
                    )
                )
            ),
            "required" to listOf("choices")
        )
    }

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val choicesRaw = args["choices"] as? List<Map<String, Any>> ?: return ToolResult.Failure("Missing choices", ToolResultCode.VALIDATION_ERROR)
        val mapper = com.fasterxml.jackson.module.kotlin.jacksonObjectMapper()
        val choices = choicesRaw.map { mapper.convertValue(it, SkillChoice::class.java) }
        
        gameState.pendingSkillChoices = choices
        return ToolResult.Success("Presented skill choices to the player. Waiting for selection.")
    }
}



