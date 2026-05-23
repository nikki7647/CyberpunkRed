package world.character

/**
 * Abstract base class for all simulation characters.
 *
 * Contains identity plus shared economic/equipment state
 * used by both player and NPC subclasses.
 *
 * @param id Stable unique ID used as the canonical registry key.
 * @param displayName Human-readable name used in UI and narration.
 * @param isAlive Whether this character is currently alive in simulation state.
 * @param cyberware Installed cyberware identifiers currently on the character.
 * @param inventory Item identifiers currently carried by the character.
 * @param eddies Current Eurodollar balance.
 */
abstract class Character(
    open val id: String,
    open var displayName: String,
    open var isAlive: Boolean = true,
    open var cyberware: MutableList<String> = mutableListOf(),
    open var inventory: MutableList<String> = mutableListOf(),
    open var eddies: Int = 0
) {
    abstract override fun toString(): String
}
