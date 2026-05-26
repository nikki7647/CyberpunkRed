package world.character.capability

import world.character.Character
import world.character.Lifestyle

/**
 * Represents lifestyle tier capability.
 *
 * @param lifestyle Current lifestyle tier.
 */
data class LifestyleCapability(
    override val character: Character,
    var lifestyle: Lifestyle = Lifestyle.KIBBLE
) : CharacterCapability(character) {
    override fun toString(): String {
        return "Lifestyle Capability: lifestyle=${lifestyle.name}"
    }
}
