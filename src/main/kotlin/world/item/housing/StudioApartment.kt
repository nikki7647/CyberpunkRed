package world.item.housing

import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.implementable.SharableHousing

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
    override var maxOccupancy: Int = 2,
    baseSecurityDV: Int = 13, // Standard Electronic Lock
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
    protected override fun generateNewHQForSelf(): HQ = HQ(this, 4, emptySet(), mutableListOf(), mutableSetOf())
}
