package world.item.housing

import kotlin.reflect.KClass
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Studio Apartment" - a single-room living space with a private kitchen and bathroom.
 * The standard choice for many Solo's and Netrunners in Night City.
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
open class StudioApartment(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(60000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(2500),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(1500),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(2),
    baseSecurityDV: Int = 13, // Standard Electronic Lock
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
        RentReduction::class,
        Medbay::class,
        Garage::class,
        MoraleBoost::class,
        Workstation::class,
        Workshop::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(3)
}
