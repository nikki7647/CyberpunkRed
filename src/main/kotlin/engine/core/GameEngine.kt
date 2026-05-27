package engine.core

import world.GameState
import engine.GeminiClient
import engine.processor.TagProcessor
import engine.processor.ToolProcessor
import engine.tool.ToolResult

class GameEngine(private val gameState: GameState) {

    fun processTurn(input: String): String {
        var currentInput = input
        var currentToolResults: List<ToolExecutionResult>? = null
        var accumulatedNarrative = ""
        var isSystemRetry = false

        while (true) {
            if (currentInput == input && !isSystemRetry && currentToolResults == null) {
                println("\n[DM is thinking...]")
            } else {
                println("\n[DM is processing the result...]")
            }

            val response = if (isSystemRetry) {
                GeminiClient.sendSystemFollowUp(currentInput, gameState)
            } else if (currentToolResults != null) {
                GeminiClient.sendToolResults(currentToolResults, gameState)
            } else {
                GeminiClient.sendPrompt(currentInput, gameState)
            }
            
            isSystemRetry = false
            currentToolResults = null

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
                val toolResults = mutableListOf<ToolExecutionResult>()
                for ((index, toolCall) in response.toolCalls.withIndex()) {
                    println("\n[System] AI invoked tool: ${toolCall.name}(${toolCall.args})")
                    val result = ToolProcessor.process(toolCall.name, toolCall.args, gameState)
                    val status = if (result is ToolResult.Success) "Success" else "Error"
                    println("[System] Tool Result: [System] $status: ${result.userMessage}")
                    toolResults.add(ToolExecutionResult(toolCall.name, index, result))
                    if (result is ToolResult.Failure) {
                        println("[System] Aborting remaining tool calls for this response due to failure (${result.code}).")
                        break
                    }
                }
                
                currentToolResults = toolResults
                continue
            }
            
            break
        }
        
        return accumulatedNarrative
    }
}
