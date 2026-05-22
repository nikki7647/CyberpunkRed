package world.item.housing

import kotlin.reflect.KClass
import world.item.housing.improvement.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Luxury Penthouse" - a massive, high-status dwelling at the top of a skyscraper.
 * Includes multiple rooms, custom amenities, and the best security money can buy.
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
    override val maxImprovements: NaturalInt = NaturalInt(12)
}
