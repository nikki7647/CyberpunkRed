package world.character.capability

/**
 * Represents installed cyberware capability.
 *
 * @param installed Installed cyberware identifiers.
 */
data class CyberwareCapability(
    val installed: MutableList<String> = mutableListOf()
) {
    override fun toString(): String {
        val rendered = if (installed.isEmpty()) "(none)" else installed.joinToString(", ")
        return "Cyberware Capability: installed=$rendered"
    }
}
