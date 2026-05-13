package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.Item
import world.item.implementable.Storage
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.Improvement
import world.util.NaturalInt

/**
 * Represents a housing instance in the world. Extends Item to allow it to be part of the world
 * state and economy.
 */
abstract class Housing(
        id: String,
        name: String,
        /** In the context of housing, this is often the full purchase price. */
        value: NaturalInt,
        flavor: String,
        additionalMechanics: MutableList<String>,
        /**
         * The physical size/bulk of the building. By default, this is 2 times the internal
         * storageCapacity.
         */
        size: NaturalInt,
        descriptors: MutableList<String>,
        location: String,

        /**
         * The monthly cost required for rent or the ongoing maintenance of an HQ. If this housing
         * is corporate-owned (implements CorpOwnedHousing), this value should typically be 0 or
         * heavily discounted depending on the contract.
         */
        var monthlyRentOrHQMaintenance: NaturalInt,

        /** Whether the property is currently being rented (true) or is owned (false). */
        var isRented: Boolean,


        /** The base Difficulty Value (DV) required to bypass the property's security systems. */
        var baseSecurityDV: Int,

        /**
         * The Headquarters functionality for this property, if designated as an HQ.
         */
        var hq: HQ?,

        /**
         * The internal volume available for storing items. Defaults to half of the building's
         * physical size.
         */
        override var storageCapacity: NaturalInt = NaturalInt(size.value / 2),

        /** The character who currently owns or leases this property. */
        var owner: Character?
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
    /**
     * The types of improvements allowed in this specific housing category.
     */
    abstract val allowedImprovementTypes: Set<KClass<out Improvement>>

    /**
     * The maximum number of HQ improvements this property can support.
     */
    abstract val maxImprovements: NaturalInt

    /**
     * Converts this housing property into an HQ. If an HQ already exists, does nothing and returns false.
     * @return true if the property was successfully converted, false otherwise.
     */
    fun convertToHQ(): Boolean {
        if (hq != null) return false
        hq = generateNewHQForSelf()
        return true
    }

    /**
     * Creates a new HQ instance configured specifically for this housing type.
     * @return A newly initialized HQ instance.
     */
    protected abstract fun generateNewHQForSelf(): HQ
}
