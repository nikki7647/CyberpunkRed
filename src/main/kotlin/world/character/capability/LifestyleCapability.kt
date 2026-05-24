package world.character.capability

import world.character.Lifestyle

/**
 * Represents lifestyle tier capability.
 *
 * @param lifestyle Current lifestyle tier.
 */
data class LifestyleCapability(
    var lifestyle: Lifestyle = Lifestyle.KIBBLE
) {
    override fun toString(): String {
        return "Lifestyle Capability: lifestyle=${lifestyle.name}"
    }
}
