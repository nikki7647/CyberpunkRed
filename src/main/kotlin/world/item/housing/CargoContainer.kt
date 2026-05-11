package world.item.housing

/**
 * Represents a "Cargo Container" - a standard shipping container converted into a living space.
 * A step up from a Cube, providing actual living space.
 */
class CargoContainer(
    id: String,
    name: String,
    value: Int = 40000, // Purchase price estimate
    descriptionFlavor: String,
    descriptionMechanics: String = "Provides basic living space with a kitchenette and a compact shower/toilet unit.",
    size: Int = 1000,
    tags: MutableSet<String>,
    location: String,
    monthlyRent: Int = 1000,
    isRented: Boolean,
    amenities: List<String> = listOf("Kitchenette", "Chemical Toilet", "Compact Shower"),
    address: String,
    storageCapacity: Int = 400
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
