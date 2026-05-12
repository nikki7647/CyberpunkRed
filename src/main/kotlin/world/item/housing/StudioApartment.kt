package world.item.housing

/**
 * Represents a "Studio Apartment" - a single-room living space with a private kitchen and bathroom.
 * The standard choice for many Solo's and Netrunners in Night City.
 */
class StudioApartment(
    id: String,
    name: String,
    value: Int = 60000, // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 2500,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 1500,
    isRented: Boolean,
    isHQ: Boolean = false,
    maxHQImprovements: Int = 4,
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
