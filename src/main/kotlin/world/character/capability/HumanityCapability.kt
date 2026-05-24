package world.character.capability

/**
 * Represents humanity tracking capability.
 *
 * @param maxHumanity Maximum humanity value.
 * @param humanity Current humanity value.
 */
data class HumanityCapability(
    var maxHumanity: Int,
    var humanity: Int
) {
    override fun toString(): String {
        return "Humanity Capability: humanity=$humanity/$maxHumanity"
    }
}
