package world.item.housing

import world.item.housing.hq.HQ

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
    maxOccupancy: Int = 5,
    baseSecurityDV: Int = 21, // Expert Security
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
    override fun generateNewHQForSelf(): HQ = HQ(12, emptySet())
}
