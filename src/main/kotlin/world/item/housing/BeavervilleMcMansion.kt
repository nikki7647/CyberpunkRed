package world.item.housing

import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.implementable.SharableHousing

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
    override var maxOccupancy: Int = 6,
    baseSecurityDV: Int = 21, // Expert Security
    hq: HQ? = null,
    override var monthlyRentOrHQMaintenanceContract: String = "Standard Rental Agreement",
    override val tenants: SharableHousing.OccupancySet = SharableHousing.OccupancySet.create({ maxOccupancy })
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
),
    SharableHousing {
    protected override fun generateNewHQForSelf(): HQ = HQ(this, 12, emptySet(), mutableListOf(), mutableSetOf())
}
