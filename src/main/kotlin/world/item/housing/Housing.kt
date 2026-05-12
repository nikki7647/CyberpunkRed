package world.item.housing

import world.item.Item
import world.item.implementable.Storage

/**
 * Represents a housing instance in the world. Extends Item to allow it to be part of the world
 * state and economy.
 */
abstract class Housing(
        id: String,
        name: String,
        /** In the context of housing, this is often the full purchase price. */
        value: Int,
        flavor: String,
        additionalMechanics: MutableList<String>,
        /**
         * The physical size/bulk of the building. By default, this is 2 times the internal
         * storageCapacity.
         */
        size: Int,
        descriptors: MutableList<String>,
        location: String,

        /**
         * The monthly cost required for rent or the ongoing maintenance of an HQ. If this housing
         * is corporate-owned (implements CorpOwnedHousing), this value should typically be 0 or
         * heavily discounted depending on the contract.
         */
        var monthlyRentOrHQMaintenance: Int,

        /** Whether the property is currently being rented (true) or is owned (false). */
        var isRented: Boolean,

        /** Whether this property is designated as the crew's Headquarters. */
        var isHQ: Boolean,

        /** The maximum number of HQ improvements this property can support. */
        val maxHQImprovements: Int,

        /** Initial list of improvements (used for initialization/loading). */
        initialImprovements: MutableList<String>,

        /**
         * The maximum number of people who can live here comfortably before overcrowding penalties
         * apply.
         */
        var maxOccupancy: Int,

        /** The base Difficulty Value (DV) required to bypass the property's security systems. */
        var baseSecurityDV: Int,

        /**
         * The internal volume available for storing items. Defaults to half of the building's
         * physical size.
         */
        override var storageCapacity: Int = size / 2
) :
        Item(
                id,
                name,
                value,
                flavor,
                additionalMechanics,
                size,
                isConcealable = false,
                descriptors,
                location
        ),
        Storage {

    /** Private backing field for HQ improvements to ensure programmatic validation. */
    private val _hqImprovements: MutableList<String> = initialImprovements

    /** A read-only view of the currently installed HQ improvements. */
    val hqImprovements: List<String>
        get() = _hqImprovements

    /**
     * Adds an improvement to the HQ.
     * @return true if added successfully, false if the maximum capacity has been reached.
     */
    fun addHQImprovement(improvement: String): Boolean {
        if (_hqImprovements.size >= maxHQImprovements) {
            return false
        }
        return _hqImprovements.add(improvement)
    }

    /**
     * Removes an improvement from the HQ.
     * @return true if found and removed, false otherwise.
     */
    fun removeHQImprovement(improvement: String): Boolean {
        return _hqImprovements.remove(improvement)
    }
}
