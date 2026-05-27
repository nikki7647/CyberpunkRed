package world.character

import world.character.capability.CyberwareCapability
import world.character.capability.DispositionCapability
import world.character.capability.EddiesCapability
import world.character.capability.InventoryCapability
import world.character.capability.RoleCapability
import world.character.role.Role
import world.character.role.RoleRank
import world.character.role.RoleType

/**
 * Factory for creating NPC instances with validated defaults and optional overrides.
 */
object NPCFactory {
    /**
     * Constructs an [NPC] instance.
     *
     * Does NOT register the NPC anywhere — callers are responsible for registration
     * (for example, `CharacterRegistry`).
     */
    fun createInstance(
        id: String,
        displayName: String,
        location: String,
        dispositionToPlayer: Int?,
        tags: List<String>?,
        isAlive: Boolean?,
        cyberware: List<String>?,
        inventory: List<String>?,
        eddies: Int?,
        role: String?,
        roleLevel: Int?
    ): NPC {
        if ((role == null) != (roleLevel == null)) {
            throw IllegalArgumentException("role and roleLevel must be provided together.")
        }

        val npc = NPC(
            id = id,
            displayName = displayName,
            location = location,
            isAlive = isAlive ?: true
        )

        if (dispositionToPlayer != null || tags != null) {
            npc.dispositionCapability = DispositionCapability(
                character = npc,
                dispositionToPlayer = dispositionToPlayer ?: 0,
                tags = tags?.toMutableSet() ?: mutableSetOf()
            )
        }
        if (cyberware != null) {
            npc.cyberwareCapability = CyberwareCapability(npc, installed = cyberware.toMutableList())
        }
        if (eddies != null) {
            npc.eddiesCapability = EddiesCapability(character = npc, eddies = eddies)
        }
        if (inventory != null) {
            npc.inventoryCapability = InventoryCapability(character = npc, inventory = inventory.toMutableList())
        }
        if (role != null && roleLevel != null) {
            val roleType = RoleType.fromString(role)
                ?: throw IllegalArgumentException("Unknown role type '$role'.")
            npc.roleCapability = RoleCapability(
                character = npc,
                role = Role(role = roleType, rank = RoleRank(roleLevel))
            )
        }

        return npc
    }
}
