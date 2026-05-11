package world.item.housing

/**
 * Represents a "Cube" - the most basic and cramped housing option in Night City.
 * Typically found in Coffin Hotels.
 */
class Cube(
    id: String,
    name: String = "Coffin Cube",
    value: Int = 5000, // Purchase price estimate
    descriptionFlavor: String = "A cramped 3x3x6 box with just enough room to lie down.",
    descriptionMechanics: String = "Provides a place to sleep. No kitchen or bathroom.",
    size: Int = 1,
    tags: MutableSet<String> = mutableSetOf("cramped", "budget"),
    location: String,
    monthlyRent: Int = 500,
    isRented: Boolean = true,
    amenities: List<String> = listOf("Sleeping Mat", "LED Light"),
    address: String,
    storageCapacity: Int = 1
) : Housing(
    id,
    name,
    value,
    descriptionFlavor,
    descriptionMechanics,
    size,
    tags,
    location,
    HousingCategory.CUBE,
    monthlyRent,
    isRented,
    amenities,
    address,
    storageCapacity
)
