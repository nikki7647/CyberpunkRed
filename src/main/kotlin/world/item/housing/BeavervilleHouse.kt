package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.*
import world.item.housing.implementable.SharableHousing
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Beaverville House" - a single-family home in an exclusive corporate suburb.
 * These are typically granted by corporations to valued employees and are heavily patrolled.
 */
class BeavervilleHouse(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(200000),
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(12000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: NaturalInt = NaturalInt(5000),
    isRented: Boolean,
    override var maxOccupancy: PositiveInt = PositiveInt(5),
    baseSecurityDV: Int = 17, // Private corporate patrols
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
    override val maxImprovements: NaturalInt = NaturalInt(7)

    protected override fun generateNewHQForSelf(): HQ = HQ(this, mutableListOf(), mutableSetOf())
}
