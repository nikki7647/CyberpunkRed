package world.character.capability

import world.character.Character

/**
 * Represents humanity tracking capability.
 *
 * @param maxHumanity Maximum humanity value.
 * @param humanity Current humanity value.
 */
data class HumanityCapability(
    override val character: Character,
    var maxHumanity: Int,
    var humanity: Int
) : CharacterCapability(character) {
    override fun toString(): String {
        return "Humanity Capability: humanity=$humanity/$maxHumanity"
    }
}
