package world.item.housing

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
    isHQ: Boolean = false,
    maxHQImprovements: Int = 8,
    initialImprovements: MutableList<String>,
    maxOccupancy: Int = 6,
    baseSecurityDV: Int = 17 // Private corporate patrols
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
    isHQ,
    maxHQImprovements,
    initialImprovements,
    maxOccupancy,
    baseSecurityDV
)
