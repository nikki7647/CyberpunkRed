package world.item.housing

import world.item.housing.hq.HQ

/**
 * Represents an "Upscale Conapt" - a high-end condominium in a secure zone.
 * Features protected parking, often with roof access for air vehicles.
 */
class UpscaleConapt(
    id: String,
    name: String,
    value: Int = 85000,
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: Int = 15000,
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: Int = 7500,
    isRented: Boolean,
    maxOccupancy: Int = 4,
    baseSecurityDV: Int = 17, // High-Security Biometric
    hq: HQ? = null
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
    maxOccupancy,
    baseSecurityDV,
    hq
) {
    override fun generateNewHQForSelf(): HQ = HQ(10, emptySet())
}
