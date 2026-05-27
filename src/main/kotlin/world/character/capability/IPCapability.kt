package world.character.capability

import utils.NaturalInt
import world.character.Character

data class IPCapability(
    override val character: Character,
    var improvementPoints: NaturalInt
) : CharacterCapability(character) {
    override fun toString(): String {
        return "IP Capability: improvement_points=${improvementPoints.value}"
    }
}
