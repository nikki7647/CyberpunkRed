package world.item.housing

import world.character.Character
import world.item.housing.implementable.CorpOwnedHousing
import world.util.NaturalInt
import world.util.PositiveInt

// =========================================================================
// Corporate-Owned Subclasses to Support isCorpOwned Polymorphism
// =========================================================================

class CorpOwnedCubeHotel(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : CubeHotel(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedCargoContainer(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : CargoContainer(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedStudioApartment(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : StudioApartment(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedTwoBedroomApartment(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : TwoBedroomApartment(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedUpscaleConapt(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : UpscaleConapt(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedLuxuryPenthouse(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : LuxuryPenthouse(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedBeavervilleHouse(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : BeavervilleHouse(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

class CorpOwnedBeavervilleMcMansion(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, owner: Character?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : BeavervilleMcMansion(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, owner), CorpOwnedHousing

// =========================================================================
// Central Factory
// =========================================================================

object HousingFactory {

    data class HousingProfile(
        val baseValue: Int,
        val baseSize: Int,
        val baseRent: Int,
        val baseOccupancy: Int,
        val baseSecurityDV: Int
    )

    private val profiles: Map<String, HousingProfile> = mapOf(
        "CubeHotel"            to HousingProfile(5000,   500,   500,   1, 9),
        "CargoContainer"       to HousingProfile(40000,  1000,  1000,  1, 13),
        "StudioApartment"      to HousingProfile(60000,  2500,  1500,  2, 13),
        "TwoBedroomApartment"  to HousingProfile(100000, 5000,  2500,  3, 15),
        "UpscaleConapt"        to HousingProfile(85000,  15000, 7500,  4, 17),
        "LuxuryPenthouse"      to HousingProfile(600000, 25000, 15000, 5, 21),
        "BeavervilleHouse"     to HousingProfile(200000, 12000, 5000,  5, 17),
        "BeavervilleMcMansion" to HousingProfile(500000, 30000, 10000, 6, 21)
    )

    /** Returns baseline metadata for all registered housing categories. */
    fun getTemplatesMetadata(): List<Map<String, Any>> {
        val mockOwner = Character()
        return profiles.keys.map { category ->
            val instance = createInstance(
                category = category,
                id = "metadata_temp",
                name = "Temp",
                flavor = "Temp",
                descriptors = listOf(),
                location = "Temp",
                isRented = true,
                owner = mockOwner
            )
            mapOf(
                "category"                 to category,
                "purchasePrice"            to instance.value.value,
                "size"                     to instance.size.value,
                "monthlyRentOrMaintenance" to instance.monthlyRentOrMaintenance.value,
                "maxOccupancy"             to instance.maxOccupancy.value,
                "baseSecurityDV"           to instance.baseSecurityDV,
                "maxImprovements"          to instance.maxImprovements.value,
                "allowedImprovements"      to instance.allowedImprovementTypes.map { it.simpleName ?: "Unknown" }
            )
        }
    }

    /**
     * Constructs a Housing subclass instance.
     * Does NOT register it anywhere — callers are responsible for registration (e.g., HousingKeyMap).
     */
    fun createInstance(
        category: String,
        id: String,
        name: String,
        flavor: String,
        descriptors: List<String>,
        location: String,
        isRented: Boolean,
        owner: Character?,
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

        val resolvedValue       = NaturalInt(value ?: profile.baseValue)
        val resolvedSize        = NaturalInt(size ?: profile.baseSize)
        val resolvedRent        = NaturalInt(monthlyRentOrMaintenance ?: profile.baseRent)
        val resolvedOccupancy   = PositiveInt(maxOccupancy ?: profile.baseOccupancy)
        val resolvedSecurity    = baseSecurityDV ?: profile.baseSecurityDV
        val resolvedMechanics   = additionalMechanics.toMutableList()
        val resolvedDescriptors = descriptors.toMutableList()

        if (isCorpOwned) {
            val resolvedCorpRent       = NaturalInt(monthlyCostCorpOwned ?: resolvedRent.value)
            val resolvedCorpConditions = contractConditions.toMutableList()
            return when (category) {
                "CubeHotel"            -> CorpOwnedCubeHotel(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "CargoContainer"       -> CorpOwnedCargoContainer(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "StudioApartment"      -> CorpOwnedStudioApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "TwoBedroomApartment"  -> CorpOwnedTwoBedroomApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "UpscaleConapt"        -> CorpOwnedUpscaleConapt(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "LuxuryPenthouse"      -> CorpOwnedLuxuryPenthouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "BeavervilleHouse"     -> CorpOwnedBeavervilleHouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                "BeavervilleMcMansion" -> CorpOwnedBeavervilleMcMansion(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner, resolvedCorpRent, resolvedCorpConditions)
                else -> throw IllegalArgumentException("Unknown corporate category: $category")
            }
        } else {
            return when (category) {
                "CubeHotel"            -> CubeHotel(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "CargoContainer"       -> CargoContainer(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "StudioApartment"      -> StudioApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "TwoBedroomApartment"  -> TwoBedroomApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "UpscaleConapt"        -> UpscaleConapt(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "LuxuryPenthouse"      -> LuxuryPenthouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "BeavervilleHouse"     -> BeavervilleHouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                "BeavervilleMcMansion" -> BeavervilleMcMansion(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, owner)
                else -> throw IllegalArgumentException("Unknown category: $category")
            }
        }
    }
}
