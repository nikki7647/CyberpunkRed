package engine.handler

import world.GameState
import world.character.Skill
import world.character.Stat
import java.util.Scanner

object SkillChoiceHandler : InterruptionHandler {

    override fun hasPendingInterruption(gameState: GameState): Boolean {
        return gameState.pendingSkillChoices != null
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!hasPendingInterruption(gameState)) return null
        val choices = gameState.pendingSkillChoices!!

        println("\n==================================================")
        println("           CHOOSE YOUR APPROACH")
        println("==================================================")
        
        for (choice in choices) {
            println("${choice.id}. ${choice.desc} — ${choice.skill} (DV ${choice.dv})")
        }

        print("\nSelect an approach (1-${choices.size}): ")
        val input = scanner.nextLine()
        
        // Sanitize: keep only letters and digits (supports non-English languages)
        val sanitized = input.filter { it.isLetterOrDigit() }
        val selectedID = sanitized.toIntOrNull() ?: -1
        
        val choice = choices.find { it.id == selectedID }
        if (choice == null) {
            // Cleanup state
            gameState.pendingSkillChoices = null
            val msg = "[System] The player provided an input that does not match any of the " +
                    "numbered skill choices. Their input was: '$input'. Please react to " +
                    "this narrative input accordingly."
            println("\n$msg")
            return msg
        }
        val skill = Skill.fromString(choice.skill)
        
        val rollResultStr = if (skill != null) {
            val (total, breakdown) = gameState.player.rollSkill(skill)
            val isSuccess = total >= choice.dv
            val outcome = if (isSuccess) "Success" else "Failure"
            "[System] Player chose '${choice.desc}'. Rolled ${skill.name} against " +
                    "DV ${choice.dv}. $breakdown. Outcome: $outcome. Narrate the result."
        } else {
            // Fallback for raw stat
            val stat = Stat.fromString(choice.skill)
            if (stat != null) {
                val (total, breakdown) = gameState.player.rollStat(stat)
                val isSuccess = total >= choice.dv
                val outcome = if (isSuccess) "Success" else "Failure"
                "[System] Player chose '${choice.desc}'. Rolled raw ${stat.name} " +
                        "against DV ${choice.dv}. $breakdown. Outcome: $outcome. " +
                        "Narrate the result."
            } else {
                 "[System Warning] Unknown skill/stat in choice: '${choice.skill}'. " +
                         "Roll aborted."
            }
        }

        println("\n$rollResultStr")
        
        // Cleanup state
        gameState.pendingSkillChoices = null
        
        return rollResultStr
    }
}
