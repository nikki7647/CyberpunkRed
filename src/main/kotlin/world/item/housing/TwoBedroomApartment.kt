package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.*
import world.item.housing.implementable.SharableHousing
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Two-Bedroom Apartment" - a standard middle-class dwelling in Night City.
 * Offers significantly more space and privacy than a studio or container.
 */
class TwoBedroomApartment(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(100000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(5000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: NaturalInt = NaturalInt(2500),
    isRented: Boolean,
    override val maxOccupancy: PositiveInt = PositiveInt(3),
    baseSecurityDV: Int = 15, // Advanced Electronic Lock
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
        RentReduction::class,
        Medbay::class,
        Garage::class,
        MoraleBoost::class,
        Workstation::class,
        Workshop::class,
        Lockup::class,
        ServerRoom::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(5)

    protected override fun generateNewHQForSelf(): HQ = HQ(this, mutableListOf(), mutableSetOf())
}
