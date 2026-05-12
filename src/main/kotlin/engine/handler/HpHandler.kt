package engine.handler

import world.GameState
import engine.GeminiClient
import java.util.Scanner

object HpHandler : InterruptionHandler {

    override fun hasPendingInterruption(gameState: GameState): Boolean {
        return gameState.player.hp <= 0
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!hasPendingInterruption(gameState)) return null

        val demisePrompt = "[System] The player's HP has reached zero. They have died in " +
                "Night City. Narrate their final moments in a gritty, cinematic way. " +
                "This is a permanent Game Over."
        
        println("\n[System] flatlined. FLATLINED. FLATLINED...")
        val response = GeminiClient.sendPrompt(gameState, demisePrompt, skipTagProcessing = true)
        
        println("\n[DM]: $response")
        println("\n==================================================")
        println("                    GAME OVER                     ")
        println("==================================================")
        
        System.exit(0)
        
        return null // Will not reach this
    }
}
