package engine.tool.economy

import engine.tool.GameTool
import world.GameState

object AdjustPlayerEddiesTool : GameTool {
    override val name: String = "adjust_player_eddies"
    override val description: String = """
        Applies a Eurobucks balance change to the player.
        Use for all money mutations, including purchases, rewards, loot, theft, fines, and transfers.
        This tool updates balance only and does not modify inventory.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "amount" to mapOf(
                "type" to "integer",
                "description" to "Signed Eurobucks delta. Positive adds money, negative removes money. Must be non-zero."
            ),
            "reason" to mapOf(
                "type" to "string",
                "description" to "Short reason for the adjustment (for example: reward, loot, theft, fine, bribe_refund)."
            ),
            "allow_negative_balance" to mapOf(
                "type" to "boolean",
                "description" to "When false, a debit that would drop below 0 is rejected. Default is true."
            )
        ),
        "required" to listOf("amount", "reason")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val amount = (args["amount"] as? Number)?.toInt()
            ?: return "Error: Missing or invalid 'amount' (integer required)."
        val reason = (args["reason"] as? String)?.trim()
            ?: return "Error: Missing 'reason'."
        if (reason.isBlank()) return "Error: 'reason' must be non-blank."
        if (amount == 0) return "Error: 'amount' must be non-zero."

        val allowNegativeBalance = args["allow_negative_balance"] as? Boolean ?: true
        val player = gameState.player
        val oldBalance = player.eddies
        val newBalance = oldBalance + amount

        if (amount < 0 && !allowNegativeBalance && newBalance < 0) {
            return "Error: Insufficient funds for debit of ${-amount}eb (reason='$reason'). " +
                "Current balance: ${oldBalance}eb. allow_negative_balance=false blocked this adjustment."
        }

        player.eddies = newBalance
        val direction = if (amount > 0) "credited" else "debited"
        return "Success: Player balance $direction by ${kotlin.math.abs(amount)}eb " +
            "(delta=${if (amount > 0) "+$amount" else "$amount"}eb, reason='$reason'). " +
            "Old balance: ${oldBalance}eb. New balance: ${player.eddies}eb."
    }
}
