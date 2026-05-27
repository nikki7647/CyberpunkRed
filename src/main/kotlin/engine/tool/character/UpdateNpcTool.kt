package engine.tool.character

import engine.tool.ToolResultCode

import engine.tool.GameTool
import engine.tool.ToolResult
import world.GameState
import world.character.NPC
import world.character.capability.CyberwareCapability
import world.character.capability.DispositionCapability
import world.character.capability.EddiesCapability
import world.character.capability.InventoryCapability
import world.character.capability.RoleCapability
import world.character.role.Role
import world.character.role.RoleRank
import world.character.role.RoleType
import world.registry.CharacterRegistry

object UpdateNpcTool : GameTool {
    override val name = "update_npc"
    override val description = """
        Updates mutable NPC fields and NPC-local capabilities on an existing NPC.
        Supports list set/add/remove updates, eddies set/change operations, and role/rank assignment.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "id" to mapOf("type" to "string", "description" to "NPC world ID."),
            "display_name" to mapOf("type" to "string"),
            "location" to mapOf("type" to "string"),
            "is_alive" to mapOf("type" to "boolean"),
            "disposition_to_player" to mapOf("type" to "integer"),
            "disposition_tags_set" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "disposition_tags_add" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "disposition_tags_remove_indices" to mapOf("type" to "array", "items" to mapOf("type" to "integer")),
            "cyberware_set" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "cyberware_add" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "cyberware_remove_indices" to mapOf("type" to "array", "items" to mapOf("type" to "integer")),
            "inventory_set" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "inventory_add" to mapOf("type" to "array", "items" to mapOf("type" to "string")),
            "inventory_remove_indices" to mapOf("type" to "array", "items" to mapOf("type" to "integer")),
            "eddies_set" to mapOf("type" to "integer"),
            "eddies_change" to mapOf("type" to "integer"),
            "role" to mapOf("type" to "string", "description" to "Role name (for example SOLO, FIXER)."),
            "role_level" to mapOf("type" to "integer", "description" to "Role rank 1..10.")
        ),
        "required" to listOf("id")
    )

    override fun execute(args: Map<String, Any>, gameState: GameState): ToolResult {
        val id = args["id"] as? String ?: return ToolResult.Failure("Missing 'id'.", ToolResultCode.VALIDATION_ERROR)
        val character = CharacterRegistry.get(id) ?: return ToolResult.Failure("No character found with id '$id'.", ToolResultCode.NOT_FOUND)
        val npc = character as? NPC ?: return ToolResult.Failure("Character '$id' is not an NPC.", ToolResultCode.VALIDATION_ERROR)

        return try {
            val plan = buildPlan(args)
            if (!plan.hasChanges()) {
                return ToolResult.Failure("No update fields provided.", ToolResultCode.VALIDATION_ERROR)
            }
            plan.validate(npc)
            val summary = plan.apply(npc)
            ToolResult.Success("Updated NPC '$id'. $summary")
        } catch (e: Exception) {
            ToolResult.Failure("Error updating npc '$id': ${e.message}", ToolResultCode.INTERNAL_ERROR)
        }
    }

    private fun buildPlan(args: Map<String, Any>): UpdatePlan {
        val scalar = ScalarUpdates(
            displayName = args["display_name"] as? String,
            location = args["location"] as? String,
            isAlive = args["is_alive"] as? Boolean,
            dispositionToPlayer = (args["disposition_to_player"] as? Number)?.toInt(),
            eddiesSet = (args["eddies_set"] as? Number)?.toInt(),
            eddiesChange = (args["eddies_change"] as? Number)?.toInt(),
            role = args["role"] as? String,
            roleLevel = (args["role_level"] as? Number)?.toInt()
        )

        val lists = ListUpdates(
            dispositionTagsSet = readStringList(args, "disposition_tags_set"),
            dispositionTagsAdd = readStringList(args, "disposition_tags_add"),
            dispositionTagsRemoveIndices = readIntList(args, "disposition_tags_remove_indices"),
            cyberwareSet = readStringList(args, "cyberware_set"),
            cyberwareAdd = readStringList(args, "cyberware_add"),
            cyberwareRemoveIndices = readIntList(args, "cyberware_remove_indices"),
            inventorySet = readStringList(args, "inventory_set"),
            inventoryAdd = readStringList(args, "inventory_add"),
            inventoryRemoveIndices = readIntList(args, "inventory_remove_indices")
        )

        return UpdatePlan(scalar, lists)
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
            (it as? Number)?.toInt() ?: throw IllegalArgumentException("'$key' must contain only integers.")
        }
    }

    private data class ScalarUpdates(
        val displayName: String?,
        val location: String?,
        val isAlive: Boolean?,
        val dispositionToPlayer: Int?,
        val eddiesSet: Int?,
        val eddiesChange: Int?,
        val role: String?,
        val roleLevel: Int?
    ) {
        fun hasChanges(): Boolean {
            return displayName != null || location != null || isAlive != null || dispositionToPlayer != null ||
                eddiesSet != null || eddiesChange != null || role != null || roleLevel != null
        }
    }

    private data class ListUpdates(
        val dispositionTagsSet: List<String>?,
        val dispositionTagsAdd: List<String>?,
        val dispositionTagsRemoveIndices: List<Int>?,
        val cyberwareSet: List<String>?,
        val cyberwareAdd: List<String>?,
        val cyberwareRemoveIndices: List<Int>?,
        val inventorySet: List<String>?,
        val inventoryAdd: List<String>?,
        val inventoryRemoveIndices: List<Int>?
    ) {
        fun hasChanges(): Boolean {
            return dispositionTagsSet != null || dispositionTagsAdd != null || dispositionTagsRemoveIndices != null ||
                cyberwareSet != null || cyberwareAdd != null || cyberwareRemoveIndices != null ||
                inventorySet != null || inventoryAdd != null || inventoryRemoveIndices != null
        }
    }

    private class UpdatePlan(
        private val scalar: ScalarUpdates,
        private val lists: ListUpdates
    ) {
        fun hasChanges(): Boolean = scalar.hasChanges() || lists.hasChanges()

        fun validate(npc: NPC) {
            if (scalar.eddiesSet != null && scalar.eddiesChange != null) {
                throw IllegalArgumentException("'eddies_set' cannot be combined with 'eddies_change' in one call.")
            }
            if ((scalar.role == null) != (scalar.roleLevel == null)) {
                throw IllegalArgumentException("'role' and 'role_level' must be provided together.")
            }
            validateNoSetMix("disposition_tags", lists.dispositionTagsSet, lists.dispositionTagsAdd, lists.dispositionTagsRemoveIndices)
            validateNoSetMix("cyberware", lists.cyberwareSet, lists.cyberwareAdd, lists.cyberwareRemoveIndices)
            validateNoSetMix("inventory", lists.inventorySet, lists.inventoryAdd, lists.inventoryRemoveIndices)

            validateIndexRange("disposition_tags_remove_indices", lists.dispositionTagsRemoveIndices, npc.dispositionCapability?.tags?.size ?: 0)
            validateIndexRange("cyberware_remove_indices", lists.cyberwareRemoveIndices, npc.cyberwareCapability?.installed?.size ?: 0)
            validateIndexRange("inventory_remove_indices", lists.inventoryRemoveIndices, npc.inventoryCapability?.inventory?.size ?: 0)
        }

        fun apply(npc: NPC): String {
            val changed = mutableListOf<String>()

            scalar.displayName?.let {
                npc.displayName = it
                changed.add("display_name")
            }
            scalar.location?.let {
                npc.location = it
                changed.add("location")
            }
            scalar.isAlive?.let {
                npc.isAlive = it
                changed.add("is_alive")
            }
            scalar.dispositionToPlayer?.let {
                val capability = npc.dispositionCapability ?: DispositionCapability(npc).also { created ->
                    npc.dispositionCapability = created
                }
                capability.dispositionToPlayer = it
                changed.add("disposition_to_player")
            }
            if (scalar.eddiesSet != null || scalar.eddiesChange != null) {
                val capability = npc.eddiesCapability ?: EddiesCapability(npc).also { created ->
                    npc.eddiesCapability = created
                }
                if (scalar.eddiesSet != null) {
                    capability.eddies = scalar.eddiesSet
                    changed.add("eddies_set")
                } else if (scalar.eddiesChange != null) {
                    capability.eddies += scalar.eddiesChange
                    changed.add("eddies_change")
                }
            }
            if (scalar.role != null && scalar.roleLevel != null) {
                val roleType = RoleType.fromString(scalar.role)
                    ?: throw IllegalArgumentException("Unknown role type '${scalar.role}'.")
                val roleCapability = npc.roleCapability ?: RoleCapability(
                    character = npc,
                    role = Role(roleType, RoleRank(scalar.roleLevel))
                ).also { created ->
                    npc.roleCapability = created
                }
                roleCapability.role = Role(roleType, RoleRank(scalar.roleLevel))
                changed.add("role")
                changed.add("role_level")
            }

            applyStringList(
                target = (npc.dispositionCapability ?: DispositionCapability(npc).also { npc.dispositionCapability = it }).tags,
                setValues = lists.dispositionTagsSet,
                addValues = lists.dispositionTagsAdd,
                removeIndices = lists.dispositionTagsRemoveIndices
            )?.let { changed.add("disposition_tags") }

            applyStringList(
                target = (npc.cyberwareCapability ?: CyberwareCapability(npc).also { npc.cyberwareCapability = it }).installed,
                setValues = lists.cyberwareSet,
                addValues = lists.cyberwareAdd,
                removeIndices = lists.cyberwareRemoveIndices
            )?.let { changed.add("cyberware") }

            applyStringList(
                target = (npc.inventoryCapability ?: InventoryCapability(npc).also { npc.inventoryCapability = it }).inventory,
                setValues = lists.inventorySet,
                addValues = lists.inventoryAdd,
                removeIndices = lists.inventoryRemoveIndices
            )?.let { changed.add("inventory") }

            return "Changed fields: ${changed.distinct().joinToString(", ")}"
        }

        private fun applyStringList(
            target: MutableCollection<String>,
            setValues: List<String>?,
            addValues: List<String>?,
            removeIndices: List<Int>?
        ): Unit? {
            val mutable = target.toMutableList()
            val before = mutable.toList()

            if (setValues != null) {
                mutable.clear()
                mutable.addAll(dedupePreserveOrder(setValues))
            } else {
                normalizeIndices(removeIndices).sortedDescending().forEach { index1Based ->
                    mutable.removeAt(index1Based - 1)
                }
                dedupePreserveOrder(addValues ?: emptyList()).forEach { value ->
                    if (!mutable.contains(value)) {
                        mutable.add(value)
                    }
                }
            }

            if (before == mutable) return null

            target.clear()
            target.addAll(mutable)
            return Unit
        }

        private fun validateNoSetMix(field: String, setValues: List<String>?, addValues: List<String>?, removeIndices: List<Int>?) {
            if (setValues != null && (addValues != null || removeIndices != null)) {
                throw IllegalArgumentException("'${field}_set' cannot be combined with '${field}_add' or '${field}_remove_indices' in one call.")
            }
        }

        private fun validateIndexRange(field: String, indices: List<Int>?, size: Int) {
            if (indices.isNullOrEmpty()) return
            val invalid = indices.filter { it < 1 || it > size }.distinct().sorted()
            require(invalid.isEmpty()) {
                "$field has invalid indices: ${invalid.joinToString(", ")}. Valid range is 1..$size."
            }
        }

        private fun normalizeIndices(indices: List<Int>?): List<Int> = indices.orEmpty().distinct().sorted()

        private fun dedupePreserveOrder(values: List<String>): List<String> {
            val seen = linkedSetOf<String>()
            values.forEach { seen.add(it) }
            return seen.toList()
        }
    }
}



