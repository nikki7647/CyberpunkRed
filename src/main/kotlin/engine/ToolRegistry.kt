package engine

object ToolRegistry {

    /**
     * Returns the list of tool definitions for the Gemini API.
     * These follow the Google Gemini Function Calling schema.
     */
    fun getToolDefinitions(): List<Map<String, Any>> {
        return listOf(
            mapOf(
                "functionDeclarations" to listOf(
                    mapOf(
                        "name" to "roll_skill",
                        "description" to "Triggers a standard skill check against a Difficulty Value (DV). Use this when the player attempts a trained task.",
                        "parameters" to mapOf(
                            "type" to "object",
                            "properties" to mapOf(
                                "skill_name" to mapOf(
                                    "type" to "string",
                                    "description" to "The exact lowercase name of the skill (e.g., 'persuasion', 'athletics')."
                                ),
                                "dv" to mapOf(
                                    "type" to "number",
                                    "description" to "The Target Number to beat (e.g., 13, 15, 17)."
                                )
                            ),
                            "required" to listOf("skill_name", "dv")
                        )
                    ),
                    mapOf(
                        "name" to "roll_stat",
                        "description" to "Triggers a raw stat check against a DV. Use this only when no specific skill applies.",
                        "parameters" to mapOf(
                            "type" to "object",
                            "properties" to mapOf(
                                "stat_name" to mapOf(
                                    "type" to "string",
                                    "description" to "The name of the stat (INT, REF, DEX, TECH, COOL, WILL, MOVE, BODY, EMP)."
                                ),
                                "dv" to mapOf(
                                    "type" to "number",
                                    "description" to "The Target Number to beat."
                                )
                            ),
                            "required" to listOf("stat_name", "dv")
                        )
                    ),
                    mapOf(
                        "name" to "contested_roll",
                        "description" to "Triggers a roll where the player's skill is contested by an NPC's skill.",
                        "parameters" to mapOf(
                            "type" to "object",
                            "properties" to mapOf(
                                "player_skill" to mapOf(
                                    "type" to "string",
                                    "description" to "The skill the player is using."
                                ),
                                "npc_skill" to mapOf(
                                    "type" to "string",
                                    "description" to "The skill the NPC is using to counter."
                                ),
                                "npc_base" to mapOf(
                                    "type" to "number",
                                    "description" to "The NPC's base modifier (Stat + Skill) for this check."
                                )
                            ),
                            "required" to listOf("player_skill", "npc_skill", "npc_base")
                        )
                    ),
                    mapOf(
                        "name" to "propose_skill_choices",
                        "description" to "Presents the player with multiple different skill approaches to a situation. Suspends narration until the player chooses.",
                        "parameters" to mapOf(
                            "type" to "object",
                            "properties" to mapOf(
                                "choices" to mapOf(
                                    "type" to "array",
                                    "items" to mapOf(
                                        "type" to "object",
                                        "properties" to mapOf(
                                            "id" to mapOf("type" to "number"),
                                            "skill" to mapOf("type" to "string"),
                                            "dv" to mapOf("type" to "number"),
                                            "desc" to mapOf("type" to "string", "description" to "Narrative description of this specific approach.")
                                        ),
                                        "required" to listOf("id", "skill", "dv", "desc")
                                    )
                                )
                            ),
                            "required" to listOf("choices")
                        )
                    )
                )
            )
        )
    }
}
