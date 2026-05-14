package engine

import world.GameState
import world.PurchaseRequest
import world.SkillChoice
import world.character.Skill
import world.character.Stat
import world.character.HazardType
import world.character.CyberwareCategory
import world.item.ItemDatabase
import world.item.CyberwareStats
import utils.DiceRollUtil
import kotlin.math.max
import kotlin.math.min

class StateManager {
    companion object {
        fun extractAndUpdateState(
                responseText: String,
                gameState: GameState
        ): Pair<String, String?> {
            var cleanText = responseText
            var systemPrompt: String? = null

            // 1. Equip Armor
            val armorRegex = Regex("\\[EQUIP_ARMOR:\\s*(.+?)\\]")
            armorRegex.findAll(cleanText).forEach { match ->
                val armorName = match.groupValues[1].trim()
                val armorStats = ItemDatabase.armorStats[armorName]
                if (armorStats != null) {
                    gameState.player.equippedArmor = armorName
                    if (!gameState.player.inventory.contains(armorName)) {
                        gameState.player.inventory.add(armorName)
                    }
                    println(
                            "\n[System] Equipped Armor: $armorName " +
                                    "(Effective SP: ${gameState.player.armorSP})"
                    )
                } else {
                    println("\n[System Warning] Unknown Armor: $armorName. Not equipped.")
                }
                cleanText = cleanText.replace(match.value, "")
            }

            val unequipArmorRegex = Regex("\\[UNEQUIP_ARMOR\\]")
            unequipArmorRegex.findAll(cleanText).forEach { match ->
                gameState.player.equippedArmor = null
                println(
                        "\n[System] Unequipped Armor. " +
                                "(Effective SP drops to ${gameState.player.armorSP})"
                )
                cleanText = cleanText.replace(match.value, "")
            }

            // 2. Install Cyberware
            val cyberRegex = Regex("\\[INSTALL_CYBERWARE:\\s*(.+?)\\]")
            cyberRegex.findAll(cleanText).forEach { match ->
                val cyberName = match.groupValues[1].trim()
                val (canInstall, reason) = gameState.player.canInstallCyberware(cyberName)

                if (canInstall) {
                    val stats = ItemDatabase.cyberwareStats[cyberName]!!
                    gameState.player.cyberware.add(cyberName)
                    gameState.player.maxHumanity -= stats.maxHumanityLoss
                    gameState.player.humanity -= stats.humanityCost
                    gameState.player.humanity = min(gameState.player.humanity, gameState.player.maxHumanity)

                    println(
                            "\n[System] Installed Cyberware: $cyberName " +
                                    "(Humanity Cost: ${stats.humanityCost}). " +
                                    "Max Humanity: ${gameState.player.maxHumanity}, " +
                                    "Current Humanity: ${gameState.player.humanity}"
                    )
                } else {
                    println("\n[System Warning] Installation Rejected: $reason")
                }
                cleanText = cleanText.replace(match.value, "")
            }

            // 3. Uninstall Cyberware
            val uninstallRegex = Regex("\\[UNINSTALL_CYBERWARE:\\s*(.+?)\\]")
            uninstallRegex.findAll(cleanText).forEach { match ->
                val cyberName = match.groupValues[1].trim()
                val stats = ItemDatabase.cyberwareStats[cyberName]
                        ?: CyberwareStats(0, 0, category = CyberwareCategory.BORGWARE)

                if (gameState.player.cyberware.remove(cyberName)) {
                    gameState.player.maxHumanity += stats.maxHumanityLoss
                    println(
                            "\n[System] Uninstalled Cyberware: $cyberName. " +
                                    "Max Humanity increased to ${gameState.player.maxHumanity}. " +
                                    "(Current Humanity remains ${gameState.player.humanity} until therapy)"
                    )
                }
                cleanText = cleanText.replace(match.value, "")
            }

            // 4. Update Humanity directly (Therapy or Trauma)
            val humanityRegex = Regex("\\[HUMANITY:\\s*([+-]?\\d+)\\]")
            humanityRegex.findAll(cleanText).forEach { match ->
                val amount = match.groupValues[1].toInt()
                gameState.player.humanity =
                        min(
                                gameState.player.maxHumanity,
                                max(0, gameState.player.humanity + amount)
                        )
                println(
                        "\n[System] Humanity changed by $amount. " +
                                "Current Humanity: ${gameState.player.humanity}/${gameState.player.maxHumanity}"
                )
                cleanText = cleanText.replace(match.value, "")
            }

            // 5. Update Eddies (Legacy / Trust Model)
            val eddiesRegex = Regex("\\[EDDIES:\\s*([+-]?\\d+)\\]")
            eddiesRegex.findAll(cleanText).forEach { match ->
                val amount = match.groupValues[1].toInt()
                gameState.player.eddies += amount
                println(
                        "\n[System] Eddies changed by $amount. " +
                                "Current Balance: ${gameState.player.eddies}"
                )
                cleanText = cleanText.replace(match.value, "")
            }

            // 5b. Process Purchase Tag (Handshake Model)
            val purchaseRegex = Regex("\\[PURCHASE:\\s*(.*)", RegexOption.DOT_MATCHES_ALL)
            purchaseRegex.findAll(cleanText).forEach { match ->
                val fullMatch = match.value
                val content = match.groupValues[1]
                val firstBracket = content.indexOf('{')
                val lastBracket = content.lastIndexOf('}')
                
                if (firstBracket != -1 && lastBracket != -1 && lastBracket > firstBracket) {
                    val jsonContent = content.substring(firstBracket, lastBracket + 1)
                    try {
                        val mapper = com.fasterxml.jackson.module.kotlin.jacksonObjectMapper()
                        val typeRef = object : 
                            com.fasterxml.jackson.core.type.TypeReference<Map<String, Any>>() {}
                        val data: Map<String, Any> = mapper.readValue(jsonContent, typeRef)
                        
                        val item = data["item"] as? String ?: "Unknown Item"
                        val price = (data["price"] as? Number)?.toInt() ?: 0
                        val addToInventory = data["add_to_inventory"] as? Boolean ?: true
                        
                        gameState.pendingPurchase = PurchaseRequest(item, price, addToInventory)
                        
                        // Clean up the tag from text
                        val actualTagEndIndex = content.indexOf(']', lastBracket + 1)
                        val finalTag = if (actualTagEndIndex != -1) {
                            fullMatch.substring(0, fullMatch.indexOf(content) + actualTagEndIndex + 1)
                        } else {
                            fullMatch.substring(0, fullMatch.indexOf(jsonContent) + jsonContent.length)
                        }
                        cleanText = cleanText.replace(finalTag, "")
                    } catch (e: Exception) {
                        println("\n[System Warning] Failed to parse purchase JSON: ${e.message}")
                    }
                }
            }

            // 6. Update HP
            val hpRegex = Regex("\\[HP:\\s*([+-]?\\d+)\\]")
            hpRegex.findAll(cleanText).forEach { match ->
                val amount = match.groupValues[1].toInt()
                gameState.player.hp =
                        min(gameState.player.maxHp, max(0, gameState.player.hp + amount))
                println(
                        "\n[System] HP changed by $amount. " +
                                "Current HP: ${gameState.player.hp}/${gameState.player.maxHp}"
                )
                
                if (gameState.player.hp <= 0) {
                    // Handled by polling in HpHandler
                }
                
                cleanText = cleanText.replace(match.value, "")
            }

            // 7. Roll Skill
            val skillRegex = Regex("\\[ROLL_SKILL:\\s*(.+?),\\s*DV:\\s*(\\d+)\\]")
            skillRegex.findAll(cleanText).forEach { match ->
                val skillName = match.groupValues[1].trim()
                val dv = match.groupValues[2].toInt()
                val result = executeSkillRoll(skillName, dv, gameState)
                println("\n$result")
                systemPrompt = if (systemPrompt == null) result else "$systemPrompt\n$result"
                cleanText = cleanText.replace(match.value, "")
            }

            // 8. Roll Stat
            val statRegex = Regex("\\[ROLL_STAT:\\s*(.+?),\\s*DV:\\s*(\\d+)\\]")
            statRegex.findAll(cleanText).forEach { match ->
                val statName = match.groupValues[1].trim()
                val dv = match.groupValues[2].toInt()
                val result = executeStatRoll(statName, dv, gameState)
                println("\n$result")
                systemPrompt = if (systemPrompt == null) result else "$systemPrompt\n$result"
                cleanText = cleanText.replace(match.value, "")
            }

            // 9. Apply Hazard
            val hazardRegex =
                    Regex("\\[APPLY_HAZARD:\\s*(.+?),\\s*TYPE:\\s*(.+?),\\s*DV:\\s*(\\d+)\\]")
            hazardRegex.findAll(cleanText).forEach { match ->
                val hazardName = match.groupValues[1].trim()
                val hazardTypeStr = match.groupValues[2].trim()
                val dv = match.groupValues[3].toInt()

                val hazardType =
                        try {
                            HazardType.valueOf(hazardTypeStr)
                        } catch (e: Exception) {
                            null
                        }

                if (hazardType != null && gameState.player.getImmunities().contains(hazardType)) {
                    val resultStr = "[System] Player is immune to $hazardName ($hazardType). " +
                            "No roll required."
                    println("\n$resultStr")
                    systemPrompt =
                            if (systemPrompt == null) resultStr else "$systemPrompt\n$resultStr"
                } else {
                    val hazardBonus =
                            if (hazardType != null)
                                    gameState.player.getHazardResistBonus(hazardType)
                            else 0
                    val (baseTotal, breakdown) =
                            gameState.player.rollSkill(Skill.RESIST_TORTURE_DRUGS)
                    val finalTotal = baseTotal + hazardBonus

                    val isSuccess = finalTotal >= dv
                    val outcome = if (isSuccess) "Success" else "Failure"

                    var finalBreakdown = breakdown
                    if (hazardBonus > 0) {
                        finalBreakdown =
                                breakdown.replace(
                                        " = $baseTotal",
                                        " + HazardBonus($hazardBonus) = $finalTotal"
                                )
                    }

                    val resultStr = "[System] Player exposed to $hazardName ($hazardTypeStr). " +
                            "Rolled Resist Torture/Drugs against DV $dv. $finalBreakdown. " +
                            "Outcome: $outcome. Narrate the result."
                    println("\n$resultStr")
                    systemPrompt =
                            if (systemPrompt == null) resultStr else "$systemPrompt\n$resultStr"
                }
                cleanText = cleanText.replace(match.value, "")
            }

            // 10. Contested Roll
            val contestedRegex =
                    Regex(
                            "\\[CONTESTED_ROLL:\\s*(.+?),\\s*NPC_SKILL:\\s*(.+?),\\s*NPC_BASE:\\s*(\\d+)\\]"
                    )
            contestedRegex.findAll(cleanText).forEach { match ->
                val playerSkillName = match.groupValues[1].trim()
                val npcSkillName = match.groupValues[2].trim()
                val npcBase = match.groupValues[3].toInt()
                val result = executeContestedRoll(playerSkillName, npcSkillName, npcBase, gameState)
                println("\n$result")
                systemPrompt = if (systemPrompt == null) result else "$systemPrompt\n$result"
                cleanText = cleanText.replace(match.value, "")
            }

            // 11. Propose Skill Choices
            val proposeRegex = Regex("\\[PROPOSE_SKILL_CHOICES:\\s*(.*)", RegexOption.DOT_MATCHES_ALL)
            proposeRegex.findAll(cleanText).forEach { match ->
                val fullMatch = match.value
                val content = match.groupValues[1]
                val firstBracket = content.indexOf('[')
                val lastBracket = content.lastIndexOf(']')
                
                if (firstBracket != -1 && lastBracket != -1 && lastBracket > firstBracket) {
                    val jsonContent = content.substring(firstBracket, lastBracket + 1)
                    try {
                        val mapper = com.fasterxml.jackson.module.kotlin.jacksonObjectMapper()
                        val typeRef = object : 
                            com.fasterxml.jackson.core.type.TypeReference<List<SkillChoice>>() {}
                        val choices: List<SkillChoice> = mapper.readValue(jsonContent, typeRef)
                        
                        executeSkillChoices(choices, gameState)
                        
                        // Try to find the actual closing tag bracket if it exists to clean up properly
                        val actualTagEndIndex = content.indexOf(']', lastBracket + 1)
                        val finalTag = if (actualTagEndIndex != -1) {
                            fullMatch.substring(0, fullMatch.indexOf(content) + actualTagEndIndex + 1)
                        } else {
                            fullMatch.substring(0, fullMatch.indexOf(jsonContent) + jsonContent.length)
                        }
                        
                        cleanText = cleanText.replace(finalTag, "")
                    } catch (e: Exception) {
                        println("\n[System Warning] Failed to parse skill choices JSON: ${e.message}")
                    }
                }
            }

            return Pair(cleanText.trim(), systemPrompt)
        }

        /**
         * Dispatches a tool call from the AI to the appropriate engine logic.
         */
        fun handleToolCall(toolName: String, args: Map<String, Any>, gameState: GameState): String {
            return when (toolName) {
                "roll_skill" -> {
                    val skill = args["skill_name"] as? String ?: return "Error: Missing skill_name"
                    val dv = (args["dv"] as? Number)?.toInt() ?: return "Error: Missing dv"
                    executeSkillRoll(skill, dv, gameState)
                }
                "roll_stat" -> {
                    val stat = args["stat_name"] as? String ?: return "Error: Missing stat_name"
                    val dv = (args["dv"] as? Number)?.toInt() ?: return "Error: Missing dv"
                    executeStatRoll(stat, dv, gameState)
                }
                "contested_roll" -> {
                    val pSkill = args["player_skill"] as? String ?: return "Error: Missing player_skill"
                    val nSkill = args["npc_skill"] as? String ?: return "Error: Missing npc_skill"
                    val nBase = (args["npc_base"] as? Number)?.toInt() ?: return "Error: Missing npc_base"
                    executeContestedRoll(pSkill, nSkill, nBase, gameState)
                }
                "propose_skill_choices" -> {
                    val choicesRaw = args["choices"] as? List<Map<String, Any>> ?: return "Error: Missing choices"
                    val mapper = com.fasterxml.jackson.module.kotlin.jacksonObjectMapper()
                    val choices = choicesRaw.map { mapper.convertValue(it, SkillChoice::class.java) }
                    executeSkillChoices(choices, gameState)
                }
                else -> "Error: Unknown tool '$toolName'"
            }
        }

        private fun executeSkillRoll(skillName: String, dv: Int, gameState: GameState): String {
            val skill = Skill.fromString(skillName)
            return if (skill != null) {
                val (total, breakdown) = gameState.player.rollSkill(skill)
                val isSuccess = total >= dv
                val outcome = if (isSuccess) "Success" else "Failure"
                "[System] Player rolled ${skill.name} against DV $dv. $breakdown. Outcome: $outcome. Narrate the result."
            } else {
                val fallbackBase = (5..14).random()
                val (total, breakdown) = DiceRollUtil.roll1d10ForCheck(fallbackBase)
                val isSuccess = total >= dv
                val outcome = if (isSuccess) "Success" else "Failure"
                "[System] Player rolled hallucinated skill '$skillName' against DV $dv. FallbackBase($fallbackBase) + $breakdown = $total. Outcome: $outcome. Narrate the result."
            }
        }

        private fun executeStatRoll(statName: String, dv: Int, gameState: GameState): String {
            val stat = Stat.fromString(statName)
            return if (stat != null) {
                val (total, breakdown) = gameState.player.rollStat(stat)
                val isSuccess = total >= dv
                val outcome = if (isSuccess) "Success" else "Failure"
                "[System] Player rolled raw ${stat.name} against DV $dv. $breakdown. Outcome: $outcome. Narrate the result."
            } else {
                "Error: Unknown stat '$statName'"
            }
        }

        private fun executeContestedRoll(pSkill: String, nSkill: String, nBase: Int, gameState: GameState): String {
            val skill = Skill.fromString(pSkill)
            return if (skill != null) {
                val (playerTotal, playerBreakdown) = gameState.player.rollSkill(skill)
                val (npcTotal, npcDiceBreakdown) = DiceRollUtil.roll1d10ForCheck(nBase)
                val winner = if (playerTotal > npcTotal) "Player" else "NPC"
                val npcBreakdown = "NPC $nSkill Base($nBase) + $npcDiceBreakdown = $npcTotal"
                "[System] Contested Roll: Player ($pSkill) rolled $playerTotal ($playerBreakdown) vs. NPC ($nSkill) rolled $npcTotal ($npcBreakdown). Winner: $winner. (Defender wins ties). Narrate the outcome."
            } else {
                "Error: Unknown skill '$pSkill'"
            }
        }

        private fun executeSkillChoices(choices: List<SkillChoice>, gameState: GameState): String {
            gameState.pendingSkillChoices = choices
            return "[System] Presented skill choices to the player. Waiting for selection."
        }
    }
}
