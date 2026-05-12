package world.item.housing

/**
 * Represents a "Cube" - the most basic and cramped housing option in Night City.
 * Typically found in Coffin Hotels.
 */
class CubeHotel(
    id: String,
    name: String,
    value: Int = 5000, // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 500,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 500,
    isRented: Boolean,
    isHQ: Boolean = false,
    maxHQImprovements: Int = 1,
    initialImprovements: MutableList<String>,
    maxOccupancy: Int = 1,
    baseSecurityDV: Int = 9 // Simple Electronic Lock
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
