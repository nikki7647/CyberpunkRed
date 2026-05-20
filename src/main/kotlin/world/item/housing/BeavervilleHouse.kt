package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Beaverville House" - a single-family home in an exclusive corporate suburb.
 * These are typically granted by corporations to valued employees and are heavily patrolled.
 */
open class BeavervilleHouse(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(200000),
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(12000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(5000),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(5),
    baseSecurityDV: Int = 17, // Private corporate patrols
    owner: Character?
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
    owner = owner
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
    override val maxImprovements: NaturalInt = NaturalInt(7)
}
