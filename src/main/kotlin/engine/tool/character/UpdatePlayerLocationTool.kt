package engine.tool.character

import engine.tool.GameTool
import engine.tool.ToolResult
import engine.tool.ToolResultCode
import world.GameState

object UpdatePlayerLocationTool : GameTool {
    override val name: String = "update_player_location"
    override val description: String = """
        Updates the canonical player location in engine state.
        Optional stale-write guard: expected_current_location must match current player location.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "location" to mapOf(
                "type" to "string",
                "description" to "New player location label."
            ),
            "expected_current_location" to mapOf(
                "type" to "string",
                "description" to "Optional stale-write guard. If provided, must match the current player location."
            )
        ),
        "required" to listOf("location")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val newLocation = (args["location"] as? String)?.trim()
            ?: return ToolResult.Failure(
                "Missing 'location'.",
                ToolResultCode.VALIDATION_ERROR
            )
        if (newLocation.isBlank()) {
            return ToolResult.Failure(
                "'location' must be non-blank.",
                ToolResultCode.VALIDATION_ERROR
            )
        }

        val currentLocation = gameState.player.location
        val hasExpectedArg = args.containsKey("expected_current_location")
        val expectedCurrentLocation = (args["expected_current_location"] as? String)?.trim()

        if (hasExpectedArg && expectedCurrentLocation != currentLocation) {
            return ToolResult.Failure(
                "Stale location state. Expected '$expectedCurrentLocation' but current is '$currentLocation'.",
                code = ToolResultCode.STALE_STATE,
                retryable = true
            )
        }

        if (currentLocation == newLocation) {
            return ToolResult.Success("Player location unchanged: '$currentLocation'.")
        }

        gameState.player.location = newLocation
        return ToolResult.Success("Player location updated: '$currentLocation' -> '$newLocation'.")
    }
}

