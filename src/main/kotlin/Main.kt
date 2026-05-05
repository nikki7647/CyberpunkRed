import java.util.Scanner

fun main() {
    val gameState = GameState()
    val scanner = Scanner(System.`in`)

    println("==================================================")
    println("         CYBERPUNK RED: AI DUNGEON MASTER          ")
    println("==================================================")
    println("Welcome to Night City, Choomba. Initializing DM...\n")

    // Upload rules files
    println("[System] Uploading rule files to Gemini...")
    GeminiClient.uploadAllRules(java.io.File("data/rules"))

    // Initial prompt to start the scene
    println("[DM] Generating initial scene...")
    val opening =
            GeminiClient.sendPrompt(
                    gameState,
                    "The game has just started. Describe my surroundings in The Afterlife bar and ask what I want to do."
            )
    println("\n[DM]: $opening\n")

    // Game Loop
    while (true) {
        // Handle engine-level interruptions (menus) before allowing narrative input
        while (LifestyleManager.hasPendingInterruption()) {
            LifestyleManager.handleRollover(gameState, scanner)
        }

        print("\n> ")
        val input = scanner.nextLine()

        if (input.equals("exit", ignoreCase = true) || input.equals("quit", ignoreCase = true)) {
            println("Logging out of the Net. Goodbye.")
            break
        }

        println("\n[DM is thinking...]")
        val response = GeminiClient.sendPrompt(gameState, input)
        println("\n[DM]: $response")
    }
}
