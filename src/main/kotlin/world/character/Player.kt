package world.character

import kotlin.math.ceil
import utils.DiceRollUtil
import world.lifestyle.Lifestyle
import world.character.capability.ArmorCapability
import world.character.capability.CombatCapability
import world.character.capability.CyberwareCapability
import world.character.capability.EddiesCapability
import world.character.capability.HousingCapability
import world.character.capability.HumanityCapability
import world.character.capability.InventoryCapability
import world.character.capability.LifestyleCapability
import world.character.capability.RoleCapability
import world.character.capability.SkillCapability
import world.character.capability.StatCapability
import world.character.role.Role
import world.character.role.RoleRank
import world.character.role.RoleType
import world.item.ItemDatabase
import world.registry.HousingRegistry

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
 * @param tenantOfHousingId Housing ID this player is currently associated with.
 */
class Player(
    override val id: String = PLAYER_ID,
    override var displayName: String = "Player",
    override var location: String = "The Afterlife",
    role: String = "Solo",
    roleRank: Int = 4,
    stats: Stats = Stats(),
    skills: Skills = Skills(),
    maxHumanity: Int = stats.getStatLevel(Stat.EMP) * 10,
    humanity: Int = maxHumanity,
    maxHp: Int = 10 + 5 * ceil((stats.getStatLevel(Stat.BODY) + stats.getStatLevel(Stat.WILL)) / 2.0).toInt(),
    hp: Int = maxHp,
    equippedArmor: String? = null,
    lifestyle: Lifestyle = Lifestyle.KIBBLE,
    isStabilized: Boolean = true,
    cyberware: MutableList<String> = mutableListOf(),
    inventory: MutableList<String> = mutableListOf(),
    eddies: Int = 5000000,
    tenantOfHousingId: String? = null
) : Character(
    id = id,
    displayName = displayName,
    location = location,
    isAlive = hp > 0
) {
    /** Reserved canonical ID for the single active player character. */
    companion object {
        const val PLAYER_ID: String = "player"
    }

    init {
        housingCapability = HousingCapability(this, tenantOfHousingId?.let { HousingRegistry.get(it) })
        combatCapability = CombatCapability(this, hp = hp, maxHp = maxHp, isStabilized = isStabilized)
        cyberwareCapability = CyberwareCapability(this, installed = cyberware)
        eddiesCapability = EddiesCapability(this, eddies = eddies)
        inventoryCapability = InventoryCapability(this, inventory = inventory)
        roleCapability = RoleCapability(
            this,
            role = Role(
                role = RoleType.fromString(role)
                    ?: error("Unknown role type '$role'."),
                rank = RoleRank(roleRank)
            )
        )
        statCapability = StatCapability(this, stats = stats)
        skillCapability = SkillCapability(this, skills = skills)
        humanityCapability = HumanityCapability(this, maxHumanity = maxHumanity, humanity = humanity)
        armorCapability = ArmorCapability(this, equippedArmor = equippedArmor)
        lifestyleCapability = LifestyleCapability(this, lifestyle = lifestyle)
    }

    private val requiredHousingCapability: HousingCapability
        get() = requireNotNull(housingCapability) { "Player requires housingCapability." }
    private val requiredCombatCapability: CombatCapability
        get() = requireNotNull(combatCapability) { "Player requires combatCapability." }
    private val requiredCyberwareCapability: CyberwareCapability
        get() = requireNotNull(cyberwareCapability) { "Player requires cyberwareCapability." }
    private val requiredEddiesCapability: EddiesCapability
        get() = requireNotNull(eddiesCapability) { "Player requires eddiesCapability." }
    private val requiredInventoryCapability: InventoryCapability
        get() = requireNotNull(inventoryCapability) { "Player requires inventoryCapability." }
    private val requiredRoleCapability: RoleCapability
        get() = requireNotNull(roleCapability) { "Player requires roleCapability." }
    private val requiredStatCapability: StatCapability
        get() = requireNotNull(statCapability) { "Player requires statCapability." }
    private val requiredSkillCapability: SkillCapability
        get() = requireNotNull(skillCapability) { "Player requires skillCapability." }
    private val requiredHumanityCapability: HumanityCapability
        get() = requireNotNull(humanityCapability) { "Player requires humanityCapability." }
    private val requiredArmorCapability: ArmorCapability
        get() = requireNotNull(armorCapability) { "Player requires armorCapability." }
    private val requiredLifestyleCapability: LifestyleCapability
        get() = requireNotNull(lifestyleCapability) { "Player requires lifestyleCapability." }

    var role: String
        get() = requiredRoleCapability.role.role.name
        set(value) {
            requiredRoleCapability.role = requiredRoleCapability.role.copy(
                role = RoleType.fromString(value)
                    ?: error("Unknown role type '$value'.")
            )
        }

    var roleRank: Int
        get() = requiredRoleCapability.role.rank.value
        set(value) {
            requiredRoleCapability.role = requiredRoleCapability.role.copy(
                rank = RoleRank(value)
            )
        }

    var stats: Stats
        get() = requiredStatCapability.stats
        set(value) {
            requiredStatCapability.stats = value
        }

    var skills: Skills
        get() = requiredSkillCapability.skills
        set(value) {
            requiredSkillCapability.skills = value
        }

    var maxHumanity: Int
        get() = requiredHumanityCapability.maxHumanity
        set(value) {
            requiredHumanityCapability.maxHumanity = value
        }

    var humanity: Int
        get() = requiredHumanityCapability.humanity
        set(value) {
            requiredHumanityCapability.humanity = value
        }

    var maxHp: Int
        get() = requiredCombatCapability.maxHp
        set(value) {
            requiredCombatCapability.maxHp = value
        }

    var hp: Int
        get() = requiredCombatCapability.hp
        set(value) {
            requiredCombatCapability.hp = value
        }

    var equippedArmor: String?
        get() = requiredArmorCapability.equippedArmor
        set(value) {
            requiredArmorCapability.equippedArmor = value
        }

    var lifestyle: Lifestyle
        get() = requiredLifestyleCapability.lifestyle
        set(value) {
            requiredLifestyleCapability.lifestyle = value
        }

    var isStabilized: Boolean
        get() = requiredCombatCapability.isStabilized
        set(value) {
            requiredCombatCapability.isStabilized = value
        }

    var cyberware: MutableList<String>
        get() = requiredCyberwareCapability.installed
        set(value) {
            requiredCyberwareCapability.installed.clear()
            requiredCyberwareCapability.installed.addAll(value)
        }

    var inventory: MutableList<String>
        get() = requiredInventoryCapability.inventory
        set(value) {
            requiredInventoryCapability.inventory.clear()
            requiredInventoryCapability.inventory.addAll(value)
        }

    var eddies: Int
        get() = requiredEddiesCapability.eddies
        set(value) {
            requiredEddiesCapability.eddies = value
        }

    var tenantOfHousingId: String?
        get() {
            return requiredHousingCapability.tenantOf?.id
        }
        set(value) {
            requiredHousingCapability.tenantOf = value?.let { HousingRegistry.get(it) }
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

    override fun getEffectiveStat(stat: Stat): Int? {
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

    override fun getEffectiveSkill(skill: Skill): Int? {
        val baseSkillLevel = skills.getSkillLevel(skill)
        val cyberMod = getCyberwareSkillModifier(skill)
        return baseSkillLevel + cyberMod
    }

    fun rollStat(stat: Stat): Pair<Int, String> {
        val statValue = requireNotNull(getEffectiveStat(stat)) {
            "Effective stat ${stat.name} is unavailable."
        }
        val (total, breakdown) = DiceRollUtil.roll1d10ForCheck(statValue)
        val resultString = "Stat(${stat.name}:$statValue) + $breakdown = $total"
        return Pair(total, resultString)
    }

    fun getEffectiveStatForSkill(skill: Skill): Int {
        return requireNotNull(getEffectiveStat(skill.associatedStat)) {
            "Effective stat ${skill.associatedStat.name} is unavailable for skill ${skill.name}."
        }
    }

    fun rollSkill(skill: Skill): Pair<Int, String> {
        val stat = getEffectiveStatForSkill(skill)
        val totalSkillLevel = requireNotNull(getEffectiveSkill(skill)) {
            "Effective skill ${skill.name} is unavailable."
        }
        val baseSkillLevel = skills.getSkillLevel(skill)
        val cyberMod = totalSkillLevel - baseSkillLevel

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
        sb.appendLine("Tenant Of Housing ID: ${tenantOfHousingId ?: "(none)"}")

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
