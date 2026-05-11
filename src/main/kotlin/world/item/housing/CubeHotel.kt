package world.item.housing

/**
 * Represents a "Cube" - the most basic and cramped housing option in Night City.
 * Typically found in Coffin Hotels.
 */
class CubeHotel(
    id: String,
    name: String,
    value: Int = 5000, // Purchase price estimate
    descriptionFlavor: String,
    descriptionMechanics: String = "Provides a place to sleep. No kitchen or bathroom.",
    size: Int = 500,
    tags: MutableSet<String> = mutableSetOf("cramped", "budget"),
    location: String,
    monthlyRent: Int = 500,
    isRented: Boolean,
    amenities: List<String> = listOf("Sleeping Mat", "LED Light"),
    address: String,
    storageCapacity: Int = 500
) : Housing(
    id,
    name,
    value,
    descriptionFlavor,
    descriptionMechanics,
    size,
    tags,
    location,
    monthlyRent,
    isRented,
    amenities,
    address,
    storageCapacity
)
