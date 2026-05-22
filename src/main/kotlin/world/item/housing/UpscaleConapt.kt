package world.item.housing

import kotlin.reflect.KClass
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents an "Upscale Conapt" - a high-end condominium in a secure zone.
 * Features protected parking, often with roof access for air vehicles.
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 */
open class UpscaleConapt(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(85000),
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(15000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(7500),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(4),
    baseSecurityDV: Int = 17, // High-Security Biometric
    ownerId: String?
) : Housing(
    id,
    name,
    value,
    flavor,
    additionalMechanics,
    size,
    descriptors,
    location,
    maxOccupancy,
    monthlyRentOrMaintenance,
    isRented,
    baseSecurityDV,
    ownerId = ownerId
) {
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
}
