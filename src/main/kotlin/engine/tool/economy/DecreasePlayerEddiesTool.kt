package engine.tool.economy

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState

object DecreasePlayerEddiesTool : GameTool {
    override val name: String = "decrease_player_eddies"
    override val description: String = """
        Decreases the player's Eurobucks balance.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "amount" to mapOf(
                "type" to "integer",
                "description" to "Positive Eurobucks amount to subtract."
            ),
            "reason" to mapOf(
                "type" to "string",
                "description" to "Short reason for the decrease."
            ),
            "allow_negative_balance" to mapOf(
                "type" to "boolean",
                "description" to "When false, a debit that would drop below 0 is rejected. Default is true."
            )
        ),
        "required" to listOf("amount", "reason")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val amount = (args["amount"] as? Number)?.toInt()
            ?: return ToolResult.Failure("Missing or invalid 'amount' (integer required).", ToolResultCode.VALIDATION_ERROR)
        if (amount <= 0) return ToolResult.Failure("'amount' must be > 0.", ToolResultCode.VALIDATION_ERROR)

        val reason = (args["reason"] as? String)?.trim()
            ?: return ToolResult.Failure("Missing 'reason'.", ToolResultCode.VALIDATION_ERROR)
        if (reason.isBlank()) return ToolResult.Failure("'reason' must be non-blank.", ToolResultCode.VALIDATION_ERROR)

        val allowNegativeBalance = args["allow_negative_balance"] as? Boolean ?: true
        val player = gameState.player
        val oldBalance = player.eddies
        val newBalance = oldBalance - amount

        if (!allowNegativeBalance && newBalance < 0) {
            return ToolResult.Failure(
                "Insufficient funds for debit of ${amount}eb (reason='$reason'). " +
                    "Current balance: ${oldBalance}eb. allow_negative_balance=false blocked this adjustment.",
                code = ToolResultCode.PRECONDITION_FAILED,
                retryable = false
            )
        }

        player.eddies = newBalance
        return ToolResult.Success(
            "Player balance debited by ${amount}eb (reason='$reason'). " +
                "Old balance: ${oldBalance}eb. New balance: ${player.eddies}eb."
        )
    }
}



