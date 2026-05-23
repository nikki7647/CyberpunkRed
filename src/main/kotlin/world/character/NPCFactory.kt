package world.character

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
        dispositionToPlayer: Int = 0,
        tags: List<String> = listOf(),
        isAlive: Boolean = true,
        cyberware: List<String> = listOf(),
        inventory: List<String> = listOf(),
        eddies: Int = 0
    ): NPC {
        require(eddies >= 0) { "eddies must be >= 0." }

        return NPC(
            id = id,
            displayName = displayName,
            location = location,
            dispositionToPlayer = dispositionToPlayer,
            tags = tags.toMutableSet(),
            isAlive = isAlive,
            cyberware = cyberware.toMutableList(),
            inventory = inventory.toMutableList(),
            eddies = eddies
        )
    }
}
