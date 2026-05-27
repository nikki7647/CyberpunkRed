package engine.tool.character

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.character.Player
import world.character.Character
import world.registry.CharacterRegistry
import world.hustle.RoleAbilityResolver
import world.time.TimeAdvanceService

object HustleTool : GameTool {
    private val retryCountByCharacterId: MutableMap<String, Int> = mutableMapOf()

    override val name: String = "hustle"
    override val description: String = """
        Resolves one week of Hustle for a character using role/rank tables.
        On success, awards eddies and advances world time by 7 days.
        If required capabilities are missing, returns a one-time remediation instruction to use update_npc and retry once.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "character_id" to mapOf(
                "type" to "string",
                "description" to "Optional target character ID. Defaults to '${Player.PLAYER_ID}'."
            )
        ),
        "required" to listOf<String>()
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val characterId = (args["character_id"] as? String)?.trim()?.ifBlank { null } ?: Player.PLAYER_ID
        val character = resolveCharacter(characterId)
            ?: return ToolResult.Failure("Hustle failed for '$characterId': character not found.", ToolResultCode.NOT_FOUND)

        return tryResolveHustle(character, gameState)
    }

    private fun resolveCharacter(characterId: String): Character? {
        return CharacterRegistry.get(characterId)
    }

    private fun tryResolveHustle(character: Character, gameState: GameState): ToolResult {
        val characterId = character.id
        return try {
            val oldEddies = character.eddiesCapability?.eddies
                ?: return handleMissingCapabilities(character)
            val oldTime = gameState.world.getFormattedTime()
            val role = character.roleCapability?.role?.role?.name
                ?: return handleMissingCapabilities(character)
            val rank = character.roleCapability?.role?.rank?.value
                ?: return handleMissingCapabilities(character)

            val result = RoleAbilityResolver.hustle(character)
            character.eddiesCapability?.eddies = oldEddies + result.payoutEb.value
            TimeAdvanceService.advanceByMinutes(gameState, 7 * 24 * 60, source = "hustle")
            retryCountByCharacterId.remove(characterId)

            val newEddies = character.eddiesCapability?.eddies ?: oldEddies + result.payoutEb.value
            val newTime = gameState.world.getFormattedTime()
            ToolResult.Success(
                "Hustle Success: character_id='$characterId', role='$role', rank=$rank, roll=${result.roll}, " +
                    "flavor='${result.narrativeKey}', payout_eb=${result.payoutEb.value}, " +
                    "old_eddies=$oldEddies, new_eddies=$newEddies, old_time='$oldTime', new_time='$newTime'. " +
                    "Narrate the outcome only. Do NOT pass additional time. Do NOT change eddies again."
            )
        } catch (e: IllegalStateException) {
            if (!e.message.orEmpty().contains("missing capabilities:")) {
                ToolResult.Failure("Hustle failed for '$characterId': ${e.message ?: "unknown error"}", ToolResultCode.INTERNAL_ERROR)
            } else {
                handleMissingCapabilities(character, e.message!!)
            }
        } catch (e: Exception) {
            ToolResult.Failure("Hustle failed for '$characterId': ${e.message ?: "unknown error"}", ToolResultCode.INTERNAL_ERROR)
        }
    }

    private fun handleMissingCapabilities(character: Character, messageOverride: String? = null): ToolResult {
        val characterId = character.id
        val currentRetry = retryCountByCharacterId[characterId] ?: 0
        val missingMessage = messageOverride ?: buildMissingCapabilitiesMessage(character)

        return if (currentRetry >= 1) {
            retryCountByCharacterId.remove(characterId)
            ToolResult.Failure(
                "Hustle failed for '$characterId': retry exhausted after one remediation attempt. $missingMessage " +
                    "Do not retry hustle anymore. Show this error to the player.",
                code = ToolResultCode.PRECONDITION_FAILED,
                retryable = false
            )
        } else {
            retryCountByCharacterId[characterId] = 1
            ToolResult.Failure(
                "Hustle Blocked: $missingMessage Use update_npc for id='$characterId' to add missing capability data, " +
                    "then call hustle once more. If role is missing, set both role and role_level. " +
                    "If eddies capability is missing, set eddies_set.",
                code = ToolResultCode.PRECONDITION_FAILED,
                retryable = true
            )
        }
    }

    private fun buildMissingCapabilitiesMessage(character: Character): String {
        val missing = mutableListOf<String>()
        if (character.roleCapability == null) missing.add("RoleCapability")
        if (character.eddiesCapability == null) missing.add("EddiesCapability")
        return "Character '${character.id}' missing capabilities: ${missing.joinToString(", ")}."
    }
}



