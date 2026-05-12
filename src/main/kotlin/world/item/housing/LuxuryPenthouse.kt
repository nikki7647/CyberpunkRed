package world.item.housing

/**
 * Represents a "Luxury Penthouse" - a massive, high-status dwelling at the top of a skyscraper.
 * Includes multiple rooms, custom amenities, and the best security money can buy.
 */
class LuxuryPenthouse(
    id: String,
    name: String,
    value: Int = 600000, // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 25000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 15000,
    isRented: Boolean,
    isHQ: Boolean = false,
    maxHQImprovements: Int = 12,
    initialImprovements: MutableList<String>,
    maxOccupancy: Int = 10,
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
