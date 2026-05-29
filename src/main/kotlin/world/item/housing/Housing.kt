package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.Item
import world.item.implementable.Storage
import world.item.housing.improvement.HQ
import world.item.housing.corpOwnership.CorpOwnership
import world.item.housing.improvement.Improvement
import utils.NaturalInt
import utils.PositiveInt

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
 * @param baseSecurityDV Base DV to bypass or breach security.
 * @param storageCapacity Total storage volume available for item storage.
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
        var baseSecurityDV: Int,
        override val storageCapacity: NaturalInt = NaturalInt(size.value / 2)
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

    /** Current owning character, if assigned. */
    var owner: Character? = null
    /** Corporate ownership contract details, or null when not corp-owned. */
    var corpOwnership: CorpOwnership? = null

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
    fun isCorpOwned(): Boolean = corpOwnership != null

    /**
     * Calculates the total monthly cost of this housing based on ownership and improvements.
     *
     * Logic:
     * - If the housing is corporate-owned, it returns the corporate contract monthly cost.
     * - If the housing is rented, or if it is fully owned but has installed improvements, it returns the standard [monthlyRentOrMaintenance] cost.
     * - If the housing is fully owned (not rented) and has no improvements, there is no monthly cost (returns 0).
     */
    fun getMonthlyCost(): NaturalInt {
        val baseCost = corpOwnership?.monthlyCost ?: if (owner == null || HQ != null) {
            monthlyRentOrMaintenance
        } else {
            NaturalInt(0)
        }

        val tenantCount = if (tenants.isEmpty()) 1 else tenants.size

        return NaturalInt(baseCost.value / tenantCount)
    }

    /** Improvement container. Null means no improvements are installed. */
    var HQ: HQ? = null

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
        val improvementList = ensureHQ().improvements

        check(improvementList.size < maxImprovements.value) {
            "Cannot add improvement: Housing has reached its maximum capacity of ${maxImprovements.value} improvements."
        }

        check(improvementList.none { it::class == improvement::class }) {
            "Cannot add improvement: This housing already contains a ${improvement::class.simpleName}."
        }

        require(improvement::class in allowedImprovementTypes) {
            "Cannot add improvement: ${improvement::class.simpleName} is not allowed in this type of housing (${this::class.simpleName})."
        }

        improvementList.add(improvement)
    }

    /**
     * Removes an improvement from the housing.
     * @throws IllegalStateException if the improvement was not found.
     */
    fun removeImprovement(improvement: Improvement) {
        val improvementList = HQ?.improvements
            ?: throw IllegalStateException("Cannot remove improvement: no improvements are installed in this housing.")

        check(improvementList.remove(improvement)) {
            "Cannot remove improvement: ${improvement::class.simpleName} was not found in this housing."
        }

        if (improvementList.isEmpty()) {
            HQ = null
        }
    }

    private fun ensureHQ(): HQ {
        val current = HQ
        if (current != null) return current
        val created = world.item.housing.improvement.HQ()
        HQ = created
        return created
    }

    /**
     * Adds a character as a tenant.
     * @throws IllegalStateException if capacity restrictions are violated.
     */
    fun addTenant(character: Character) {
        check(_tenants.size < maxOccupancy.value) {
            "Cannot add tenant: Housing has reached its maximum capacity of ${maxOccupancy.value} tenants."
        }
        _tenants.add(character)
    }

    /**
     * Removes a character from the tenants.
     */
    fun removeTenant(character: Character) {
        _tenants.remove(character)
    }

    @Deprecated("Use addTenant(character) instead.")
    fun addTenent(characterId: String) {
        throw UnsupportedOperationException(
            "addTenent(characterId) is unsupported. Resolve Character via CharacterRegistry and call addTenant(character)."
        )
    }

    @Deprecated("Use removeTenant(character) instead.")
    fun removeTenent(characterId: String) {
        throw UnsupportedOperationException(
            "removeTenent(characterId) is unsupported. Resolve Character via CharacterRegistry and call removeTenant(character)."
        )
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
    // TODO: Implement dedicated tools for storeItem() once Item is more fully fleshed out.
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
    // TODO: Implement dedicated tools for removeItem() once Item is more fully fleshed out.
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
        val currentOwner = owner
        val currentCorpOwnership = corpOwnership
        val ownerLabel = when {
            currentCorpOwnership != null -> "Corporation"
            currentOwner != null -> currentOwner.id
            else -> "Unspecified"
        }
        sb.appendLine("Owner: $ownerLabel")
        currentCorpOwnership?.contractConditions
            ?.takeIf { it.isNotEmpty() }
            ?.let { sb.appendLine("Contract Conditions: ${it.joinToString("; ")}") }
        val statusLabel = when {
            currentCorpOwnership != null -> "Corp-owned"
            currentOwner == null -> "Rented"
            else -> "Owned"
        }
        val monthlyText = when {
            currentCorpOwnership != null -> "Monthly cost under corp: ${currentCorpOwnership.monthlyCost.value}eb"
            currentOwner == null -> "Monthly Rent: ${monthlyRentOrMaintenance.value}eb"
            HQ != null -> "Monthly Maintenance: ${monthlyRentOrMaintenance.value}eb"
            else -> "No monthly cost"
        }
        sb.appendLine("Status: $statusLabel | $monthlyText")
        val hasMonthlyCharge = currentCorpOwnership != null || currentOwner == null || HQ != null
        if (hasMonthlyCharge && tenants.size > 1) {
            val splitPrefix = when {
                currentCorpOwnership != null -> "Cost under corp"
                currentOwner == null -> "Rent"
                else -> "Maintenance"
            }
            sb.appendLine("$splitPrefix divided equally among tenants.")
        }
        sb.appendLine("Tenants: ${tenants.size} / ${maxOccupancy.value} (max occupancy)")
        sb.appendLine("Tenant IDs: ${if (tenants.isEmpty()) "(none)" else tenants.joinToString(", ") { it.id }}")
        if (tenants.size > 1) {
            sb.appendLine("Each tenant pays ${getMonthlyCost().value}eb monthly.")
        }

        // Physical
        sb.appendLine("\n--- Physical ---")
        sb.appendLine("Purchase Value: ${value.value}eb | Size: ${size.value} | Storage Capacity: ${storageCapacity.value}")
        sb.appendLine("Security DV: $baseSecurityDV")

        val improvementList = HQ?.improvements ?: emptyList()

        // Improvements (only show when HQ exists)
        HQ?.let {
            sb.appendLine("\n--- Improvements (${improvementList.size} / ${maxImprovements.value} max) ---")
            if (improvementList.isEmpty()) {
                sb.appendLine("(none installed)")
            } else {
                improvementList.forEachIndexed { i, imp ->
                    sb.appendLine("[${i + 1}] ${imp::class.simpleName} (Level ${imp.upgradeLevel.value})")
                    sb.appendLine("    Benefit: ${imp.getBenefit()}")
                }
            }

        }

        val remaining = maxImprovements.value - improvementList.size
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
