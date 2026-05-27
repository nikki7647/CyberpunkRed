package engine.tool.housing

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.character.Player
import world.character.capability.HousingCapability
import world.registry.CharacterRegistry
import world.registry.HousingRegistry

object SetHousingOwnerTool : GameTool {
    override val name: String = "set_housing_owner"
    override val description: String = """
        Sets, transfers, or clears ownership of a housing object and synchronizes tenant/housing links.
        Requires housing_id. If new_owner_character_id is omitted/null/blank, the housing becomes unowned.
        Optional stale-write guard: expected_current_owner_id must match the current owner (or be blank/null for unowned).
        Ownership conflict policy when the new owner already owns another housing:
        - AUTO (default): block if new owner is player; auto-liquidate previous owned housing if new owner is NPC.
        - REVOKE: always revoke previous owned housing without liquidation.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "housing_id" to mapOf(
                "type" to "string",
                "description" to "Target housing ID whose ownership should be changed."
            ),
            "new_owner_character_id" to mapOf(
                "type" to "string",
                "description" to "Character ID of the new owner. Omit or pass null/blank to set housing as unowned."
            ),
            "expected_current_owner_id" to mapOf(
                "type" to "string",
                "description" to "Optional stale-write guard. If provided, this must match the current owner ID. " +
                    "Pass null/blank to assert the housing is currently unowned."
            ),
            "ownership_conflict_mode" to mapOf(
                "type" to "string",
                "description" to "Optional ownership conflict policy when new owner already owns another housing. " +
                    "Allowed values: AUTO (default), REVOKE."
            )
        ),
        "required" to listOf("housing_id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val housingId = args["housing_id"] as? String ?: return ToolResult.Failure("Missing 'housing_id'.", ToolResultCode.VALIDATION_ERROR)
        val housing = HousingRegistry.get(housingId)
            ?: return ToolResult.Failure("No housing found with id '$housingId'.", ToolResultCode.NOT_FOUND)
        val requestedOwnerId = (args["new_owner_character_id"] as? String)?.trim()?.ifBlank { null }
        val hasExpectedOwnerArg = args.containsKey("expected_current_owner_id")
        val expectedOwnerId = (args["expected_current_owner_id"] as? String)?.trim()?.ifBlank { null }
        val conflictMode = (args["ownership_conflict_mode"] as? String)?.trim()?.uppercase().orEmpty().ifBlank { "AUTO" }
        if (conflictMode != "AUTO" && conflictMode != "REVOKE") {
            return ToolResult.Failure("Invalid 'ownership_conflict_mode' '$conflictMode'. Allowed values: AUTO, REVOKE.", ToolResultCode.VALIDATION_ERROR)
        }
        val newOwner = requestedOwnerId?.let { ownerId ->
            CharacterRegistry.get(ownerId)
                ?: return ToolResult.Failure("No character found with id '$ownerId'.", ToolResultCode.NOT_FOUND)
        }

        return try {
            val oldOwner = housing.owner
            val hadCorpOwnership = housing.corpOwnership != null
            if (hasExpectedOwnerArg) {
                val actualOwnerId = oldOwner?.id
                if (actualOwnerId != expectedOwnerId) {
                    val expectedLabel = expectedOwnerId ?: "(none)"
                    val actualLabel = actualOwnerId ?: "(none)"
                    return ToolResult.Failure(
                        "Stale ownership state for housing '$housingId'. " +
                            "Expected current owner '$expectedLabel', but actual is '$actualLabel'. " +
                            "Re-run get_housing_info to verify the ownership state. If sensible, retry.",
                        code = ToolResultCode.STALE_STATE,
                        retryable = true
                    )
                }
            }

            oldOwner?.let { owner ->
                housing.removeTenant(owner)
                val ownerHousing = owner.housingCapability?.tenantOf
                if (ownerHousing?.id == housing.id) {
                    owner.housingCapability?.tenantOf = null
                }
            }

            if (newOwner == null) {
                housing.owner = null
                val oldOwnerId = oldOwner?.id ?: "(none)"
                return ToolResult.Success("Housing '$housingId' is now unowned. Previous owner: $oldOwnerId. Updated housing state:\n${housing}")
            }

            val housingCapability = newOwner.housingCapability ?: HousingCapability(newOwner, null).also {
                newOwner.housingCapability = it
            }
            val previousHousing = housingCapability.tenantOf
            val transferNotes = mutableListOf<String>()

            if (previousHousing != null && previousHousing.id != housing.id) {
                val newOwnerOwnedPreviousHousing = previousHousing.owner?.id == newOwner.id
                if (newOwnerOwnedPreviousHousing) {
                    if (conflictMode == "AUTO" && newOwner is Player) {
                        return ToolResult.Failure(
                            "Ownership transfer blocked. Player '${newOwner.id}' already owns housing '${previousHousing.id}'. " +
                                "Player must liquidate or relinquish old housing before acquiring '$housingId'.",
                            ToolResultCode.CONFLICT
                        )
                    }

                    if (conflictMode == "AUTO" && newOwner !is Player) {
                        val saleAmount = previousHousing.value.value
                        val currentNpcBalance = newOwner.eddiesCapability?.eddies
                        if (currentNpcBalance != null) {
                            newOwner.eddiesCapability?.eddies = currentNpcBalance + saleAmount
                            transferNotes.add(
                                "NPC auto-liquidation: '${newOwner.id}' sold '${previousHousing.id}' for ${saleAmount}eb. " +
                                    "NPC balance ${currentNpcBalance}eb -> ${currentNpcBalance + saleAmount}eb."
                            )
                        } else {
                            transferNotes.add(
                                "NPC auto-liquidation: '${newOwner.id}' sold '${previousHousing.id}' for ${saleAmount}eb. " +
                                    "No EddiesCapability present; sale tracked narratively only."
                            )
                        }
                    } else if (conflictMode == "REVOKE") {
                        transferNotes.add(
                            "Ownership revoked: '${newOwner.id}' lost ownership of previous housing '${previousHousing.id}' with no liquidation payout."
                        )
                    }
                }

                previousHousing.removeTenant(newOwner)
                if (newOwnerOwnedPreviousHousing) {
                    previousHousing.owner = null
                }
            }

            housing.addTenant(newOwner)
            housing.owner = newOwner
            housing.corpOwnership = null
            housingCapability.tenantOf = housing

            val previousOwnerId = when {
                oldOwner != null -> oldOwner.id
                hadCorpOwnership -> "corporation"
                else -> "(none)"
            }
            val previousHousingId = previousHousing?.id ?: "(none)"

                ToolResult.Success("Housing '$housingId' owner set to '${newOwner.id}'. " +
                "Previous owner: $previousOwnerId. " +
                "New owner's previous housing: $previousHousingId. " +
                (if (transferNotes.isEmpty()) "" else transferNotes.joinToString(" ", postfix = " ")) +
                "Updated housing state:\n${housing}")
        } catch (e: Exception) {
            ToolResult.Failure("Error setting housing owner for '$housingId': ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }
}



