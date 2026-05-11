package world.item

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
class Housing(
    id: String,
    name: String,
    value: Int, // In the context of housing, this is often the purchase price
    descriptionFlavor: String,
    descriptionMechanics: String,
    size: Int,
    weight: Int,
    location: String,
    isConcealable: Boolean = false,
    tags: Set<String> = emptySet(),
    val category: HousingCategory,
    val monthlyRent: Int,
    var isRented: Boolean = true,
    val amenities: List<String> = emptyList(),
    val address: String,
    val storageCapacity: Int,
    var isPaidThisMonth: Boolean = true
) : Item(
    id,
    name,
    value,
    descriptionFlavor,
    descriptionMechanics,
    size,
    weight,
    location,
    isConcealable,
    tags
)
