package world

import world.item.housing.Housing

/**
 * Global registry of all Housing instances that exist in the world.
 * Key: the housing's unique ID string (e.g., "rusty_container_01")
 * Value: the Housing instance itself.
 *
 * This map is the authoritative runtime source for all created housing.
 * Ownership, tenancy, and other state changes operate on instances retrieved from here.
 */
object HousingKeyMap {

    private val map: MutableMap<String, Housing> = mutableMapOf()

    /** Registers a new housing instance. Throws if the ID is already taken. */
    fun register(housing: Housing) {
        require(!map.containsKey(housing.id)) {
            "HousingKeyMap: A housing instance with id '${housing.id}' is already registered."
        }
        map[housing.id] = housing
        println("[DEBUG] HousingKeyMap: Registered housing with id '${housing.id}' of category '${housing.javaClass.simpleName}'")
    }

    /** Returns the Housing instance for the given id, or null if not found. */
    fun get(id: String): Housing? = map[id]

    /** Returns true if a housing with the given id has been registered. */
    fun contains(id: String): Boolean = map.containsKey(id)

    /** Returns all registered housing instances as an immutable map. */
    fun all(): Map<String, Housing> = map.toMap()

    /** Removes a housing instance by id. Returns true if it was present. */
    fun remove(id: String): Boolean = map.remove(id) != null
}
