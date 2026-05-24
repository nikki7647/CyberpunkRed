package world.character

import world.character.capability.DispositionCapability
import world.character.capability.CyberwareCapability
import world.character.capability.EconomyCapability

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
        eddies: Int?
    ): NPC {
        if (eddies != null) {
            require(eddies >= 0) { "eddies must be >= 0." }
        }

        val dispositionCapability = if (dispositionToPlayer != null || tags != null) {
            DispositionCapability(
                dispositionToPlayer = dispositionToPlayer ?: 0,
                tags = tags?.toMutableSet() ?: mutableSetOf()
            )
        } else {
            null
        }

        val cyberwareCapability = cyberware?.let {
            CyberwareCapability(installed = it.toMutableList())
        }

        val economyCapability = if (eddies != null || inventory != null) {
            EconomyCapability(
                eddies = eddies ?: 0,
                inventory = inventory?.toMutableList() ?: mutableListOf()
            )
        } else {
            null
        }

        return NPC(
            id = id,
            displayName = displayName,
            location = location,
            dispositionCapability = dispositionCapability,
            isAlive = isAlive ?: true,
            cyberwareCapability = cyberwareCapability,
            economyCapability = economyCapability
        )
    }
}
