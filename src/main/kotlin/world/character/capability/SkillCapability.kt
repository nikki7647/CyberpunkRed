package world.character.capability

import world.character.Skills
import world.character.Skill

/**
 * Represents skills capability.
 *
 * @param skills Skill block.
 */
data class SkillCapability(
    var skills: Skills
) {
    override fun toString(): String {
        val pairs = Skill.entries.joinToString(", ") { "${it.name}=${skills.getSkillLevel(it)}" }
        return "Skill Capability: $pairs"
    }
}
