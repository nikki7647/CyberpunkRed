package world.item.housing

import world.item.Item
import world.item.implementable.ImplementableStorage

/**
 * Tiers of housing available in the Cyberpunk RED universe.
 */
enum class HousingCategory {
    CUBE,
    CARGO_CONTAINER,
    STUDIO_APARTMENT,
    TWO_BEDROOM_APARTMENT,
    CORPORATE_CONAPT,
    LUXURY_PENTHOUSE
}

/**
 * Represents a housing instance in the world.
 * Extends Item to allow it to be part of the world state and economy.
 */
abstract class Housing(
    id: String,
    name: String,
    value: Int, // In the context of housing, this is often the purchase price
    descriptionFlavor: String,
    descriptionMechanics: String,
    size: Int,
    isConcealable: Boolean = false,
    tags: MutableSet<String> = mutableSetOf(),
    location: String,
    val category: HousingCategory,
    var monthlyRent: Int?, // null = Owned, 0 = Squatted/Free, >0 = Rented
    val amenities: List<String> = emptyList(),
    val address: String,
    override val storageCapacity: Int
) : Item(
    id,
    name,
    value,
    descriptionFlavor,
    descriptionMechanics,
    size,
    isConcealable,
    tags,
    location
), ImplementableStorage
