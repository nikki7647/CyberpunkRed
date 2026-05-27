package world.character.capability

import world.character.Character

data class EddiesCapability(
    override val character: Character,
    var eddies: Int = 0
) : CharacterCapability(character) {
    override fun toString(): String {
        return "Eddies Capability: eddies=$eddies"
    }
}
