package world.character.capability

import world.character.Character
import world.character.Stats
import world.character.Stat

/**
 * Represents base stats capability.
 *
 * @param stats Core stat block.
 */
data class StatCapability(
    override val character: Character,
    var stats: Stats
) : CharacterCapability(character) {
    override fun toString(): String {
        val pairs = Stat.entries.joinToString(", ") { stat ->
            "${stat.name}=${character.getEffectiveStat(stat) ?: "N/A"}"
        }
        return "Stat Capability: $pairs"
    }
}
