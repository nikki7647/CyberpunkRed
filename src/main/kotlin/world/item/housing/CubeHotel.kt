package world.item.housing

import kotlin.reflect.KClass
import world.item.housing.improvement.EvidenceWall
import world.item.housing.improvement.Improvement
import world.item.housing.improvement.RentReduction
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Cube" - the most basic and cramped housing option in Night City.
 * Typically found in Coffin Hotels.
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
open class CubeHotel(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(5000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(500),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(500),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(1),
    baseSecurityDV: Int = 9, // Simple Electronic Lock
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
        RentReduction::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(1)
}
