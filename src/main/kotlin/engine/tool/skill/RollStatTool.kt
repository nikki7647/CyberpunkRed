package engine.tool.skill

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.character.Stat

object RollStatTool : GameTool {
    override val name = "roll_stat"
    override val description = "Triggers a raw stat check against a DV. Use this only when no specific skill applies."

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                "stat_name" to mapOf(
                    "type" to "string",
                    "description" to "The name of the stat (INT, REF, DEX, TECH, COOL, WILL, MOVE, BODY, EMP)."
                ),
                "dv" to mapOf(
                    "type" to "number",
                    "description" to "The Target Number to beat."
                )
            ),
            "required" to listOf("stat_name", "dv")
        )
    }

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val statName = args["stat_name"] as? String ?: return ToolResult.Failure("Missing stat_name", ToolResultCode.VALIDATION_ERROR)
        val dv = (args["dv"] as? Number)?.toInt() ?: return ToolResult.Failure("Missing dv", ToolResultCode.VALIDATION_ERROR)
        
        val stat = Stat.fromString(statName)
        return if (stat != null) {
            val (total, breakdown) = gameState.player.rollStat(stat)
            val isSuccess = total >= dv
            val outcome = if (isSuccess) "Success" else "Failure"
            ToolResult.Success("Player rolled raw ${stat.name} against DV $dv. $breakdown. Outcome: $outcome. Narrate the result.")
        } else {
            ToolResult.Failure("Unknown stat '$statName'", ToolResultCode.VALIDATION_ERROR)
        }
    }
}



