package engine.tool.economy

import engine.tool.GameTool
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

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val amount = (args["amount"] as? Number)?.toInt()
            ?: return "Error: Missing or invalid 'amount' (integer required)."
        if (amount <= 0) return "Error: 'amount' must be > 0."

        val reason = (args["reason"] as? String)?.trim()
            ?: return "Error: Missing 'reason'."
        if (reason.isBlank()) return "Error: 'reason' must be non-blank."

        val sourceType = (args["source_type"] as? String)?.trim()?.uppercase()
            ?: return "Error: Missing 'source_type'."
        if (sourceType !in allowedSourceTypes) {
            return "Error: Invalid source_type '$sourceType'. Allowed values: JOB, HUSTLE, SELL."
        }

        val player = gameState.player
        val oldBalance = player.eddies
        player.eddies = oldBalance + amount

        return "Success: Player balance credited by ${amount}eb (reason='$reason', source_type='$sourceType'). " +
            "Old balance: ${oldBalance}eb. New balance: ${player.eddies}eb."
    }
}
