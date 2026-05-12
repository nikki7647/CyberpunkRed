package engine.handler

import world.GameState
import world.character.Stat
import java.util.Scanner
import kotlin.math.min

object NaturalHealingHandler : InterruptionHandler {

    override fun hasPendingInterruption(gameState: GameState): Boolean {
        return gameState.daysPendingHealing > 0
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!hasPendingInterruption(gameState)) return null
        
        val days = gameState.daysPendingHealing
        if (days <= 0) {
            return null
        }

        val character = gameState.player
        val body = character.stats.getStatLevel(Stat.BODY)
        val bonus = character.getNaturalHealingBonus()
        val healPerDay = body + bonus
        
        val result = if (!character.isStabilized) {
            "[System] $days day(s) passed, but you are not Stabilized. " +
                    "No natural healing occurred. Narrate the continuing danger."
        } else if (character.hp >= character.maxHp) {
            "[System] $days day(s) passed. You are already at full health. " +
                    "Narrate the restful time."
        } else {
            val totalHeal = healPerDay * days
            val oldHp = character.hp
            character.hp = min(character.maxHp, character.hp + totalHeal)
            val actualHealed = character.hp - oldHp
            
            "[System] Over $days day(s) of rest, you healed $actualHealed HP. " +
                    "(Rate: $healPerDay HP/day | Body: $body, Bonus: $bonus). " +
                    "Current HP: ${character.hp}/${character.maxHp}. Narrate the recovery."
        }

        // Cleanup
        gameState.daysPendingHealing = 0

        println("\n$result")
        return result
    }
}
