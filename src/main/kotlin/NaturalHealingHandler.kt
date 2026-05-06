import java.util.Scanner
import kotlin.math.min

object NaturalHealingHandler : InterruptionHandler {

    private var healingRequired = false

    init {
        // Register for the day rollover event
        EventManager.subscribe { event ->
            if (event is GameEvent.DayRollover) {
                // This will be called before the turn starts
                // Note: We don't have access to gameState here easily without a global reference,
                // but we can assume gameState is passed to handle().
                // Wait, SkillChoiceHandler uses an internal flag.
                // How does it know how many days? 
                // Ah, the TimeManager should probably update the gameState.daysPendingHealing directly
                // OR we can pass it in the event and the handler can store it.
                // But the user said: "then daysPending should be in gameState just like pendingSkillChoices"
                // So I'll modify TimeManager to update GameState as well.
                healingRequired = true
            }
        }
    }

    override fun hasPendingInterruption(): Boolean {
        return healingRequired
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!healingRequired) return null
        
        val days = gameState.daysPendingHealing
        if (days <= 0) {
            healingRequired = false
            return null
        }

        val character = gameState.player
        val body = character.stats.body
        val bonus = character.getNaturalHealingBonus()
        val healPerDay = body + bonus
        
        val result = if (!character.isStabilized) {
            "[System] $days day(s) passed, but you are not Stabilized. No natural healing occurred. Narrate the continuing danger."
        } else if (character.hp >= character.maxHp) {
            "[System] $days day(s) passed. You are already at full health. Narrate the restful time."
        } else {
            val totalHeal = healPerDay * days
            val oldHp = character.hp
            character.hp = min(character.maxHp, character.hp + totalHeal)
            val actualHealed = character.hp - oldHp
            
            "[System] Over $days day(s) of rest, you healed $actualHealed HP. (Rate: $healPerDay HP/day | Body: $body, Bonus: $bonus). Current HP: ${character.hp}/${character.maxHp}. Narrate the recovery."
        }

        // Cleanup
        gameState.daysPendingHealing = 0
        healingRequired = false

        println("\n$result")
        return result
    }
}
