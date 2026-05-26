package world.character.capability

import world.character.Character

/**
 * Represents role progression capability.
 *
 * @param role Role/archetype name.
 * @param roleRank Rank within role.
 */
data class RoleCapability(
    override val character: Character,
    var role: String,
    var roleRank: Int
) : CharacterCapability(character) {
    override fun toString(): String {
        return "Role Capability: role=$role | role_rank=$roleRank"
    }
}
