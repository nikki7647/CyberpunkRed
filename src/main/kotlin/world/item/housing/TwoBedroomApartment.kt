package world.item.housing

import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.implementable.SharableHousing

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
    override var maxOccupancy: Int = 3,
    baseSecurityDV: Int = 15, // Advanced Electronic Lock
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
    protected override fun generateNewHQForSelf(): HQ = HQ(this, 6, emptySet(), mutableListOf(), mutableSetOf())
}
