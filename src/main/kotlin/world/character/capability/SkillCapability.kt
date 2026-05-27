package world.character.capability

import world.character.Skills
import world.character.Skill
import world.character.Character

/**
 * Represents skills capability.
 *
 * @param skills Skill block.
 */
data class SkillCapability(
    override val character: Character,
    var skills: Skills
) : CharacterCapability(character) {
    override fun toString(): String {
        val pairs = Skill.entries.joinToString(", ") { skill ->
            "${skill.name}=${character.getEffectiveSkill(skill) ?: "N/A"}"
        }
        return "Skill Capability: $pairs"
    }
}
