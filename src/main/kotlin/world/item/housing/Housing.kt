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
 */
abstract class Housing(
        id: String,
        name: String,
        /** In the context of housing, this is often the full purchase price. */
        value: NaturalInt,
        flavor: String,
        additionalMechanics: MutableList<String>,
        /**
         * The physical size/bulk of the building. By default, this is 2 times the internal
         * storageCapacity.
         */
        size: NaturalInt,
        descriptors: MutableList<String>,
        location: String,

        /**
         * The maximum number of people who can live here comfortably before overcrowding penalties
         * apply.
         */
        val maxOccupancy: PositiveInt,

        /**
         * The monthly cost required for rent or the ongoing maintenance of improvements.
         * If the housing is owned (not rented) and has no improvements, the cost is 0.
         * For corporate-owned housing, see `monthlyCostCorpOwned` instead.
         */
        var monthlyRentOrMaintenance: NaturalInt,

        /** Whether the property is currently being rented (true) or is owned (false). */
        var isRented: Boolean,

        /** The base Difficulty Value (DV) required to bypass the property's security systems. */
        var baseSecurityDV: Int,

        /**
         * The internal volume available for storing items. Defaults to half of the building's
         * physical size.
         */
        override val storageCapacity: NaturalInt = NaturalInt(size.value / 2),

        /** The character who currently owns or leases this property. */
        var owner: Character?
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
    private val _tenants: MutableSet<Character> = mutableSetOf()

    /** A read-only view of the current tenants. */
    val tenants: Set<Character>
        get() = _tenants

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
    fun addTenent(character: Character) {
        check(_tenants.size < maxOccupancy.value) {
            "Cannot add tenant: Housing has reached its maximum capacity of ${maxOccupancy.value} tenants."
        }
        _tenants.add(character)
    }

    /**
     * Removes a character from the tenants.
     */
    fun removeTenent(character: Character) {
        _tenants.remove(character)
    }

    /**
     * Removes all tenants from the housing.
     */
    fun removeAllTenents() {
        _tenants.clear()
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
        sb.appendLine("Owner: ${owner?.role ?: "None (unoccupied)"}")
        val statusLabel = if (isRented) "Rented" else "Owned"
        sb.appendLine("Status: $statusLabel | Monthly Rent/Maintenance: ${monthlyRentOrMaintenance.value}eb | Effective Monthly Cost: ${getMonthlyCost().value}eb")
        sb.appendLine("Tenants: ${tenants.size} / ${maxOccupancy.value} (max occupancy)")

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
