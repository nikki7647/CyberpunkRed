package engine.tool.economy

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState

object IncreasePlayerEddiesTool : GameTool {
    override val name: String = "increase_player_eddies"
    override val description: String = """
        Increases the player's Eurobucks balance.
        Use for money gains such as rewards, loot, sales income, refunds, and transfers in.
        Requires source_type to be one of JOB, HUSTLE, or SELL.
    """.trimIndent()

    private val allowedSourceTypes: Set<String> = setOf("JOB", "HUSTLE", "SELL")

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "amount" to mapOf(
                "type" to "integer",
                "description" to "Positive Eurobucks amount to add."
            ),
            "reason" to mapOf(
                "type" to "string",
                "description" to "Short reason for the increase."
            ),
            "source_type" to mapOf(
                "type" to "string",
                "description" to "Required source type. Must be one of: JOB, HUSTLE, SELL."
            )
        ),
        "required" to listOf("amount", "reason", "source_type")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val amount = (args["amount"] as? Number)?.toInt()
            ?: return ToolResult.Failure("Missing or invalid 'amount' (integer required).", ToolResultCode.VALIDATION_ERROR)
        if (amount <= 0) return ToolResult.Failure("'amount' must be > 0.", ToolResultCode.VALIDATION_ERROR)

        val reason = (args["reason"] as? String)?.trim()
            ?: return ToolResult.Failure("Missing 'reason'.", ToolResultCode.VALIDATION_ERROR)
        if (reason.isBlank()) return ToolResult.Failure("'reason' must be non-blank.", ToolResultCode.VALIDATION_ERROR)

        val sourceType = (args["source_type"] as? String)?.trim()?.uppercase()
            ?: return ToolResult.Failure("Missing 'source_type'.", ToolResultCode.VALIDATION_ERROR)
        if (sourceType !in allowedSourceTypes) {
            return ToolResult.Failure(
                "Invalid source_type '$sourceType'. Allowed values: JOB, HUSTLE, SELL.",
                ToolResultCode.VALIDATION_ERROR
            )
        }

        val player = gameState.player
        val oldBalance = player.eddies
        player.eddies = oldBalance + amount

        return ToolResult.Success(
            "Player balance credited by ${amount}eb (reason='$reason', source_type='$sourceType'). " +
                "Old balance: ${oldBalance}eb. New balance: ${player.eddies}eb."
        )
    }
}



