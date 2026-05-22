package world.registry

import world.character.Character

/**
 * Singleton registry for characters, keyed by character ID.
 */
object CharacterRegistry : EntityRegistry<String, Character> {
    override val name: String = "character"

    private val map: MutableMap<String, Character> = mutableMapOf()

    init {
        RegistryManager.registerRegistry(this)
    }

    override fun register(key: String, value: Character) {
        require(!map.containsKey(key)) {
            "CharacterRegistry: key '$key' is already registered."
        }
        map[key] = value
    }

    /** Convenience overload that uses [Character.id] as the registry key. */
    fun register(character: Character) = register(character.id, character)

    override fun get(key: String): Character? = map[key]

    override fun contains(key: String): Boolean = map.containsKey(key)

    override fun remove(key: String): Character? = map.remove(key)

    override fun all(): Map<String, Character> = map.toMap()

    override fun size(): Int = map.size

    override fun clear() {
        map.clear()
    }
}
