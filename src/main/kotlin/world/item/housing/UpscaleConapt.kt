package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.*
import world.item.housing.implementable.SharableHousing
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents an "Upscale Conapt" - a high-end condominium in a secure zone.
 * Features protected parking, often with roof access for air vehicles.
 */
class UpscaleConapt(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(85000),
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(15000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: NaturalInt = NaturalInt(7500),
    isRented: Boolean,
    override val maxOccupancy: PositiveInt = PositiveInt(4),
    baseSecurityDV: Int = 17, // High-Security Biometric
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
    override val maxImprovements: NaturalInt = NaturalInt(9)

    protected override fun generateNewHQForSelf(): HQ = HQ(this, mutableListOf(), mutableSetOf())
}
