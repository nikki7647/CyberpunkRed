package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Luxury Penthouse" - a massive, high-status dwelling at the top of a skyscraper.
 * Includes multiple rooms, custom amenities, and the best security money can buy.
 */
open class LuxuryPenthouse(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(600000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(25000),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrMaintenance: NaturalInt = NaturalInt(15000),
    isRented: Boolean,
    maxOccupancy: PositiveInt = PositiveInt(5),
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
    override val maxImprovements: NaturalInt = NaturalInt(12)
}
