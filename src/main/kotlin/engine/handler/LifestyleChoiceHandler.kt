package engine.handler

import world.GameState
import world.character.Lifestyle
import engine.GeminiClient
import java.util.Scanner

object LifestyleChoiceHandler : InterruptionHandler {

    override fun hasPendingInterruption(gameState: GameState): Boolean {
        return gameState.monthsPendingLifestyle > 0
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!hasPendingInterruption(gameState)) return null

        val totalMonthsToPay = gameState.monthsPendingLifestyle
        val summaryResults = mutableListOf<String>()

        if (totalMonthsToPay > 1) {
            println("\n!!! TIME SKIP DETECTED !!!")
            println("You have $totalMonthsToPay months of unpaid lifestyle expenses to settle.")
        }

        repeat(totalMonthsToPay) { monthIndex ->
            val monthNum = monthIndex + 1
            println("\n==================================================")
            println("       LIFESTYLE SELECTION ($monthNum / $totalMonthsToPay)")
            println("==================================================")
            println("Current Balance: ${gameState.player.eddies}eb")
            println("\nChoose your Lifestyle for this month:")
            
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
            
            summaryResults.add("${selectedLifestyle.name.replace("_", " ")} (${selectedLifestyle.cost}eb)")

            if (gameState.player.eddies < 0) {
                val oldBalance = gameState.player.eddies + selectedLifestyle.cost
                val lifeName = selectedLifestyle.name.replace("_", " ")
                val demisePrompt = "[System] The player chose the $lifeName lifestyle " +
                        "(cost ${selectedLifestyle.cost}eb) but only had ${oldBalance}eb. " +
                        "They are now in debt (${gameState.player.eddies}eb) and cannot " +
                        "afford to live. Narrate their tragic demise in Night City as they " +
                        "are evicted, starve, or are 'recycled' by debt collectors. " +
                        "This is a permanent Game Over."
                
                println("\n[System] Insufficient funds. Contacting the Afterlife...")
                val response = GeminiClient.sendPrompt(
                    gameState, demisePrompt, skipTagProcessing = true
                )
                
                println("\n[DM]: $response")
                println("\n==================================================")
                println("                    GAME OVER                     ")
                println("==================================================")
                System.exit(0)
            }
        }

        gameState.monthsPendingLifestyle = 0
        
        val summaryString = summaryResults.joinToString(", ")
        val finalResult = "[System] A total of $totalMonthsToPay months passed. Player " +
                "settled expenses for: $summaryString. Current Balance: " +
                "${gameState.player.eddies}eb. Narrate the passage of time and how the " +
                "player's lifestyle choices impacted their life during this period."
        println("\n$finalResult")
        
        return finalResult
    }
}
