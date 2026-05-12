package world.item.housing

import world.item.housing.hq.HQ

/**
 * Represents a "Beaverville House" - a single-family home in an exclusive corporate suburb.
 * These are typically granted by corporations to valued employees and are heavily patrolled.
 */
class BeavervilleHouse(
    id: String,
    name: String,
    value: Int = 200000,
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 12000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 5000,
    isRented: Boolean,
    maxOccupancy: Int = 5,
    baseSecurityDV: Int = 17, // Private corporate patrols
    hq: HQ? = null
) : Housing(
    id,
    name,
    value,
    flavor,
    additionalMechanics,
    size,
    descriptors,
    location,
    monthlyRentOrHQMaintenance,
    isRented,
    maxOccupancy,
    baseSecurityDV,
    hq
) {
    override fun generateNewHQForSelf(): HQ = HQ(8, emptySet())
}
