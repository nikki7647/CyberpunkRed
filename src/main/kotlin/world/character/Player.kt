package world.character

import kotlin.math.ceil
import utils.DiceRollUtil
import world.item.ItemDatabase
import world.item.housing.Housing

/**
 * Player-controlled character with full mechanical detail for stats, skills,
 * combat, cyberware interactions, and progression systems.
 *
 * @param id Unique character ID. Defaults to [PLAYER_ID].
 * @param displayName Player-facing name for rendering and narration.
 * @param role Current role/archetype name (for example, Solo, Netrunner).
 * @param roleRank Current rank within the selected role.
 * @param stats Core stat block used by checks and derived calculations.
 * @param skills Skill block used by skill checks.
 * @param maxHumanity Maximum humanity capacity for this character.
 * @param humanity Current humanity value.
 * @param maxHp Maximum hit points.
 * @param hp Current hit points.
 * @param equippedArmor Currently equipped armor item ID, if any.
 * @param lifestyle Current monthly lifestyle tier.
 * @param isStabilized Whether the character is medically stabilized.
 * @param cyberware Installed cyberware identifiers.
 * @param inventory Item identifiers carried by the player.
 * @param eddies Current Eurodollar balance.
 * @param tenantOf Housing this player is currently associated with (tenant/owner occupant model).
 */
class Player(
    override val id: String = PLAYER_ID,
    override var displayName: String = "Player",
    var role: String = "Solo",
    var roleRank: Int = 4,
    var stats: Stats = Stats(),
    var skills: Skills = Skills(),
    var maxHumanity: Int = stats.getStatLevel(Stat.EMP) * 10,
    var humanity: Int = maxHumanity,
    var maxHp: Int = 10 + 5 * ceil((stats.getStatLevel(Stat.BODY) + stats.getStatLevel(Stat.WILL)) / 2.0).toInt(),
    var hp: Int = maxHp,
    var equippedArmor: String? = null,
    var lifestyle: Lifestyle = Lifestyle.KIBBLE,
    var isStabilized: Boolean = true,
    override var cyberware: MutableList<String> = mutableListOf(),
    override var inventory: MutableList<String> = mutableListOf(),
    override var eddies: Int = 1000,
    override var tenantOf: Housing? = null
) : Character(
    id = id,
    displayName = displayName,
    isAlive = hp > 0,
    cyberware = cyberware,
    inventory = inventory,
    eddies = eddies
), CharacterWithHousingInfo {
    /** Reserved canonical ID for the single active player character. */
    companion object {
        const val PLAYER_ID: String = "player"
    }

    private fun getEffectiveInt(): Int = maxOf(1, stats.getStatLevel(Stat.INT) - getWoundPenalty())

    private fun getEffectiveTech(): Int = maxOf(1, stats.getStatLevel(Stat.TECH) - getWoundPenalty())

    private fun getEffectiveCool(): Int = maxOf(1, stats.getStatLevel(Stat.COOL) - getWoundPenalty())

    private fun getEffectiveWill(): Int = maxOf(1, stats.getStatLevel(Stat.WILL) - getWoundPenalty())

    private fun getEffectiveEmp(): Int = maxOf(1, stats.getStatLevel(Stat.EMP) - getWoundPenalty())

    private fun getEffectiveRef(): Int {
        val wornPenalty = ItemDatabase.armorStats[equippedArmor]?.penalty ?: 0
        var cyberPenalty = 0
        cyberware.forEach { cyber ->
            val pen = ItemDatabase.cyberwareStats[cyber]?.armorPenalty ?: 0
            if (pen > cyberPenalty) cyberPenalty = pen
        }
        val penalty = maxOf(wornPenalty, cyberPenalty)
        return maxOf(1, stats.getStatLevel(Stat.REF) - penalty - getWoundPenalty())
    }

    private fun getEffectiveDex(): Int {
        val wornPenalty = ItemDatabase.armorStats[equippedArmor]?.penalty ?: 0
        var cyberPenalty = 0
        cyberware.forEach { cyber ->
            val pen = ItemDatabase.cyberwareStats[cyber]?.armorPenalty ?: 0
            if (pen > cyberPenalty) cyberPenalty = pen
        }
        val penalty = maxOf(wornPenalty, cyberPenalty)
        return maxOf(1, stats.getStatLevel(Stat.DEX) - penalty - getWoundPenalty())
    }

    private fun getEffectiveMove(): Int {
        val wornPenalty = ItemDatabase.armorStats[equippedArmor]?.penalty ?: 0
        var cyberPenalty = 0
        var moveBonus = 0
        cyberware.forEach { cyber ->
            val pen = ItemDatabase.cyberwareStats[cyber]?.armorPenalty ?: 0
            if (pen > cyberPenalty) cyberPenalty = pen
            moveBonus += ItemDatabase.cyberwareStats[cyber]?.moveBonus ?: 0
        }
        val penalty = maxOf(wornPenalty, cyberPenalty)
        return maxOf(1, stats.getStatLevel(Stat.MOVE) + moveBonus - penalty - getWoundPenalty())
    }

    private fun getEffectiveBody(): Int {
        var effectiveBody = stats.getStatLevel(Stat.BODY)
        cyberware.forEach { cyber ->
            val override = ItemDatabase.cyberwareStats[cyber]?.bodyOverride
            if (override != null && override > effectiveBody) {
                effectiveBody = override
            }
        }
        return maxOf(1, effectiveBody - getWoundPenalty())
    }

    fun getEffectiveStat(stat: Stat): Int {
        return when (stat) {
            Stat.INT -> getEffectiveInt()
            Stat.REF -> getEffectiveRef()
            Stat.DEX -> getEffectiveDex()
            Stat.TECH -> getEffectiveTech()
            Stat.COOL -> getEffectiveCool()
            Stat.WILL -> getEffectiveWill()
            Stat.EMP -> getEffectiveEmp()
            Stat.MOVE -> getEffectiveMove()
            Stat.BODY -> getEffectiveBody()
        }
    }

    fun rollStat(stat: Stat): Pair<Int, String> {
        val statValue = getEffectiveStat(stat)
        val (total, breakdown) = DiceRollUtil.roll1d10ForCheck(statValue)
        val resultString = "Stat(${stat.name}:$statValue) + $breakdown = $total"
        return Pair(total, resultString)
    }

    fun getEffectiveStatForSkill(skill: Skill): Int {
        return getEffectiveStat(skill.associatedStat)
    }

    fun rollSkill(skill: Skill): Pair<Int, String> {
        val stat = getEffectiveStatForSkill(skill)
        val baseSkillLevel = skills.getSkillLevel(skill)
        val cyberMod = getCyberwareSkillModifier(skill)
        val totalSkillLevel = baseSkillLevel + cyberMod

        val base = stat + totalSkillLevel
        val (total, breakdown) = DiceRollUtil.roll1d10ForCheck(base)

        var resultString = "Stat($stat) + Skill(${skill.name}:$baseSkillLevel)"
        if (cyberMod > 0) resultString += " + CyberwareMod($cyberMod)"
        resultString += " + $breakdown = $total"
        return Pair(total, resultString)
    }

    val armorSP: Int
        get() = getEffectiveArmorSP()

    private fun getWoundPenalty(): Int {
        if (cyberware.contains("Pain Editor")) return 0
        if (hp < ceil(maxHp / 2.0).toInt()) return 2
        return 0
    }

    fun getEffectiveArmorSP(): Int {
        val wornSP = ItemDatabase.armorStats[equippedArmor]?.sp ?: 0
        var internalSP = 0
        cyberware.forEach { cyber ->
            val sp = ItemDatabase.cyberwareStats[cyber]?.baseSP ?: 0
            if (sp > internalSP) internalSP = sp
        }
        return maxOf(wornSP, internalSP)
    }

    fun getEffectiveInitiative(): Int {
        var base = getEffectiveRef()
        cyberware.forEach { cyber ->
            base += ItemDatabase.cyberwareStats[cyber]?.initiativeBonus ?: 0
        }
        return base
    }

    fun getAvailableSlots(): Map<CyberwareCategory, Int> {
        val slots = mutableMapOf<CyberwareCategory, Int>()

        slots[CyberwareCategory.INTERNAL] = 7
        slots[CyberwareCategory.EXTERNAL] = 7
        slots[CyberwareCategory.FASHIONWARE] = 7
        slots[CyberwareCategory.NEURALWARE] = 0
        slots[CyberwareCategory.CYBEROPTIC] = 0
        slots[CyberwareCategory.CYBERAUDIO] = 0
        slots[CyberwareCategory.CYBERARM] = 0
        slots[CyberwareCategory.CYBERLEG] = 0
        slots[CyberwareCategory.BORGWARE] = 99

        cyberware.forEach { cyber ->
            val stats = ItemDatabase.cyberwareStats[cyber]
            if (stats != null && stats.providesSlotType != null) {
                slots[stats.providesSlotType] = (slots[stats.providesSlotType] ?: 0) + stats.providesSlots
            }
        }

        cyberware.forEach { cyber ->
            val stats = ItemDatabase.cyberwareStats[cyber]
            if (stats != null && stats.consumesSlotType != null) {
                slots[stats.consumesSlotType] = (slots[stats.consumesSlotType] ?: 0) - stats.slotCost
            }
        }

        return slots
    }

    fun canInstallCyberware(name: String): Pair<Boolean, String> {
        val stats = ItemDatabase.cyberwareStats[name]
            ?: return Pair(false, "Cyberware '$name' not found in database.")

        if (stats.exclusivityGroup != null) {
            cyberware.forEach { existing ->
                if (ItemDatabase.cyberwareStats[existing]?.exclusivityGroup == stats.exclusivityGroup) {
                    return Pair(
                        false,
                        "Cannot install $name. Already have an item from the '${stats.exclusivityGroup}' group installed."
                    )
                }
            }
        }

        if (stats.requiresFoundation != null && !cyberware.contains(stats.requiresFoundation)) {
            return Pair(false, "Requires foundation '${stats.requiresFoundation}' to be installed first.")
        }

        if (stats.consumesSlotType != null) {
            val available = getAvailableSlots()[stats.consumesSlotType] ?: 0
            if (available < stats.slotCost) {
                return Pair(
                    false,
                    "Not enough ${stats.consumesSlotType} slots available (Need ${stats.slotCost}, Have $available)."
                )
            }
        }

        return Pair(true, "Ready for surgery.")
    }

    private fun getCyberwareSkillModifier(skill: Skill): Int {
        var modifier = 0
        cyberware.forEach { cyber ->
            modifier += ItemDatabase.cyberwareStats[cyber]?.skillModifiers?.get(skill) ?: 0
        }
        return modifier
    }

    fun getImmunities(): Set<HazardType> {
        val immunities = mutableSetOf<HazardType>()
        cyberware.forEach { cyber ->
            ItemDatabase.cyberwareStats[cyber]?.immunities?.let { immunities.addAll(it) }
        }
        return immunities
    }

    fun getHazardResistBonus(type: HazardType): Int {
        var bonus = 0
        cyberware.forEach { cyber ->
            bonus += ItemDatabase.cyberwareStats[cyber]?.hazardResistModifiers?.get(type) ?: 0
        }
        return bonus
    }

    fun getCapabilities(): Set<String> {
        val caps = mutableSetOf<String>()
        cyberware.forEach { cyber ->
            ItemDatabase.cyberwareStats[cyber]?.capabilities?.let { caps.addAll(it) }
        }
        return caps
    }

    fun hasCapability(capability: String): Boolean = getCapabilities().contains(capability)

    fun getNaturalHealingBonus(): Int {
        var bonus = 0
        cyberware.forEach { cyber ->
            bonus += ItemDatabase.cyberwareStats[cyber]?.healingBonus ?: 0
        }
        return bonus
    }

    override fun toString(): String {
        val sb = StringBuilder()

        sb.appendLine("Player: \"$displayName\" [ID: $id]")
        sb.appendLine("Type: ${this::class.simpleName}")

        sb.appendLine("\n--- Core State ---")
        sb.appendLine("Alive: $isAlive")
        sb.appendLine("Role: $role (Rank $roleRank)")
        sb.appendLine("HP: $hp / $maxHp")
        sb.appendLine("Humanity: $humanity / $maxHumanity")
        sb.appendLine("Lifestyle: $lifestyle")
        sb.appendLine("Stabilized: $isStabilized")
        sb.appendLine("Eddies: $eddies")
        sb.appendLine("Tenant Of Housing ID: ${tenantOf?.id ?: "(none)"}")

        sb.appendLine("\n--- Equipment ---")
        sb.appendLine("Equipped Armor: ${equippedArmor ?: "(none)"}")

        sb.appendLine("\n--- Stats ---")
        Stat.entries.forEach { stat ->
            sb.appendLine("${stat.name}: ${stats.getStatLevel(stat)}")
        }

        sb.appendLine("\n--- Skills ---")
        Skill.entries.forEach { skill ->
            sb.appendLine("${skill.name}: ${skills.getSkillLevel(skill)}")
        }

        sb.appendLine("\n--- Cyberware (${cyberware.size}) ---")
        sb.appendLine(if (cyberware.isEmpty()) "(none installed)" else cyberware.joinToString(", "))

        sb.appendLine("\n--- Inventory (${inventory.size}) ---")
        sb.appendLine(if (inventory.isEmpty()) "(empty)" else inventory.joinToString(", "))

        return sb.toString().trim()
    }
}
