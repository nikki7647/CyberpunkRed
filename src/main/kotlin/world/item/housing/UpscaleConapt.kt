package world.item.housing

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
    isHQ: Boolean = false,
    maxHQImprovements: Int = 10,
    initialImprovements: MutableList<String>,
    maxOccupancy: Int = 6,
    baseSecurityDV: Int = 17 // High-Security Biometric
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
    isHQ,
    maxHQImprovements,
    initialImprovements,
    maxOccupancy,
    baseSecurityDV
)
