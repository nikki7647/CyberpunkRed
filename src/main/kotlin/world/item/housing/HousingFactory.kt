package world.item.housing

import world.item.housing.implementable.CorpOwnedHousing
import world.util.NaturalInt
import world.util.PositiveInt

// =========================================================================
// Corporate-Owned Subclasses to Support isCorpOwned Polymorphism
// =========================================================================

/**
 * Corporate-owned variant of [CubeHotel].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedCubeHotel(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : CubeHotel(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [CargoContainer].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedCargoContainer(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : CargoContainer(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [StudioApartment].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedStudioApartment(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : StudioApartment(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [TwoBedroomApartment].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedTwoBedroomApartment(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : TwoBedroomApartment(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [UpscaleConapt].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedUpscaleConapt(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : UpscaleConapt(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [LuxuryPenthouse].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedLuxuryPenthouse(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : LuxuryPenthouse(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [BeavervilleHouse].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedBeavervilleHouse(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : BeavervilleHouse(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

/**
 * Corporate-owned variant of [BeavervilleMcMansion].
 *
 * @param id Unique world ID.
 * @param name Property display name.
 * @param value Purchase value.
 * @param flavor Narrative flavor text.
 * @param additionalMechanics Supplemental mechanics notes.
 * @param size Physical size value.
 * @param descriptors Descriptor tags.
 * @param location World location label.
 * @param monthlyRentOrMaintenance Base monthly recurring cost.
 * @param isRented Whether the property is currently rented.
 * @param maxOccupancy Maximum tenant capacity.
 * @param baseSecurityDV Base security DV.
 * @param ownerId Owning character ID, or null when unassigned.
 * @param monthlyCostCorpOwned Corporate contract monthly cost.
 * @param contractConditions Corporate contract conditions.
 */
class CorpOwnedBeavervilleMcMansion(
    id: String, name: String, value: NaturalInt, flavor: String, additionalMechanics: MutableList<String>,
    size: NaturalInt, descriptors: MutableList<String>, location: String, monthlyRentOrMaintenance: NaturalInt,
    isRented: Boolean, maxOccupancy: PositiveInt, baseSecurityDV: Int, ownerId: String?,
    override val monthlyCostCorpOwned: NaturalInt,
    override val contractConditions: MutableList<String>
) : BeavervilleMcMansion(id, name, value, flavor, additionalMechanics, size, descriptors, location, monthlyRentOrMaintenance, isRented, maxOccupancy, baseSecurityDV, ownerId), CorpOwnedHousing

// =========================================================================
// Central Factory
// =========================================================================

/**
 * Factory for creating housing instances from template categories, with optional overrides.
 */
object HousingFactory {

    /**
     * Baseline numeric profile for a housing template category.
     *
     * @param baseValue Default purchase value.
     * @param baseSize Default physical size.
     * @param baseRent Default monthly rent or maintenance.
     * @param baseOccupancy Default max occupancy.
     * @param baseSecurityDV Default security DV.
     */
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
        return profiles.keys.map { category ->
            val instance = createInstance(
                category = category,
                id = "metadata_temp",
                name = "Temp",
                flavor = "Temp",
                descriptors = listOf(),
                location = "Temp",
                isRented = true,
                ownerId = null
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
     * Does NOT register it anywhere — callers are responsible for registration (e.g., HousingRegistry).
     *
     * @param category Template category name (for example, `CubeHotel`).
     * @param id Unique world ID for the created housing.
     * @param name Property display name.
     * @param flavor Narrative flavor text.
     * @param descriptors Descriptor tags for flavor/filtering.
     * @param location World location label.
     * @param isRented Whether the housing is currently rented.
     * @param ownerId Owning character ID, or null when unassigned.
     * @param value Optional purchase value override.
     * @param size Optional physical size override.
     * @param monthlyRentOrMaintenance Optional monthly cost override.
     * @param maxOccupancy Optional max occupancy override.
     * @param baseSecurityDV Optional security DV override.
     * @param additionalMechanics Optional supplemental mechanics notes.
     * @param isCorpOwned Whether to construct a corporate-owned variant.
     * @param monthlyCostCorpOwned Optional corporate monthly cost override.
     * @param contractConditions Optional corporate contract conditions.
     * @return Concrete [Housing] instance matching [category] and options.
     */
    fun createInstance(
        category: String,
        id: String,
        name: String,
        flavor: String,
        descriptors: List<String>,
        location: String,
        isRented: Boolean,
        ownerId: String?,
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
                "CubeHotel"            -> CorpOwnedCubeHotel(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "CargoContainer"       -> CorpOwnedCargoContainer(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "StudioApartment"      -> CorpOwnedStudioApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "TwoBedroomApartment"  -> CorpOwnedTwoBedroomApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "UpscaleConapt"        -> CorpOwnedUpscaleConapt(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "LuxuryPenthouse"      -> CorpOwnedLuxuryPenthouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "BeavervilleHouse"     -> CorpOwnedBeavervilleHouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                "BeavervilleMcMansion" -> CorpOwnedBeavervilleMcMansion(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId, resolvedCorpRent, resolvedCorpConditions)
                else -> throw IllegalArgumentException("Unknown corporate category: $category")
            }
        } else {
            return when (category) {
                "CubeHotel"            -> CubeHotel(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "CargoContainer"       -> CargoContainer(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "StudioApartment"      -> StudioApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "TwoBedroomApartment"  -> TwoBedroomApartment(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "UpscaleConapt"        -> UpscaleConapt(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "LuxuryPenthouse"      -> LuxuryPenthouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "BeavervilleHouse"     -> BeavervilleHouse(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                "BeavervilleMcMansion" -> BeavervilleMcMansion(id, name, resolvedValue, flavor, resolvedMechanics, resolvedSize, resolvedDescriptors, location, resolvedRent, isRented, resolvedOccupancy, resolvedSecurity, ownerId)
                else -> throw IllegalArgumentException("Unknown category: $category")
            }
        }
    }
}
