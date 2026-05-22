package engine.tool.housing

import engine.tool.GameTool
import world.GameState
import world.item.housing.Housing
import world.item.housing.implementable.CorpOwnedHousing
import world.registry.HousingRegistry
import world.util.NaturalInt

object UpdateHousingTool : GameTool {
    override val name = "update_housing"
    override val description = """
        Updates mutable, housing-local fields on an existing housing object.
        Does not mutate cross-object invariants (owner, tenants, improvements).
        Supports indexed list removals with stale-snapshot protection.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "id" to mapOf(
                "type" to "string",
                "description" to "Housing world ID."
            ),
            "snapshot_token" to mapOf(
                "type" to "string",
                "description" to "Required for any *_remove_indices operation."
            ),

            "name" to mapOf("type" to "string"),
            "flavor" to mapOf("type" to "string"),
            "location" to mapOf("type" to "string"),
            "is_rented" to mapOf("type" to "boolean"),
            "base_security_dv" to mapOf("type" to "integer"),
            "value" to mapOf("type" to "integer", "description" to ">= 0"),
            "monthly_rent_or_maintenance" to mapOf("type" to "integer", "description" to ">= 0"),

            "descriptors_set" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "descriptors_add" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "descriptors_remove_indices" to mapOf("type" to "array", "items" to mapOf("type" to "integer")),

            "additional_mechanics_set" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "additional_mechanics_add" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "additional_mechanics_remove_indices" to mapOf("type" to "array", "items" to mapOf("type" to "integer")),

            "contract_conditions_set" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "contract_conditions_add" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "contract_conditions_remove_indices" to mapOf("type" to "array", "items" to mapOf("type" to "integer"))
        ),
        "required" to listOf("id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val id = args["id"] as? String ?: return "Error: Missing 'id'."
        val housing = HousingRegistry.get(id) ?: return "Error: No housing found with id '$id'."

        return try {
            val plan = buildPlan(args, housing)
            if (!plan.hasChanges()) {
                return "Error: No update fields provided."
            }
            plan.validate(housing)
            val snapshot = HousingSnapshot.capture(housing)
            try {
                val diffSummary = plan.apply(housing)
                val rendered = HousingInfoFormatter.format(housing).text
                "Success: Updated housing '$id'.\n" +
                    "Changed Fields: ${plan.changedFields.joinToString(", ")}\n\n" +
                    "$diffSummary\n\n" +
                    rendered
            } catch (e: Exception) {
                snapshot.restore(housing)
                throw e
            }
        } catch (e: Exception) {
            "Error updating housing '$id': ${e.message}"
        }
    }

    private fun buildPlan(args: Map<String, Any>, housing: Housing): UpdatePlan {
        val scalar = ScalarUpdates()
        val lists = ListUpdates()

        (args["name"] as? String)?.let { scalar.name = it }
        (args["flavor"] as? String)?.let { scalar.flavor = it }
        (args["location"] as? String)?.let { scalar.location = it }
        (args["is_rented"] as? Boolean)?.let { scalar.isRented = it }
        (args["base_security_dv"] as? Number)?.toInt()?.let { scalar.baseSecurityDv = it }
        (args["value"] as? Number)?.toInt()?.let { scalar.value = NaturalInt(it) }
        (args["monthly_rent_or_maintenance"] as? Number)?.toInt()?.let {
            scalar.monthlyRentOrMaintenance = NaturalInt(it)
        }

        lists.descriptorsSet = readStringList(args, "descriptors_set")
        lists.descriptorsAdd = readStringList(args, "descriptors_add")
        lists.descriptorsRemoveIndices = readIntList(args, "descriptors_remove_indices")

        lists.additionalMechanicsSet = readStringList(args, "additional_mechanics_set")
        lists.additionalMechanicsAdd = readStringList(args, "additional_mechanics_add")
        lists.additionalMechanicsRemoveIndices = readIntList(args, "additional_mechanics_remove_indices")

        lists.contractConditionsSet = readStringList(args, "contract_conditions_set")
        lists.contractConditionsAdd = readStringList(args, "contract_conditions_add")
        lists.contractConditionsRemoveIndices = readIntList(args, "contract_conditions_remove_indices")

        val snapshotToken = args["snapshot_token"] as? String
        return UpdatePlan(scalar, lists, snapshotToken, housing)
    }

    private fun readStringList(args: Map<String, Any>, key: String): List<String>? {
        val raw = args[key] ?: return null
        val list = raw as? List<*> ?: throw IllegalArgumentException("'$key' must be an array of strings.")
        return list.map {
            it as? String ?: throw IllegalArgumentException("'$key' must contain only strings.")
        }
    }

    private fun readIntList(args: Map<String, Any>, key: String): List<Int>? {
        val raw = args[key] ?: return null
        val list = raw as? List<*> ?: throw IllegalArgumentException("'$key' must be an array of integers.")
        return list.map {
            (it as? Number)?.toInt()
                ?: throw IllegalArgumentException("'$key' must contain only integers.")
        }
    }

    private class UpdatePlan(
        private val scalar: ScalarUpdates,
        private val lists: ListUpdates,
        private val snapshotToken: String?,
        private val housing: Housing
    ) {
        val changedFields = mutableListOf<String>()

        fun hasChanges(): Boolean {
            return scalar.hasChanges() || lists.hasChanges()
        }

        fun validate(housing: Housing) {
            validateScalar()
            validateListModeConflicts()
            validateCorpOnly()
            validateSnapshotTokenIfNeeded(housing)
            validateIndices()
        }

        fun apply(housing: Housing): String {
            val diffLines = mutableListOf<String>()

            scalar.name?.let {
                housing.name = it
                changedFields.add("name")
            }
            scalar.flavor?.let {
                housing.flavor = it
                changedFields.add("flavor")
            }
            scalar.location?.let {
                housing.location = it
                changedFields.add("location")
            }
            scalar.isRented?.let {
                housing.isRented = it
                changedFields.add("is_rented")
            }
            scalar.baseSecurityDv?.let {
                housing.baseSecurityDV = it
                changedFields.add("base_security_dv")
            }
            scalar.value?.let {
                housing.value = it
                changedFields.add("value")
            }
            scalar.monthlyRentOrMaintenance?.let {
                housing.monthlyRentOrMaintenance = it
                changedFields.add("monthly_rent_or_maintenance")
            }

            applyListChanges(
                label = "Descriptors",
                prefix = "D",
                target = housing.descriptors,
                setValues = lists.descriptorsSet,
                addValues = lists.descriptorsAdd,
                removeIndices = lists.descriptorsRemoveIndices,
                diffLines = diffLines
            )?.let { changedFields.add("descriptors") }

            applyListChanges(
                label = "Additional Mechanics",
                prefix = "M",
                target = housing.additionalMechanics,
                setValues = lists.additionalMechanicsSet,
                addValues = lists.additionalMechanicsAdd,
                removeIndices = lists.additionalMechanicsRemoveIndices,
                diffLines = diffLines
            )?.let { changedFields.add("additional_mechanics") }

            if (housing is CorpOwnedHousing) {
                applyListChanges(
                    label = "Contract Conditions",
                    prefix = "C",
                    target = housing.contractConditions,
                    setValues = lists.contractConditionsSet,
                    addValues = lists.contractConditionsAdd,
                    removeIndices = lists.contractConditionsRemoveIndices,
                    diffLines = diffLines
                )?.let { changedFields.add("contract_conditions") }
            }

            if (diffLines.isEmpty()) {
                return "List Diffs: none"
            }
            return "List Diffs:\n" + diffLines.joinToString("\n")
        }

        private fun applyListChanges(
            label: String,
            prefix: String,
            target: MutableList<String>,
            setValues: List<String>?,
            addValues: List<String>?,
            removeIndices: List<Int>?,
            diffLines: MutableList<String>
        ): Unit? {
            val before = target.toList()
            val removed = mutableListOf<Pair<Int, String>>()

            if (setValues != null) {
                target.clear()
                target.addAll(dedupePreserveOrder(setValues))
            } else {
                val normalizedRemovals = normalizeIndices(removeIndices)
                normalizedRemovals.sortedDescending().forEach { index1Based ->
                    val value = target.removeAt(index1Based - 1)
                    removed.add(index1Based to value)
                }
                dedupePreserveOrder(addValues ?: emptyList()).forEach { value ->
                    if (!target.contains(value)) {
                        target.add(value)
                    }
                }
            }

            val after = target.toList()
            if (before == after) {
                return null
            }

            val addedBySetDiff = after.filter { !before.contains(it) }
            val addedWithIndices = addedBySetDiff.map { value ->
                "${prefix}${after.indexOf(value) + 1}='$value'"
            }
            val removedBySetDiff = if (setValues != null) {
                before.filter { !after.contains(it) }.map { value ->
                    "${prefix}${before.indexOf(value) + 1}='$value'"
                }
            } else {
                removed.sortedByDescending { it.first }.map { (idx, value) ->
                    "${prefix}$idx='$value'"
                }
            }

            val parts = mutableListOf<String>()
            if (removedBySetDiff.isNotEmpty()) {
                parts.add("removed: ${removedBySetDiff.joinToString(", ")}")
            }
            if (addedWithIndices.isNotEmpty()) {
                parts.add("added: ${addedWithIndices.joinToString(", ")}")
            }
            if (parts.isNotEmpty()) {
                diffLines.add("- $label -> ${parts.joinToString(" | ")}")
            }
            return Unit
        }

        private fun validateScalar() {
            scalar.baseSecurityDv?.let {
                require(it >= 0) { "base_security_dv must be >= 0." }
            }
        }

        private fun validateListModeConflicts() {
            validateNoSetMix(
                field = "descriptors",
                setValues = lists.descriptorsSet,
                addValues = lists.descriptorsAdd,
                removeIndices = lists.descriptorsRemoveIndices
            )
            validateNoSetMix(
                field = "additional_mechanics",
                setValues = lists.additionalMechanicsSet,
                addValues = lists.additionalMechanicsAdd,
                removeIndices = lists.additionalMechanicsRemoveIndices
            )
            validateNoSetMix(
                field = "contract_conditions",
                setValues = lists.contractConditionsSet,
                addValues = lists.contractConditionsAdd,
                removeIndices = lists.contractConditionsRemoveIndices
            )
        }

        private fun validateNoSetMix(
            field: String,
            setValues: List<String>?,
            addValues: List<String>?,
            removeIndices: List<Int>?
        ) {
            if (setValues != null && (addValues != null || removeIndices != null)) {
                throw IllegalArgumentException(
                    "'${field}_set' cannot be combined with '${field}_add' or '${field}_remove_indices' in one call."
                )
            }
        }

        private fun validateCorpOnly() {
            val hasContractOps = lists.contractConditionsSet != null ||
                lists.contractConditionsAdd != null ||
                lists.contractConditionsRemoveIndices != null
            if (hasContractOps && housing !is CorpOwnedHousing) {
                throw IllegalArgumentException("contract_conditions_* only valid for corp-owned housing.")
            }
        }

        private fun validateSnapshotTokenIfNeeded(housing: Housing) {
            val needsSnapshot = !lists.descriptorsRemoveIndices.isNullOrEmpty() ||
                !lists.additionalMechanicsRemoveIndices.isNullOrEmpty() ||
                !lists.contractConditionsRemoveIndices.isNullOrEmpty()

            if (!needsSnapshot) return

            require(!snapshotToken.isNullOrBlank()) {
                "snapshot_token is required for *_remove_indices operations."
            }

            val current = HousingInfoFormatter.computeSnapshotToken(housing)
            require(snapshotToken == current) {
                "stale snapshot_token. Re-run get_housing_info and retry with the latest token."
            }
        }

        private fun validateIndices() {
            validateIndexRange("descriptors_remove_indices", lists.descriptorsRemoveIndices, housing.descriptors.size)
            validateIndexRange(
                "additional_mechanics_remove_indices",
                lists.additionalMechanicsRemoveIndices,
                housing.additionalMechanics.size
            )
            if (housing is CorpOwnedHousing) {
                validateIndexRange(
                    "contract_conditions_remove_indices",
                    lists.contractConditionsRemoveIndices,
                    housing.contractConditions.size
                )
            }
        }

        private fun validateIndexRange(field: String, indices: List<Int>?, size: Int) {
            if (indices.isNullOrEmpty()) return
            val invalid = indices.filter { it < 1 || it > size }.distinct().sorted()
            require(invalid.isEmpty()) {
                "$field has invalid indices: ${invalid.joinToString(", ")}. Valid range is 1..$size."
            }
        }

        private fun normalizeIndices(indices: List<Int>?): List<Int> {
            return indices.orEmpty().distinct().sorted()
        }
    }

    private class ScalarUpdates {
        var name: String? = null
        var flavor: String? = null
        var location: String? = null
        var isRented: Boolean? = null
        var baseSecurityDv: Int? = null
        var value: NaturalInt? = null
        var monthlyRentOrMaintenance: NaturalInt? = null

        fun hasChanges(): Boolean {
            return name != null ||
                flavor != null ||
                location != null ||
                isRented != null ||
                baseSecurityDv != null ||
                value != null ||
                monthlyRentOrMaintenance != null
        }
    }

    private class ListUpdates {
        var descriptorsSet: List<String>? = null
        var descriptorsAdd: List<String>? = null
        var descriptorsRemoveIndices: List<Int>? = null

        var additionalMechanicsSet: List<String>? = null
        var additionalMechanicsAdd: List<String>? = null
        var additionalMechanicsRemoveIndices: List<Int>? = null

        var contractConditionsSet: List<String>? = null
        var contractConditionsAdd: List<String>? = null
        var contractConditionsRemoveIndices: List<Int>? = null

        fun hasChanges(): Boolean {
            return descriptorsSet != null ||
                descriptorsAdd != null ||
                descriptorsRemoveIndices != null ||
                additionalMechanicsSet != null ||
                additionalMechanicsAdd != null ||
                additionalMechanicsRemoveIndices != null ||
                contractConditionsSet != null ||
                contractConditionsAdd != null ||
                contractConditionsRemoveIndices != null
        }
    }

    private fun dedupePreserveOrder(values: List<String>): List<String> {
        val seen = linkedSetOf<String>()
        values.forEach { seen.add(it) }
        return seen.toList()
    }

    private data class HousingSnapshot(
        val name: String,
        val flavor: String,
        val location: String,
        val isRented: Boolean,
        val baseSecurityDv: Int,
        val value: NaturalInt,
        val monthlyRentOrMaintenance: NaturalInt,
        val descriptors: List<String>,
        val additionalMechanics: List<String>,
        val contractConditions: List<String>?
    ) {
        fun restore(housing: Housing) {
            housing.name = name
            housing.flavor = flavor
            housing.location = location
            housing.isRented = isRented
            housing.baseSecurityDV = baseSecurityDv
            housing.value = value
            housing.monthlyRentOrMaintenance = monthlyRentOrMaintenance

            housing.descriptors.clear()
            housing.descriptors.addAll(descriptors)

            housing.additionalMechanics.clear()
            housing.additionalMechanics.addAll(additionalMechanics)

            if (housing is CorpOwnedHousing && contractConditions != null) {
                housing.contractConditions.clear()
                housing.contractConditions.addAll(contractConditions)
            }
        }

        companion object {
            fun capture(housing: Housing): HousingSnapshot {
                val contracts = if (housing is CorpOwnedHousing) {
                    housing.contractConditions.toList()
                } else {
                    null
                }
                return HousingSnapshot(
                    name = housing.name,
                    flavor = housing.flavor,
                    location = housing.location,
                    isRented = housing.isRented,
                    baseSecurityDv = housing.baseSecurityDV,
                    value = housing.value,
                    monthlyRentOrMaintenance = housing.monthlyRentOrMaintenance,
                    descriptors = housing.descriptors.toList(),
                    additionalMechanics = housing.additionalMechanics.toList(),
                    contractConditions = contracts
                )
            }
        }
    }
}
