package engine.tool.character

import engine.tool.GameTool
import world.GameState
import world.character.Character
import world.registry.CharacterRegistry

object ListCharactersTool : GameTool {
    override val name = "list_characters"
    override val description = """
        Lists characters currently persisted in world state.
        Optionally filter by a case-insensitive substring match on display name.
    """.trimIndent()

    override fun getParametersSchema(): Map<String, Any> {
        return mapOf(
            "type" to "object",
            "properties" to mapOf(
                "name_contains" to mapOf(
                    "type" to "string",
                    "description" to "Optional case-insensitive substring filter on display name."
                )
            ),
            "required" to listOf<String>()
        )
    }

    override fun execute(args: Map<String, Any>, gameState: GameState): String {
        val nameContains = (args["name_contains"] as? String)?.trim()?.lowercase()

        val matches = CharacterRegistry
            .all()
            .values
            .asSequence()
            .filter { character ->
                nameContains.isNullOrBlank() ||
                    character.displayName.lowercase().contains(nameContains)
            }
            .sortedWith(compareBy<Character> { it.displayName }.thenBy { it.id })
            .toList()

        if (matches.isEmpty()) {
            return if (nameContains.isNullOrBlank()) {
                "No characters found."
            } else {
                "No characters found for name_contains='$nameContains'."
            }
        }

        val sb = StringBuilder()
        sb.appendLine("Characters found: ${matches.size}")
        matches.forEach { character ->
            val typeName = character::class.simpleName ?: "Character"
            sb.appendLine(
                "- id='${character.id}', name='${character.displayName}', type='$typeName', alive=${character.isAlive}"
            )
        }
        return sb.toString().trim()
    }
}
