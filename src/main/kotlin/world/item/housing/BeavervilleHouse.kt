package world.item.housing

import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.implementable.SharableHousing

/**
 * Represents a "Beaverville House" - a single-family home in an exclusive corporate suburb.
 * These are typically granted by corporations to valued employees and are heavily patrolled.
 */
class BeavervilleHouse(
    id: String,
    name: String,
    value: Int = 200000,
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 12000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 5000,
    isRented: Boolean,
    override var maxOccupancy: Int = 5,
    baseSecurityDV: Int = 17, // Private corporate patrols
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
    protected override fun generateNewHQForSelf(): HQ = HQ(this, 8, emptySet(), mutableListOf(), mutableSetOf())
}
