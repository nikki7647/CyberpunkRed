package world.item.housing

import kotlin.reflect.KClass
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Cargo Container" - a standard shipping container converted into a living space.
 * A step up from a Cube, providing actual living space.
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
open class CargoContainer(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(40000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(1000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(1000),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(1),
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
        Medbay::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(2)
}
