package engine.tool.character

import engine.tool.GameTool
import world.GameState
import world.character.NPCFactory
import world.registry.CharacterRegistry

object CreateNpcTool : GameTool {
    override val name = "create_npc"
    override val description = """
        Creates an NPC object and registers it in the world character registry.
        This tool ONLY instantiates the NPC and stores it — it does NOT assign housing,
        trigger relationship events, or apply downstream world-state side effects.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                "id" to mapOf(
                    "type" to "string",
                    "description" to "Unique world ID, e.g., 'npc_brick_01'"
                ),
                "display_name" to mapOf(
                    "type" to "string",
                    "description" to "NPC display name, e.g., 'Brick Malone'"
                ),
                "location" to mapOf(
                    "type" to "string",
                    "description" to "Current location in Night City"
                ),
                "disposition_to_player" to mapOf(
                    "type" to "integer",
                    "description" to "Optional: relationship score toward player (default 0)"
                ),
                "tags" to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: behavior/routing tags"
                ),
                "is_alive" to mapOf(
                    "type" to "boolean",
                    "description" to "Optional: whether NPC is alive (default true)"
                ),
                "cyberware" to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: installed cyberware IDs"
                ),
                "inventory" to mapOf(
                    "type" to "array",
                    "items" to mapOf("type" to "string"),
                    "description" to "Optional: inventory item IDs"
                ),
                "eddies" to mapOf(
                    "type" to "integer",
                    "description" to "Optional: starting Eurodollar balance (default 0)"
                ),
                "role" to mapOf(
                    "type" to "string",
                    "description" to "Optional role name (for example SOLO, FIXER). Must be paired with role_level."
                ),
                "role_level" to mapOf(
                    "type" to "integer",
                    "description" to "Optional role rank 1..10. Must be paired with role."
                )
            ),
            "required" to listOf("id", "display_name", "location")
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val id = args["id"] as? String ?: return "Error: Missing 'id'."
        val displayName = args["display_name"] as? String ?: return "Error: Missing 'display_name'."
        val location = args["location"] as? String ?: return "Error: Missing 'location'."

        val dispositionToPlayer = (args["disposition_to_player"] as? Number)?.toInt()
        val tags = args["tags"] as? List<String>
        val isAlive = args["is_alive"] as? Boolean
        val cyberware = args["cyberware"] as? List<String>
        val inventory = args["inventory"] as? List<String>
        val eddies = (args["eddies"] as? Number)?.toInt()
        val role = args["role"] as? String
        val roleLevel = (args["role_level"] as? Number)?.toInt()

        if (CharacterRegistry.contains(id)) {
            return "Error: A character with ID '$id' already exists in the world registry."
        }

        return try {
            val npc = NPCFactory.createInstance(
                id = id,
                displayName = displayName,
                location = location,
                dispositionToPlayer = dispositionToPlayer,
                tags = tags,
                isAlive = isAlive,
                cyberware = cyberware,
                inventory = inventory,
                eddies = eddies,
                role = role,
                roleLevel = roleLevel
            )

            CharacterRegistry.register(npc)

            val dispositionValue = npc.dispositionCapability?.dispositionToPlayer?.toString() ?: "(unset)"
            val tagCount = npc.dispositionCapability?.tags?.size?.toString() ?: "(unset)"
            val eddiesValue = npc.eddiesCapability?.eddies?.toString() ?: "(unset)"

            "Success: NPC '$displayName' has been created and registered in the world registry with ID '$id'. " +
            "Location: ${npc.location}, Disposition: $dispositionValue, " +
            "Tags: $tagCount, Eddies: $eddiesValue."
        } catch (e: Exception) {
            "Error creating NPC: ${e.message}"
        }
    }
}
