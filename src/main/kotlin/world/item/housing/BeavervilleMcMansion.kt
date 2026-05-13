package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.*
import world.item.housing.implementable.SharableHousing
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Beaverville McMansion" - an enormous suburban estate with multiple floors, 
 * a private helipad, and built-in luxury entertainment systems.
 */
class BeavervilleMcMansion(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(500000),
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(30000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: NaturalInt = NaturalInt(10000),
    isRented: Boolean,
    override var maxOccupancy: PositiveInt = PositiveInt(6),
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
    override val maxImprovements: NaturalInt = NaturalInt(11)

    protected override fun generateNewHQForSelf(): HQ = HQ(this, mutableListOf(), mutableSetOf())
}
