package world.registry

/**
 * Non-generic registry surface used by [RegistryManager] to coordinate
 * lifecycle operations across heterogeneous registries.
 */
interface AnyEntityRegistry {
    /** Stable registry identifier (for example, "housing" or "character"). */
    val name: String

    /** Current number of entries in the registry. */
    fun size(): Int

    /** Removes all entries from the registry. */
    fun clear()
}

/**
 * Generic contract for strongly typed in-memory entity registries.
 */
interface EntityRegistry<K, V> : AnyEntityRegistry {
    /** Registers [value] under [key]. Must fail if the key already exists. */
    fun register(key: K, value: V)

    /** Returns the entity registered for [key], or null if absent. */
    fun get(key: K): V?

    /** Returns true when [key] is present in the registry. */
    fun contains(key: K): Boolean

    /** Removes and returns the entity for [key], or null if absent. */
    fun remove(key: K): V?

    /** Returns an immutable snapshot of all currently registered entities. */
    fun all(): Map<K, V>
}
