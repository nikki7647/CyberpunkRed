# Implementation Plan: Engine-First Housing Creation & Discovery (Revised & Aligned)

This plan implements two tools and one supporting data structure:

1. **`get_housing_templates`** — Metadata discovery across all 8 housing subclasses.
2. **`create_housing`** — Instantiates a `Housing` object and registers it in the global `HousingKeyMap`. **Does NOT transfer ownership or deduct Eddies.** A housing object exists in the world independent of whether anyone owns it.
3. **`HousingKeyMap`** — A globally accessible `object` in the `world` package that maps housing IDs to their `Housing` instances.

> **Note**: Ownership transfer (deducting Eddies, adding to player inventory) is intentionally **out of scope** for this plan. That belongs in a future dedicated tool (e.g., `purchase_housing` or `assign_housing`).

---

## User Review Required

> [!IMPORTANT]
> - **Separation of Concerns**: `create_housing` is now purely a world-building tool. It places a housing object into the world — like a GM setting up a location. Whether the player ever buys it is irrelevant at creation time.
> - **Global Housing Registry**: A new `HousingKeyMap.kt` singleton in the `world` package stores all instantiated `Housing` objects. This is the authoritative runtime registry for all housing in the world.
> - **Zero GameState Changes**: No fields added to `GameState.kt`. The `HousingKeyMap` is a standalone global object.
> - **Polymorphic Corporate Support**: Factory defines `CorpOwned*` subclasses for each category to resolve JVM single-inheritance constraints.

---

## Proposed Changes

### Supporting Registry

#### [NEW] [HousingKeyMap.kt](file:///c:/Users/david/Desktop/CyberpunkRedDM/src/main/kotlin/world/HousingKeyMap.kt)

A globally accessible singleton that maps housing `id` strings to their `Housing` instances. All housing creation routes through this map. Future tools (e.g., `purchase_housing`) can look up instances here to transfer ownership.

```kotlin
package world

import world.item.housing.Housing

/**
 * Global registry of all Housing instances that exist in the world.
 * Key: the housing's unique ID string (e.g., "rusty_container_01")
 * Value: the Housing instance itself.
 *
 * This map is the authoritative runtime source for all created housing.
 * Ownership, tenancy, and other state changes operate on instances retrieved from here.
 */
object HousingKeyMap {

    private val map: MutableMap<String, Housing> = mutableMapOf()

    /** Registers a new housing instance. Throws if the ID is already taken. */
    fun register(housing: Housing) {
        require(!map.containsKey(housing.id)) {
            "HousingKeyMap: A housing instance with id '${housing.id}' is already registered."
        }
        map[housing.id] = housing
    }

    /** Returns the Housing instance for the given id, or null if not found. */
    fun get(id: String): Housing? = map[id]

    /** Returns true if a housing with the given id has been registered. */
    fun contains(id: String): Boolean = map.containsKey(id)

    /** Returns all registered housing instances as an immutable map. */
    fun all(): Map<String, Housing> = map.toMap()

    /** Removes a housing instance by id. Returns true if it was present. */
    fun remove(id: String): Boolean = map.remove(id) != null
}
```

---

### Core Factory Layer

#### [NEW] [HousingFactory.kt](file:///c:/Users/david/Desktop/CyberpunkRedDM/src/main/kotlin/world/item/housing/HousingFactory.kt)

Manages instantiation of all 8 housing subclasses with full constructor overrides. Does **not** interact with the player or `GameState` in any way — it just builds the object.

```kotlin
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
        val mockOwner = world.character.Character()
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

        val resolvedValue     = NaturalInt(value ?: profile.baseValue)
        val resolvedSize      = NaturalInt(size ?: profile.baseSize)
        val resolvedRent      = NaturalInt(monthlyRentOrMaintenance ?: profile.baseRent)
        val resolvedOccupancy = PositiveInt(maxOccupancy ?: profile.baseOccupancy)
        val resolvedSecurity  = baseSecurityDV ?: profile.baseSecurityDV
        val resolvedMechanics = additionalMechanics.toMutableList()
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
```

---

### Tooling Layer

#### [NEW] [GetHousingTemplatesTool.kt](file:///c:/Users/david/Desktop/CyberpunkRedDM/src/main/kotlin/engine/tool/housing/GetHousingTemplatesTool.kt)

```kotlin
package engine.tool.housing

import engine.tool.GameTool
import world.GameState
import world.item.housing.HousingFactory

object GetHousingTemplatesTool : GameTool {
    override val name = "get_housing_templates"
    override val description = "Retrieves all registered housing templates with their baseline mechanical profiles and restrictions."

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to emptyMap<String, Any>()
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        return try {
            val metadata = HousingFactory.getTemplatesMetadata()
            "Success: Available Housing Templates:\n" + metadata.joinToString("\n") { map ->
                "- ${map["category"]}: Price=${map["purchasePrice"]}eb, Size=${map["size"]}, " +
                "Rent=${map["monthlyRentOrMaintenance"]}eb, Occupancy=${map["maxOccupancy"]}, " +
                "SecurityDV=${map["baseSecurityDV"]}, MaxImprovements=${map["maxImprovements"]}, " +
                "Allowed=${map["allowedImprovements"]}"
            }
        } catch (e: Exception) {
            "Error querying templates: ${e.message}"
        }
    }
}
```

---

#### [NEW] [CreateHousingTool.kt](file:///c:/Users/david/Desktop/CyberpunkRedDM/src/main/kotlin/engine/tool/housing/CreateHousingTool.kt)

Creates a `Housing` object and registers it in `HousingKeyMap`. **This tool does NOT deduct Eddies, does NOT touch player inventory, and does NOT transfer ownership.** A housing can be created to represent any property in the world — a location the player drives past, a safehouse someone else owns, or a listing the player wants to buy. Ownership is handled by a future dedicated tool.

```kotlin
package engine.tool.housing

import engine.tool.GameTool
import world.GameState
import world.HousingKeyMap
import world.item.housing.HousingFactory

object CreateHousingTool : GameTool {
    override val name = "create_housing"
    override val description = """
        Creates a Housing object and registers it in the world housing registry (HousingKeyMap).
        This tool ONLY instantiates the property — it does NOT transfer ownership, deduct Eddies,
        or add anything to the player's inventory. Use a separate ownership tool for that.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                // Required narrative fields
                "id"       to mapOf("type" to "string",  "description" to "Unique world ID, e.g., 'rusty_container_01'"),
                "category" to mapOf("type" to "string",  "description" to "Template category, e.g., 'CargoContainer'"),
                "name"     to mapOf("type" to "string",  "description" to "Narrative name, e.g., 'The Stack-Nest'"),
                "flavor"   to mapOf("type" to "string",  "description" to "Sensory description of the property"),
                "descriptors" to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Aesthetic or environmental tags"
                ),
                "location"  to mapOf("type" to "string",  "description" to "Location in Night City"),
                "is_rented" to mapOf("type" to "boolean", "description" to "True if the property is a rental; false if purchasable outright"),

                // Optional constructor overrides (1:1 with Housing fields)
                "value"                     to mapOf("type" to "integer", "description" to "Optional: override purchase price in Eurobucks"),
                "size"                      to mapOf("type" to "integer", "description" to "Optional: override physical size"),
                "monthly_rent_or_maintenance" to mapOf("type" to "integer", "description" to "Optional: override monthly rent or maintenance cost"),
                "max_occupancy"             to mapOf("type" to "integer", "description" to "Optional: override max occupancy"),
                "base_security_dv"          to mapOf("type" to "integer", "description" to "Optional: override security DV"),
                "additional_mechanics"      to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: custom mechanic/rule strings"
                ),

                // Optional corporate configuration
                "is_corp_owned"           to mapOf("type" to "boolean", "description" to "Optional: true if this property is corp-sponsored"),
                "monthly_cost_corp_owned" to mapOf("type" to "integer", "description" to "Optional: monthly cost under the corporate contract"),
                "contract_conditions"     to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: narrative obligations/conditions of the corporate contract"
                )
            ),
            "required" to listOf("id", "category", "name", "flavor", "descriptors", "location", "is_rented")
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val id       = args["id"]       as? String  ?: return "Error: Missing 'id'."
        val category = args["category"] as? String  ?: return "Error: Missing 'category'."
        val name     = args["name"]     as? String  ?: return "Error: Missing 'name'."
        val flavor   = args["flavor"]   as? String  ?: return "Error: Missing 'flavor'."
        val location = args["location"] as? String  ?: return "Error: Missing 'location'."
        val isRented = args["is_rented"] as? Boolean ?: return "Error: Missing 'is_rented'."
        val descriptors = args["descriptors"] as? List<String> ?: listOf()

        // Optional constructor overrides
        val valueOverride    = (args["value"] as? Number)?.toInt()
        val sizeOverride     = (args["size"] as? Number)?.toInt()
        val rentOverride     = (args["monthly_rent_or_maintenance"] as? Number)?.toInt()
        val occupancyOverride = (args["max_occupancy"] as? Number)?.toInt()
        val securityOverride = (args["base_security_dv"] as? Number)?.toInt()
        val additionalMechanics = args["additional_mechanics"] as? List<String> ?: listOf()

        // Optional corporate configuration
        val isCorpOwned        = args["is_corp_owned"] as? Boolean ?: false
        val corpCostOverride   = (args["monthly_cost_corp_owned"] as? Number)?.toInt()
        val contractConditions = args["contract_conditions"] as? List<String> ?: listOf()

        // Prevent duplicate IDs in the world registry
        if (HousingKeyMap.contains(id)) {
            return "Error: A housing with ID '$id' already exists in the world registry."
        }

        return try {
            val housing = HousingFactory.createInstance(
                category              = category,
                id                    = id,
                name                  = name,
                flavor                = flavor,
                descriptors           = descriptors,
                location              = location,
                isRented              = isRented,
                owner                 = null, // No owner at creation time
                value                 = valueOverride,
                size                  = sizeOverride,
                monthlyRentOrMaintenance = rentOverride,
                maxOccupancy          = occupancyOverride,
                baseSecurityDV        = securityOverride,
                additionalMechanics   = additionalMechanics,
                isCorpOwned           = isCorpOwned,
                monthlyCostCorpOwned  = corpCostOverride,
                contractConditions    = contractConditions
            )

            // Register the new housing object in the global world registry
            HousingKeyMap.register(housing)

            val corpFlag = if (isCorpOwned) " [Corporate-Owned]" else ""
            "Success: Housing '$name' ($category)$corpFlag has been created and registered in the world registry with ID '$id'. " +
            "Value: ${housing.value.value}eb, Rent: ${housing.monthlyRentOrMaintenance.value}eb/month, " +
            "Security DV: ${housing.baseSecurityDV}, Occupancy: ${housing.maxOccupancy.value}. " +
            "No ownership has been assigned. Use a dedicated ownership tool to transfer this property to a character."
        } catch (e: Exception) {
            "Error creating housing: ${e.message}"
        }
    }
}
```

---

#### [NEW] [HousingToolCategory.kt](file:///c:/Users/david/Desktop/CyberpunkRedDM/src/main/kotlin/engine/tool/housing/HousingToolCategory.kt)

```kotlin
package engine.tool.housing

import engine.tool.GameTool
import engine.tool.ToolCategory

object HousingToolCategory : ToolCategory {
    override val tools: List<GameTool> = listOf(
        GetHousingTemplatesTool,
        CreateHousingTool
    )

    override fun getFunctionDeclarations(): List<Map<String, Any>> {
        return tools.map { it.getDeclaration() }
    }
}
```

---

#### [MODIFY] [ToolRegistry.kt](file:///c:/Users/david/Desktop/CyberpunkRedDM/src/main/kotlin/engine/tool/ToolRegistry.kt)

```diff
 package engine.tool

 import engine.tool.skill.SkillToolCategory
+import engine.tool.housing.HousingToolCategory

 object ToolRegistry {
     private val categories: List<ToolCategory> = listOf(
-        SkillToolCategory
+        SkillToolCategory,
+        HousingToolCategory
     )

     private val toolsByName: Map<String, GameTool> = categories
```

---

## Future Work (Out of Scope for This Plan)

A future `purchase_housing` (or `assign_housing`) tool should:
- Look up a housing by ID from `HousingKeyMap.get(id)`
- Validate and deduct Eddies from the character
- Set `hou