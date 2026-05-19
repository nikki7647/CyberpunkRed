package engine.core

import world.GameState
import engine.GeminiClient
import engine.processor.TagProcessor
import engine.processor.ToolProcessor

class GameEngine(private val gameState: GameState) {

    fun processTurn(input: String): String {
        var currentInput = input
        var accumulatedNarrative = ""
        var isSystemRetry = false

        while (true) {
            if (currentInput == input && !isSystemRetry) {
                println("\n[DM is thinking...]")
            } else {
                println("\n[DM is processing the result...]")
            }

            val response = if (isSystemRetry) {
                GeminiClient.sendSystemFollowUp(currentInput, gameState)
            } else {
                GeminiClient.sendPrompt(currentInput, gameState)
            }
            
            isSystemRetry = false

            if (response.text.isNotEmpty()) {
                val (cleanText, systemFollowUp) = TagProcessor.process(response.text, gameState)
                
                if (cleanText.isNotEmpty()) {
                    println("\n[DM]: $cleanText")
                    accumulatedNarrative += cleanText
                }
                
                if (systemFollowUp != null) {
                    currentInput = systemFollowUp
                    isSystemRetry = true
                    continue
                }
            }

            if (response.toolCalls.isNotEmpty()) {
                val toolResultsMap = mutableMapOf<String, String>()
                for (toolCall in response.toolCalls) {
                    println("\n[System] AI invoked tool: ${toolCall.name}(${toolCall.args})")
                    val result = ToolProcessor.process(toolCall.name, toolCall.args, gameState)
                    println("[System] Tool Result: $result")
                    toolResultsMap[toolCall.name] = result
                }
                
                val followUpResponse = GeminiClient.sendToolResults(toolResultsMap, gameState)
                
                if (followUpResponse.text.isNotEmpty()) {
                    val (cleanText, systemFollowUp) = TagProcessor.process(followUpResponse.text, gameState)
                    if (cleanText.isNotEmpty()) {
                        println("\n[DM]: $cleanText")
                        accumulatedNarrative += cleanText
                    }
                    if (systemFollowUp != null) {
                        currentInput = systemFollowUp
                        isSystemRetry = true
                        continue
                    }
                }
                break // We assume a tool response resolves the turn unless it tags.
            }
            
            break
        }
        
        return accumulatedNarrative
    }
}
