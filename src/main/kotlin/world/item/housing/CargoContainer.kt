package world.item.housing

import world.item.housing.hq.HQ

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
    var maxOccupancy: Int = 1,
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
    baseSecurityDV,
    hq
) {
    protected override fun generateNewHQForSelf(): HQ = HQ(this, 3, emptySet(), mutableListOf(), mutableSetOf())
}
