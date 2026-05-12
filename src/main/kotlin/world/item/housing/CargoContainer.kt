package world.item.housing

/**
 * Represents a "Cargo Container" - a standard shipping container converted into a living space.
 * A step up from a Cube, providing actual living space.
 */
class CargoContainer(
    id: String,
    name: String,
    value: Int = 40000, // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 1000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 1000,
    isRented: Boolean,
    isHQ: Boolean = false,
    maxHQImprovements: Int = 3,
    initialImprovements: MutableList<String>,
    maxOccupancy: Int = 2,
    baseSecurityDV: Int = 13 // Standard Electronic Lock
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
