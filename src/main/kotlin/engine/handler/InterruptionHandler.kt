package engine.handler

import world.GameState
import java.util.Scanner

/**
 * Interface for engine systems that need to interrupt the narrative flow
 * to capture user input or handle complex mechanical decisions.
 */
interface InterruptionHandler {
    /**
     * Returns true if this handler has a pending task that requires the game to pause.
     */
    fun hasPendingInterruption(gameState: GameState): Boolean

    /**
     * Executes the interruption logic (e.g., displays a menu, processes input).
     * Returns an optional system prompt string to be sent back to Gemini for narration.
     */
    fun handle(gameState: GameState, scanner: Scanner): String?
}
