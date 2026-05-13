package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.*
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
    override val maxOccupancy: PositiveInt = PositiveInt(5),
    baseSecurityDV: Int = 21, // Expert Security
    hq: HQ? = null,
    owner: Character?,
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
    hq,
    owner = owner
),
    SharableHousing {
    override val allowedImprovementTypes: Set<KClass<out Improvement>> = setOf(
        EvidenceWall::class,
        Garage::class,
        Lockup::class,
        Lounge::class,
        Medbay::class,
        MoraleBoost::class,
        RentReduction::class,
        ServerRoom::class,
        TrainingArea::class,
        Workshop::class,
        Workstation::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(12)

    protected override fun generateNewHQForSelf(): HQ = HQ(this, mutableListOf(), mutableSetOf())
}
