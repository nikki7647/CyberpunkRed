package world.item.housing

import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.implementable.SharableHousing
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Luxury Penthouse" - a massive, high-status dwelling at the top of a skyscraper.
 * Includes multiple rooms, custom amenities, and the best security money can buy.
 */
class LuxuryPenthouse(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(600000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(25000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: NaturalInt = NaturalInt(15000),
    isRented: Boolean,
    override var maxOccupancy: PositiveInt = PositiveInt(5),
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
    protected override fun generateNewHQForSelf(): HQ = HQ(this, NaturalInt(12), emptySet(), mutableListOf(), mutableSetOf())
}
