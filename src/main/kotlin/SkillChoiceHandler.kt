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

        var selectedID = -1
        while (choices.find { it.id == selectedID } == null) {
            print("\nSelect an approach (1-${choices.size}): ")
            val input = scanner.nextLine()
            selectedID = input.toIntOrNull() ?: -1
            if (choices.find { it.id == selectedID } == null) {
                println("Invalid selection. Please choose one of the available IDs.")
            }
        }

        val choice = choices.first { it.id == selectedID }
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
