package world.item.housing

import world.character.Character
import world.item.housing.hq.HQ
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
    override var maxOccupancy: PositiveInt = PositiveInt(4),
    baseSecurityDV: Int = 17, // High-Security Biometric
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
    protected override fun generateNewHQForSelf(): HQ = HQ(this, NaturalInt(10), emptySet(), mutableListOf(), mutableSetOf())
}
