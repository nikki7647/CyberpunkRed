import java.util.Scanner

object LifestyleChoiceHandler : InterruptionHandler {

    private var rolloverPending = false

    init {
        // Register for the rollover event
        EventManager.subscribe { event ->
            if (event is GameEvent.MonthRollover) {
                rolloverPending = true
            }
        }
    }

    override fun hasPendingInterruption(): Boolean {
        return rolloverPending
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!rolloverPending) return null

        println("\n==================================================")
        println("           NEW MONTH: LIFESTYLE SELECTION")
        println("==================================================")
        println("Current Balance: ${gameState.player.eddies}eb")
        println("\nA new month has begun. Choose your Lifestyle for the upcoming month:")
        
        val options = Lifestyle.entries.toTypedArray()
        for (i in options.indices) {
            println("${i + 1}. ${options[i].name.replace("_", " ")} (${options[i].cost}eb)")
        }

        var choice = -1
        while (choice < 1 || choice > options.size) {
            print("\nSelect 1-${options.size}: ")
            val input = scanner.nextLine()
            choice = input.toIntOrNull() ?: -1
            if (choice < 1 || choice > options.size) {
                println("Invalid selection. Please choose a number between 1 and ${options.size}.")
            }
        }

        val selectedLifestyle = options[choice - 1]
        gameState.player.lifestyle = selectedLifestyle
        gameState.player.eddies -= selectedLifestyle.cost
        
        rolloverPending = false
        
        val result = "[System] Player chose ${selectedLifestyle.name.replace("_", " ")} lifestyle. ${selectedLifestyle.cost}eb deducted. Current Balance: ${gameState.player.eddies}eb. Narrate the transition to the new month."
        println("\n$result")
        
        return result
    }
}
