package engine.tool.skill

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.character.Skill
import utils.DiceRollUtil

object ContestedRollTool : GameTool {
    override val name = "contested_roll"
    override val description = "Triggers a roll where the player's skill is contested by an NPC's skill."

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                "player_skill" to mapOf(
                    "type" to "string",
                    "description" to "The skill the player is using."
                ),
                "npc_skill" to mapOf(
                    "type" to "string",
                    "description" to "The skill the NPC is using to counter."
                ),
                "npc_base" to mapOf(
                    "type" to "number",
                    "description" to "The NPC's base modifier (Stat + Skill) for this check."
                )
            ),
            "required" to listOf("player_skill", "npc_skill", "npc_base")
        )
    }

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val pSkill = args["player_skill"] as? String ?: return ToolResult.Failure("Missing player_skill", ToolResultCode.VALIDATION_ERROR)
        val nSkill = args["npc_skill"] as? String ?: return ToolResult.Failure("Missing npc_skill", ToolResultCode.VALIDATION_ERROR)
        val nBase = (args["npc_base"] as? Number)?.toInt() ?: return ToolResult.Failure("Missing npc_base", ToolResultCode.VALIDATION_ERROR)
        
        val skill = Skill.fromString(pSkill)
        return if (skill != null) {
            val (playerTotal, playerBreakdown) = gameState.player.rollSkill(skill)
            val (npcTotal, npcDiceBreakdown) = DiceRollUtil.roll1d10ForCheck(nBase)
            val winner = if (playerTotal > npcTotal) "Player" else "NPC"
            val npcBreakdown = "NPC $nSkill Base($nBase) + $npcDiceBreakdown = $npcTotal"
            ToolResult.Success("Contested Roll: Player ($pSkill) rolled $playerTotal ($playerBreakdown) vs. NPC ($nSkill) rolled $npcTotal ($npcBreakdown). Winner: $winner. (Defender wins ties). Narrate the outcome.")
        } else {
            ToolResult.Failure("Unknown skill '$pSkill'", ToolResultCode.VALIDATION_ERROR)
        }
    }
}



