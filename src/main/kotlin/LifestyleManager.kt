import java.util.Scanner

object LifestyleManager {

    private var rolloverPending = false

    init {
        // Register for the rollover event
        EventManager.subscribe { event ->
            if (event is GameEvent.MonthRollover) {
                rolloverPending = true
            }
        }
    }

    /**
     * Checks if a lifestyle selection is required before continuing the game.
     */
    fun hasPendingInterruption(): Boolean {
        return rolloverPending
    }

    fun handleRollover(gameState: GameState, scanner: Scanner) {
        if (!rolloverPending) return

        println("\n==================================================")
        println("           NEW MONTH: LIFESTYLE SELECTION")
        println("==================================================")
        println("Current Balance: ${gameState.player.eddies}eb")
        println("\nA new month has begun. Choose your Lifestyle for the upcoming month:")
        
        val options = Lifestyle.values()
        for (i in options.indices) {
            println("${i + 1}. ${options[i].name.replace("_", " ")} (${options[i].cost}eb)")
        }

        var choice = -1
        while (choice < 1 || choice > options.size) {
            print("\nSelect 1-${options.size}: ")
            val input = scanner.nextLine()
            choice = input.toIntOrNull() ?: -1
            if (choice < 1 || choice > options.size) {
                println("Invalid selection. Please enter a number between 1 and ${options.size}.")
            }
        }

        val selected = options[choice - 1]
        gameState.player.lifestyle = selected
        gameState.player.eddies -= selected.cost
        rolloverPending = false // Mark the interruption as handled

        println("\n[System] ${selected.name.replace("_", " ")} selected. ${selected.cost}eb deducted.")
        println("New Balance: ${gameState.player.eddies}eb")

        // Trigger flavor prompt (don't process tags in flavor turns to prevent double time-skips)
        println("\n[System] Generating month transition flavor...")
        val flavorPrompt = getFlavorPrompt(selected)
        val flavorResponse = GeminiClient.sendPrompt(gameState, flavorPrompt, skipTagProcessing = true)
        println("\n[DM]: $flavorResponse\n")
    }

    private fun getFlavorPrompt(lifestyle: Lifestyle): String {
        return "A new month has begun. The player has chosen to live a ${lifestyle.name.replace("_", " ")} lifestyle. Narrate the transition to the new month, flavoring what kind of lifestyle and living conditions await the player based on this choice. IMPORTANT: Do not output any tags (e.g., [TIME_PASSED], [EDDIES]) in this response."
    }
}
