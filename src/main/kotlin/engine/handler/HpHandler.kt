package engine.handler

import world.GameState
import engine.GeminiClient
import engine.core.SystemMessageUtil
import java.util.Scanner

object HpHandler : InterruptionHandler {

    override fun hasPendingInterruption(gameState: GameState): Boolean {
        return gameState.player.hp <= 0
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!hasPendingInterruption(gameState)) return null

        val demisePrompt = "The player's HP has reached zero. They have died in " +
                "Night City. Narrate their final moments in a gritty, cinematic way. " +
                "This is a permanent Game Over."
        
        println("\n[System] flatlined. FLATLINED. FLATLINED...")
        val response = GeminiClient.sendSystemFollowUp(
            SystemMessageUtil.ensureSystemPrefix(demisePrompt),
            gameState
        ).text
        
        println("\n[DM]: $response")
        println("\n==================================================")
        println("                    GAME OVER                     ")
        println("==================================================")
        
        System.exit(0)
        
        return null // Will not reach this
    }
}
