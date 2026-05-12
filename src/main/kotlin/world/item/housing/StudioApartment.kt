package world.item.housing

import world.item.housing.hq.HQ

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
    maxOccupancy: Int = 2,
    baseSecurityDV: Int = 13, // Standard Electronic Lock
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
    override fun generateNewHQForSelf(): HQ = HQ(4, emptySet())
}
