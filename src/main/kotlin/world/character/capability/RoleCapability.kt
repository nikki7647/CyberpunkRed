package world.character.capability

import world.character.Character
import world.character.role.Role

/**
 * Represents role progression capability.
 *
 * @param role Role identity and progression state.
 */
data class RoleCapability(
    override val character: Character,
    var role: Role
) : CharacterCapability(character) {
    override fun toString(): String {
        return "Role Capability: role=${role.role} | role_rank=${role.rank.value}"
    }
}
