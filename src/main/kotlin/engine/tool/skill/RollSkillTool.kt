package engine.tool.skill

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.character.Skill
import utils.DiceRollUtil

object RollSkillTool : GameTool {
    override val name = "roll_skill"
    override val description = "Triggers a standard skill check against a Difficulty Value (DV). Use this when the player attempts a trained task."

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                "skill_name" to mapOf(
                    "type" to "string",
                    "description" to "The exact lowercase name of the skill (e.g., 'persuasion', 'athletics')."
                ),
                "dv" to mapOf(
                    "type" to "number",
                    "description" to "The Target Number to beat (e.g., 13, 15, 17)."
                )
            ),
            "required" to listOf("skill_name", "dv")
        )
    }

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val skillName = args["skill_name"] as? String
            ?: return ToolResult.Failure("Missing skill_name", ToolResultCode.VALIDATION_ERROR)
        val dv = (args["dv"] as? Number)?.toInt()
            ?: return ToolResult.Failure("Missing dv", ToolResultCode.VALIDATION_ERROR)
        
        val skill = Skill.fromString(skillName)
        return if (skill != null) {
            val (total, breakdown) = gameState.player.rollSkill(skill)
            val isSuccess = total >= dv
            val outcome = if (isSuccess) "Success" else "Failure"
            ToolResult.Success("Player rolled ${skill.name} against DV $dv. $breakdown. Outcome: $outcome. Narrate the result.")
        } else {
            val fallbackBase = (5..14).random()
            val (total, breakdown) = DiceRollUtil.roll1d10ForCheck(fallbackBase)
            val isSuccess = total >= dv
            val outcome = if (isSuccess) "Success" else "Failure"
            ToolResult.Success("Player rolled hallucinated skill '$skillName' against DV $dv. FallbackBase($fallbackBase) + $breakdown = $total. Outcome: $outcome. Narrate the result.")
        }
    }
}



