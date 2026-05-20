package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Beaverville McMansion" - an enormous suburban estate with multiple floors, 
 * a private helipad, and built-in luxury entertainment systems.
 */
open class BeavervilleMcMansion(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(500000),
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(30000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(10000),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(6),
    baseSecurityDV: Int = 21, // Expert Security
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
    override val maxImprovements: NaturalInt = NaturalInt(11)
}
