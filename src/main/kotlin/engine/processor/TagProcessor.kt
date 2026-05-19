package engine.processor

import world.GameState
import world.PurchaseRequest
import world.character.Skill
import world.character.HazardType
import world.character.CyberwareCategory
import world.item.ItemDatabase
import world.item.CyberwareStats
import utils.DiceRollUtil
import kotlin.math.max
import kotlin.math.min

object TagProcessor {
    
    fun process(responseText: String, gameState: GameState): Pair<String, String?> {
        // First process time
        val timeProcessedText = processTime(responseText, gameState)
        
        // Then process state mutations
        return processState(timeProcessedText, gameState)
    }

    private fun processTime(responseText: String, gameState: GameState): String {
        var cleanText = responseText
        val timeRegex = Regex("\\[TIME_PASSED:\\s*(\\d+)\\]")
        val match = timeRegex.find(cleanText)
        
        if (match != null) {
            val minutes = match.groupValues[1].toLong()
            val oldTime = gameState.world.time
            gameState.world.time = gameState.world.time.plusMinutes(minutes)
            val newTime = gameState.world.time
            
            cleanText = cleanText.replace(match.value, "").trim()
            println("\n[System] Clock advanced by $minutes minutes. " +
                    "Current Time: ${gameState.world.getFormattedTime()}")

            // Check for Day Rollover (Natural Healing)
            val daysPassed = java.time.Duration.between(
                gameState.world.lastHealTime, newTime
            ).toDays().toInt()
            if (daysPassed > 0) {
                gameState.world.lastHealTime = 
                    gameState.world.lastHealTime.plusDays(daysPassed.toLong())
                gameState.daysPendingHealing += daysPassed
            }
            
            if (oldTime.monthValue != newTime.monthValue || oldTime.year != newTime.year) {
                val monthsPassed = java.time.temporal.ChronoUnit.MONTHS.between(
                    oldTime.withDayOfMonth(1),
                    newTime.withDayOfMonth(1)
                ).toInt()
                
                if (monthsPassed > 0) {
                    gameState.monthsPendingLifestyle += monthsPassed
                }
            }
        }
        
        return cleanText
    }

    private fun processState(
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
            cleanText = cleanText.replace(match.value, "")
        }

        // 7. Apply Hazard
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

        // 8. Propose Skill Choices - Wait, this is a tool, not a tag, but previously was partially parsed?
        // Wait, looking at StateManager, `propose_skill_choices` is parsed as a TAG here?
        // Ah, in earlier versions it might have been both. Let me check the original StateManager.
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
                        com.fasterxml.jackson.core.type.TypeReference<List<world.SkillChoice>>() {}
                    val choices: List<world.SkillChoice> = mapper.readValue(jsonContent, typeRef)
                    
                    gameState.pendingSkillChoices = choices
                    // Clean up the tag from text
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
}
