package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.Item
import world.item.implementable.Storage
import world.item.housing.improvement.Improvement
import world.util.NaturalInt
import world.util.PositiveInt
import world.item.housing.implementable.CorpOwnedHousing

/**
 * Represents a housing instance in the world. Extends Item to allow it to be part of the world
 * state and economy.
 *
 * @param id Unique world ID for this housing instance.
 * @param name Display name of the property.
 * @param value Purchase value of the property in Eurobucks.
 * @param flavor Narrative description used by the GM layer.
 * @param additionalMechanics Supplemental rule/mechanic notes attached to this property.
 * @param size Physical size/bulk of the structure.
 * @param descriptors Tags and descriptors used for flavor and filtering.
 * @param location World location label where this property exists.
 * @param maxOccupancy Maximum number of tenant IDs that can be assigned.
 * @param monthlyRentOrMaintenance Monthly rent or ongoing maintenance cost.
 * @param isRented True when this property is currently rented rather than owned.
 * @param baseSecurityDV Base DV to bypass or breach security.
 * @param storageCapacity Total storage volume available for item storage.
 * @param ownerId Owning character ID, or null when unowned/unassigned.
 */
abstract class Housing(
        id: String,
        name: String,
        value: NaturalInt,
        flavor: String,
        additionalMechanics: MutableList<String>,
        size: NaturalInt,
        descriptors: MutableList<String>,
        location: String,
        val maxOccupancy: PositiveInt,
        var monthlyRentOrMaintenance: NaturalInt,
        var isRented: Boolean,
        var baseSecurityDV: Int,
        override val storageCapacity: NaturalInt = NaturalInt(size.value / 2),
        var ownerId: String?
) :
        Item(
                id,
                name,
                value,
                flavor,
                additionalMechanics,
                size,
                isConcealable = false,
                descriptors,
        location
        ),
        Storage {

    /** Private backing field for tenants. */
    private val _tenantIds: MutableSet<String> = mutableSetOf()

    /** A read-only view of the current tenants. */
    val tenantIds: Set<String>
        get() = _tenantIds

    /** Private backing field for storage. */
    private val _storage: MutableSet<Item> = mutableSetOf()

    /** A read-only view of the current stored items. */
    val storage: Set<Item>
        get() = _storage

    /**
     * Checks if this housing instance is corporate-owned.
     */
    fun isCorpOwned(): Boolean = this is CorpOwnedHousing

    /**
     * Calculates the total monthly cost of this housing based on ownership and improvements.
     *
     * Logic:
     * - If the housing is corporate-owned ([CorpOwnedHousing]), it returns the corporate contract cost ([CorpOwnedHousing.monthlyCostCorpOwned]).
     * - If the housing is rented, or if it is fully owned but has installed improvements, it returns the standard [monthlyRentOrMaintenance] cost.
     * - If the housing is fully owned (not rented) and has no improvements, there is no monthly cost (returns 0).
     */
    fun getMonthlyCost(): NaturalInt {
        if (this is CorpOwnedHousing) {
            return this.monthlyCostCorpOwned
        }
        return if (isRented || improvements.isNotEmpty()) {
            monthlyRentOrMaintenance
        } else {
            NaturalInt(0)
        }
    }

    /** Private backing field for improvements. */
    private val _improvements: MutableList<Improvement> = mutableListOf()

    /** A read-only view of the currently installed improvements. */
    val improvements: List<Improvement>
        get() = _improvements

    /**
     * The types of improvements allowed in this specific housing category.
     */
    abstract val allowedImprovementTypes: Set<KClass<out Improvement>>

    /**
     * The maximum number of improvements this property can support.
     */
    abstract val maxImprovements: NaturalInt

    /**
     * Adds an improvement to the housing.
     * @throws IllegalStateException if capacity or duplication restrictions are violated.
     * @throws IllegalArgumentException if the improvement type is not allowed for this housing.
     */
    fun addImprovement(improvement: Improvement) {
        check(_improvements.size < maxImprovements.value) {
            "Cannot add improvement: Housing has reached its maximum capacity of ${maxImprovements.value} improvements."
        }

        check(_improvements.none { it::class == improvement::class }) {
            "Cannot add improvement: This housing already contains a ${improvement::class.simpleName}."
        }

        require(improvement::class in allowedImprovementTypes) {
            "Cannot add improvement: ${improvement::class.simpleName} is not allowed in this type of housing (${this::class.simpleName})."
        }

        _improvements.add(improvement)
    }

    /**
     * Removes an improvement from the housing.
     * @throws IllegalStateException if the improvement was not found.
     */
    fun removeImprovement(improvement: Improvement) {
        check(_improvements.remove(improvement)) {
            "Cannot remove improvement: ${improvement::class.simpleName} was not found in this housing."
        }
    }

    /**
     * Adds a character as a tenant.
     * @throws IllegalStateException if capacity restrictions are violated.
     */
    fun addTenant(character: Character) {
        check(_tenantIds.size < maxOccupancy.value) {
            "Cannot add tenant: Housing has reached its maximum capacity of ${maxOccupancy.value} tenants."
        }
        _tenantIds.add(character.id)
    }

    /**
     * Removes a character from the tenants.
     */
    fun removeTenant(character: Character) {
        _tenantIds.remove(character.id)
    }

    @Deprecated("Use addTenant(character) instead.")
    fun addTenent(characterId: String) {
        check(_tenantIds.size < maxOccupancy.value) {
            "Cannot add tenant: Housing has reached its maximum capacity of ${maxOccupancy.value} tenants."
        }
        _tenantIds.add(characterId)
    }

    @Deprecated("Use removeTenant(character) instead.")
    fun removeTenent(characterId: String) {
        _tenantIds.remove(characterId)
    }

    /**
     * Removes all tenants from the housing.
     */
    fun removeAllTenents() {
        _tenantIds.clear()
    }

    /**
     * Stores an item in the housing.
     * @throws IllegalStateException if the new item exceeds the storage capacity or is already in storage.
     */
    fun storeItem(item: Item) {
        check(!_storage.contains(item)) {
            "Cannot store item: ${item.name} is already in storage."
        }
        val currentSize = _storage.sumOf { it.size.value }
        check(currentSize + item.size.value <= storageCapacity.value) {
            "Cannot store item: Not enough storage capacity. (Current: $currentSize, Item: ${item.size.value}, Capacity: ${storageCapacity.value})"
        }
        _storage.add(item)
    }

    /**
     * Removes an item from storage.
     * @throws IllegalStateException if the item was not found.
     */
    fun removeItem(item: Item) {
        check(_storage.remove(item)) {
            "Cannot remove item: ${item.name} was not found in storage."
        }
    }

    override fun toString(): String {
        val sb = StringBuilder()

        // Header
        sb.appendLine("Housing: \"$name\" [ID: $id]")
        sb.appendLine("Category: ${this::class.simpleName} | Corp-Owned: ${isCorpOwned()}")
        sb.appendLine("Location: $location")
        sb.appendLine("Flavor: $flavor")

        // Ownership & Cost
        sb.appendLine("\n--- Ownership & Cost ---")
        sb.appendLine("Owner ID: ${ownerId ?: "None (unoccupied)"}")
        val statusLabel = if (isRented) "Rented" else "Owned"
        sb.appendLine("Status: $statusLabel | Monthly Rent/Maintenance: ${monthlyRentOrMaintenance.value}eb | Effective Monthly Cost: ${getMonthlyCost().value}eb")
        sb.appendLine("Tenants: ${tenantIds.size} / ${maxOccupancy.value} (max occupancy)")
        sb.appendLine("Tenant IDs: ${if (tenantIds.isEmpty()) "(none)" else tenantIds.joinToString(", ")}")

        if (this is CorpOwnedHousing) {
            sb.appendLine("Corp Monthly Cost: ${monthlyCostCorpOwned.value}eb")
            if (contractConditions.isNotEmpty()) {
                sb.appendLine("Contract Conditions: ${contractConditions.joinToString("; ")}")
            }
        }

        // Physical
        sb.appendLine("\n--- Physical ---")
        sb.appendLine("Purchase Value: ${value.value}eb | Size: ${size.value} | Storage Capacity: ${storageCapacity.value}")
        sb.appendLine("Security DV: $baseSecurityDV")

        // Improvements
        sb.appendLine("\n--- Improvements (${improvements.size} / ${maxImprovements.value} max) ---")
        if (improvements.isEmpty()) {
            sb.appendLine("(none installed)")
        } else {
            improvements.forEachIndexed { i, imp ->
                sb.appendLine("[${i + 1}] ${imp::class.simpleName} (Level ${imp.upgradeLevel.value})")
                sb.appendLine("    Benefit: ${imp.getBenefit()}")
            }
        }

        val remaining = maxImprovements.value - improvements.size
        sb.appendLine("\n--- Available Improvement Slots ---")
        sb.appendLine("Remaining: $remaining slot(s)")
        val allowedNames = allowedImprovementTypes.mapNotNull { it.simpleName }.sorted()
        sb.appendLine("Allowed Types: ${allowedNames.joinToString(", ")}")

        if (descriptors.isNotEmpty()) {
            sb.appendLine("\n--- Descriptors ---")
            sb.appendLine(descriptors.joinToString(", "))
        }

        if (additionalMechanics.isNotEmpty()) {
            sb.appendLine("\n--- Additional Mechanics ---")
            additionalMechanics.forEach { sb.appendLine("- $it") }
        }

        return sb.toString().trim()
    }
}
