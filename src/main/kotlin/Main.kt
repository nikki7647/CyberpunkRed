import world.GameState
import engine.GeminiClient
import engine.handler.HandlerRegistry
import java.util.Scanner

fun main(args: Array<String>) {
    val gameState = GameState()
    val scanner = Scanner(System.`in`)

    if (args.contains("--debug")) {
        GeminiClient.isDebugMode = true
    }

    println("==================================================")
    println("         CYBERPUNK RED: AI DUNGEON MASTER          ")
    println("==================================================")
    println("Welcome to Night City, Choomba. Initializing DM...\n")

    if (GeminiClient.isDebugMode) {
        println("[System] DEBUG MODE ACTIVE: Architect Authority rules bypassed.")
    }

    // Initialize Managers
    HandlerRegistry.init()
    
    // Upload rules files
    println("[System] Uploading rule files to Gemini...")
    GeminiClient.uploadAllRules(java.io.File("src/rules"))

    // Initial prompt to start the scene
    println("[DM] Generating initial scene...")
    val opening =
            GeminiClient.sendPrompt(
                    gameState,
                    "The game has just started. Describe my surroundings in " +
                            "The Afterlife bar and ask what I want to do."
            )
    if (opening.isNotEmpty()) {
        println("\n[DM]: $opening\n")
    }

    // Game Loop
    while (true) {
        // 1. Process Pre-Turn Interruptions (e.g., Month Rollover)
        processInterruptions(gameState, scanner)

        print("\n> ")
        val input = scanner.nextLine()

        if (input.equals("exit", ignoreCase = true) || input.equals("quit", ignoreCase = true)) {
            println("Logging out of the Net. Goodbye.")
            break
        }

        var currentInput: String? = input
        while (currentInput != null) {
            if (currentInput == input) {
                println("\n[DM is thinking...]")
            } else {
                println("\n[DM is processing the result...]")
            }

            val response = GeminiClient.sendPrompt(gameState, currentInput)
            if (response.isNotEmpty()) {
                println("\n[DM]: $response")
            }

            // 2. Process Mid-Turn Handshake Interruptions (e.g., Skill Choices)
            currentInput = processInterruptions(gameState, scanner)
        }
    }
}

/**
 * Iterates through all registered interruption handlers and executes them if pending.
 * Returns the last result string (for Gemini follow-up) or null if no interruptions occurred.
 */
fun processInterruptions(gameState: GameState, scanner: Scanner): String? {
    var lastResult: String? = null
    var interruptionOccurred = true
    
    // Loop until all handlers are satisfied (handles chained interruptions)
    while (interruptionOccurred) {
        interruptionOccurred = false
        for (handler in HandlerRegistry.getHandlers()) {
            if (handler.hasPendingInterruption(gameState)) {
                val result = handler.handle(gameState, scanner)
                if (result != null) {
                    lastResult = result
                }
                interruptionOccurred = true
                break // Restart loop to check all handlers again
            }
        }
    }
    return lastResult
}
