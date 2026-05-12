package world.item.housing

import world.item.housing.hq.HQ

/**
 * Represents a "Two-Bedroom Apartment" - a standard middle-class dwelling in Night City.
 * Offers significantly more space and privacy than a studio or container.
 */
class TwoBedroomApartment(
    id: String,
    name: String,
    value: Int = 100000, // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 5000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 2500,
    isRented: Boolean,
    maxOccupancy: Int = 3,
    baseSecurityDV: Int = 15, // Advanced Electronic Lock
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
    override fun generateNewHQForSelf(): HQ = HQ(6, emptySet())
}
