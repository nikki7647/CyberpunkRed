package world.item.housing

import kotlin.reflect.KClass
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Two-Bedroom Apartment" - a standard middle-class dwelling in Night City.
 * Offers significantly more space and privacy than a studio or container.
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
open class TwoBedroomApartment(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(100000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(5000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(2500),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(3),
    baseSecurityDV: Int = 15, // Advanced Electronic Lock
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
        Workshop::class,
        Lockup::class,
        ServerRoom::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(5)
}
