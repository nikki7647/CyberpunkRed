package world.registry

import world.item.housing.Housing

/**
 * Singleton registry for world housing entities, keyed by housing ID.
 */
object HousingRegistry : EntityRegistry<String, Housing> {
    override val name: String = "housing"

    private val map: MutableMap<String, Housing> = mutableMapOf()

    init {
        RegistryManager.registerRegistry(this)
    }

    override fun register(key: String, value: Housing) {
        require(!map.containsKey(key)) {
            "HousingRegistry: key '$key' is already registered."
        }
        map[key] = value
    }

    /** Convenience overload that uses [Housing.id] as the registry key. */
    fun register(housing: Housing) = register(housing.id, housing)

    override fun get(key: String): Housing? = map[key]

    override fun contains(key: String): Boolean = map.containsKey(key)

    override fun remove(key: String): Housing? = map.remove(key)

    override fun all(): Map<String, Housing> = map.toMap()

    override fun size(): Int = map.size

    override fun clear() {
        map.clear()
    }
}
