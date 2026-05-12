package world.item.housing

/**
 * Represents a "Beaverville McMansion" - an enormous suburban estate with multiple floors, 
 * a private helipad, and built-in luxury entertainment systems.
 */
class BeavervilleMcMansion(
    id: String,
    name: String,
    value: Int = 500000,
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 30000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 10000,
    isRented: Boolean,
    isHQ: Boolean = false,
    maxHQImprovements: Int = 12,
    initialImprovements: MutableList<String>,
    maxOccupancy: Int = 12,
    baseSecurityDV: Int = 21 // Expert Security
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
