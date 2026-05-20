package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Cargo Container" - a standard shipping container converted into a living space.
 * A step up from a Cube, providing actual living space.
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
        RentReduction::class,
        Medbay::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(2)
}
