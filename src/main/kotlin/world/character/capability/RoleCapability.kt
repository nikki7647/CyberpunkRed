package world.character.capability

/**
 * Represents role progression capability.
 *
 * @param role Role/archetype name.
 * @param roleRank Rank within role.
 */
data class RoleCapability(
    var role: String,
    var roleRank: Int
) {
    override fun toString(): String {
        return "Role Capability: role=$role | role_rank=$roleRank"
    }
}
