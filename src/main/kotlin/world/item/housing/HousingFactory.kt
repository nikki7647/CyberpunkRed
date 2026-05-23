package world.item.housing

import world.item.housing.corpOwnership.CorpOwnership
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Factory for creating housing instances from template categories, with optional overrides.
 */
object HousingFactory {

    /**
     * Baseline numeric profile for a housing template category.
     */
    data class HousingProfile(
        val baseValue: Int,
        val baseSize: Int,
        val baseRent: Int,
        val baseOccupancy: Int,
        val baseSecurityDV: Int
    )

    private val profiles: Map<String, HousingProfile> = mapOf(
        "CubeHotel" to HousingProfile(5000, 500, 500, 1, 9),
        "CargoContainer" to HousingProfile(40000, 1000, 1000, 1, 13),
        "StudioApartment" to HousingProfile(60000, 2500, 1500, 2, 13),
        "TwoBedroomApartment" to HousingProfile(100000, 5000, 2500, 3, 15),
        "UpscaleConapt" to HousingProfile(85000, 15000, 7500, 4, 17),
        "LuxuryPenthouse" to HousingProfile(600000, 25000, 15000, 5, 21),
        "BeavervilleHouse" to HousingProfile(200000, 12000, 5000, 5, 17),
        "BeavervilleMcMansion" to HousingProfile(500000, 30000, 10000, 6, 21)
    )

    /** Returns baseline metadata for all registered housing categories. */
    fun getTemplatesMetadata(): List<Map<String, Any>> {
        return profiles.keys.map { category ->
            val instance = createInstance(
                category = category,
                id = "metadata_temp",
                name = "Temp",
                flavor = "Temp",
                descriptors = listOf(),
                location = "Temp",
                isRented = true
            )
            mapOf(
                "category" to category,
                "purchasePrice" to instance.value.value,
                "size" to instance.size.value,
                "monthlyRentOrMaintenance" to instance.monthlyRentOrMaintenance.value,
                "maxOccupancy" to instance.maxOccupancy.value,
                "baseSecurityDV" to instance.baseSecurityDV,
                "maxImprovements" to instance.maxImprovements.value,
                "allowedImprovements" to instance.allowedImprovementTypes.map { it.simpleName ?: "Unknown" }
            )
        }
    }

    /**
     * Constructs a Housing subclass instance.
     * Does NOT register it anywhere — callers are responsible for registration (e.g., HousingRegistry).
     */
    fun createInstance(
        category: String,
        id: String,
        name: String,
        flavor: String,
        descriptors: List<String>,
        location: String,
        isRented: Boolean,
        value: Int? = null,
        size: Int? = null,
        monthlyRentOrMaintenance: Int? = null,
        maxOccupancy: Int? = null,
        baseSecurityDV: Int? = null,
        additionalMechanics: List<String> = listOf(),
        isCorpOwned: Boolean = false,
        monthlyCostCorpOwned: Int? = null,
        contractConditions: List<String> = listOf()
    ): Housing {
        val profile = profiles[category]
            ?: throw IllegalArgumentException("'$category' is not a registered Housing template.")

        val resolvedValue = NaturalInt(value ?: profile.baseValue)
        val resolvedSize = NaturalInt(size ?: profile.baseSize)
        val resolvedRent = NaturalInt(monthlyRentOrMaintenance ?: profile.baseRent)
        val resolvedOccupancy = PositiveInt(maxOccupancy ?: profile.baseOccupancy)
        val resolvedSecurity = baseSecurityDV ?: profile.baseSecurityDV
        val resolvedMechanics = additionalMechanics.toMutableList()
        val resolvedDescriptors = descriptors.toMutableList()

        val housing = when (category) {
            "CubeHotel" -> CubeHotel(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "CargoContainer" -> CargoContainer(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "StudioApartment" -> StudioApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "TwoBedroomApartment" -> TwoBedroomApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "UpscaleConapt" -> UpscaleConapt(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "LuxuryPenthouse" -> LuxuryPenthouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "BeavervilleHouse" -> BeavervilleHouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            "BeavervilleMcMansion" -> BeavervilleMcMansion(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity)
            else -> throw IllegalArgumentException("Unknown category: $category")
        }

        if (isCorpOwned) {
            val corpOwnership = CorpOwnership(
                contractConditions = contractConditions.toMutableList()
            )
            if (monthlyCostCorpOwned != null) {
                corpOwnership.monthlyCost = NaturalInt(monthlyCostCorpOwned)
            }
            housing.corpOwnership = corpOwnership
        }

        return housing
    }
}
