package world.character.capability

import world.character.Character

/**
 * Represents installed cyberware capability.
 *
 * @param installed Installed cyberware identifiers.
 */
data class CyberwareCapability(
    override val character: Character,
    val installed: MutableList<String> = mutableListOf()
) : CharacterCapability(character) {
    override fun toString(): String {
        val rendered = if (installed.isEmpty()) "(none)" else installed.joinToString(", ")
        return "Cyberware Capability: installed=$rendered"
    }
}
