package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Two-Bedroom Apartment" - a standard middle-class dwelling in Night City.
 * Offers significantly more space and privacy than a studio or container.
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
