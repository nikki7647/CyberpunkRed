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

        return NPC(
            id = id,
            displayName = displayName,
            location = location,
            isAlive = isAlive ?: true,
            dispositionToPlayer = dispositionToPlayer,
            dispositionTags = tags?.toSet(),
            cyberware = cyberware,
            inventory = inventory,
            eddies = eddies
        )
    }
}
