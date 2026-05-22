package world.registry

/**
 * Central coordinator for all registries used by the world simulation.
 *
 * This manager tracks registry instances, provides aggregate metrics, and
 * offers global lifecycle operations (for example, clearing all registries).
 */
object RegistryManager {
    private val registries: MutableMap<String, AnyEntityRegistry> = linkedMapOf()

    /**
     * Adds [registry] to the manager.
     *
     * Re-registering the same instance is allowed; registering a different
     * instance under the same name throws.
     */
    @Synchronized
    fun registerRegistry(registry: AnyEntityRegistry) {
        val existing = registries[registry.name]
        require(existing == null || existing === registry) {
            "Registry '${registry.name}' is already registered with a different instance."
        }
        registries[registry.name] = registry
    }

    /** Removes the registry with [name]. Returns true if one was removed. */
    @Synchronized
    fun unregisterRegistry(name: String): Boolean = registries.remove(name) != null

    /** Returns the registry for [name], or null if not registered. */
    @Synchronized
    fun getRegistry(name: String): AnyEntityRegistry? = registries[name]

    /** Returns all currently registered registries. */
    @Synchronized
    fun allRegistries(): List<AnyEntityRegistry> = registries.values.toList()

    /** Clears every registered registry. */
    @Synchronized
    fun clearAll() {
        registries.values.forEach { it.clear() }
    }

    /** Returns a map of registry name to current entry count. */
    @Synchronized
    fun snapshotCounts(): Map<String, Int> =
        registries.values.associate { it.name to it.size() }

    /** Returns total entities across all registered registries. */
    @Synchronized
    fun totalEntityCount(): Int = registries.values.sumOf { it.size() }
}
