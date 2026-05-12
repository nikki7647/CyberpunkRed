package world.item.housing

import world.item.housing.hq.HQ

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
    maxOccupancy: Int = 6,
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
