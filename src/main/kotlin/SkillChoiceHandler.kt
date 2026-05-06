import java.util.Scanner

object SkillChoiceHandler : InterruptionHandler {

    private var choiceRequired = false

    init {
        // Register for the skill choice event
        EventManager.subscribe { event ->
            if (event is GameEvent.SkillChoiceRequired) {
                choiceRequired = true
            }
        }
    }

    override fun hasPendingInterruption(): Boolean {
        return choiceRequired
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!choiceRequired) return null
        val choices = gameState.pendingSkillChoices ?: run {
            choiceRequired = false
            return null
        }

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
            choiceRequired = false
            val msg = "[System] The player provided an input that does not match any of the numbered skill choices. Their input was: '$input'. Please react to this narrative input accordingly."
            println("\n$msg")
            return msg
        }
        val skill = Skill.fromString(choice.skill)
        
        val rollResultStr = if (skill != null) {
            val (total, breakdown) = gameState.player.rollSkill(skill)
            val isSuccess = total >= choice.dv
            val outcome = if (isSuccess) "Success" else "Failure"
            "[System] Player chose '${choice.desc}'. Rolled ${skill.displayName} against DV ${choice.dv}. $breakdown. Outcome: $outcome. Narrate the result."
        } else {
            // Fallback for raw stat
            val stat = Stat.fromString(choice.skill)
            if (stat != null) {
                val (total, breakdown) = gameState.player.rollStat(stat)
                val isSuccess = total >= choice.dv
                val outcome = if (isSuccess) "Success" else "Failure"
                "[System] Player chose '${choice.desc}'. Rolled raw ${stat.name} against DV ${choice.dv}. $breakdown. Outcome: $outcome. Narrate the result."
            } else {
                 "[System Warning] Unknown skill/stat in choice: '${choice.skill}'. Roll aborted."
            }
        }

        println("\n$rollResultStr")
        
        // Cleanup state
        gameState.pendingSkillChoices = null
        choiceRequired = false
        
        return rollResultStr
    }
}
