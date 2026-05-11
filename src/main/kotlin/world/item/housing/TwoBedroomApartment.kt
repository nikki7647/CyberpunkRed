package world.item.housing

/**
 * Represents a "Two-Bedroom Apartment" - a standard middle-class dwelling in Night City.
 * Offers significantly more space and privacy than a studio or container.
 */
class TwoBedroomApartment(
    id: String,
    name: String,
    value: Int = 100000, // Purchase price estimate
    descriptionFlavor: String,
    descriptionMechanics: String = "Provides a comfortable living space with two separate bedrooms, a full kitchen, and a private bathroom.",
    size: Int = 5000,
    tags: MutableSet<String>,
    location: String,
    monthlyRent: Int = 2500,
    isRented: Boolean,
    amenities: List<String> = listOf("Full Kitchen", "Private Bathroom", "Living Room", "Large Windows"),
    address: String,
    storageCapacity: Int = 1000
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
