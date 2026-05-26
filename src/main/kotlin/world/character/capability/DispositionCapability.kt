package world.character.capability

import world.character.Character

/**
 * Represents NPC/social disposition capability.
 *
 * @param dispositionToPlayer Scalar relationship toward the player.
 * @param tags Lightweight behavior/routing tags.
 */
data class DispositionCapability(
    override val character: Character,
    var dispositionToPlayer: Int = 0,
    val tags: MutableSet<String> = mutableSetOf()
) : CharacterCapability(character) {
    override fun toString(): String {
        val renderedTags = if (tags.isEmpty()) "(none)" else tags.sorted().joinToString(", ")
        return "Disposition Capability: disposition_to_player=$dispositionToPlayer | tags=$renderedTags"
    }
}
