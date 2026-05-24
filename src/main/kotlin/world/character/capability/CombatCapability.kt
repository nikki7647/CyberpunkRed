package world.character.capability

/**
 * Represents combat-state capability.
 *
 * @param hp Current hit points.
 * @param maxHp Maximum hit points.
 * @param isStabilized Whether character is medically stabilized.
 */
data class CombatCapability(
    var hp: Int,
    var maxHp: Int,
    var isStabilized: Boolean = true
) {
    override fun toString(): String {
        return "Combat Capability: hp=$hp/$maxHp | is_stabilized=$isStabilized"
    }
}
