package world.character

import world.item.ItemDatabase
import world.skill.SkillDatabase
import kotlin.math.ceil

data class Stats(
        var int: Int = 5, // Intelligence
        var ref: Int = 7, // Reflexes (Shooting/Driving)
        var dex: Int = 6, // Dexterity (Dodging/Melee)
        var tech: Int = 4, // Technique (Fixing/Crafting)
        var cool: Int = 6, // Cool (Persuasion/Intimidation)
        var will: Int = 5, // Willpower (Mental fortitude)
        var move: Int = 5, // Movement speed
        var body: Int = 6, // Physical strength/toughness
        var emp: Int = 4 // Empathy (Humanity capacity)
)

data class Skills(
        // INT (16 skills)
        var animalHandling: Int = 2,
        var bureaucracy: Int = 2,
        var concealRevealObject: Int = 2,
        var criminology: Int = 2,
        var cryptography: Int = 2,
        var deduction: Int = 2,
        var finance: Int = 2,
        var gamble: Int = 2,
        var knowledge: Int = 2,
        var lipReading: Int = 2,
        var localExpert: Int = 2,
        var perception: Int = 2,
        var science: Int = 2,
        var survival: Int = 2,
        var tactics: Int = 2,
        // REF (8 skills)
        var archery: Int = 2,
        var autofire: Int = 2,
        var driveLandVehicle: Int = 2,
        var handgun: Int = 2,
        var heavyWeapons: Int = 2,
        var piloting: Int = 2,
        var riding: Int = 2,
        var shoulderArms: Int = 2,
        // DEX (6 skills)
        var athletics: Int = 2,
        var brawling: Int = 2,
        var evasion: Int = 2,
        var martialArts: Int = 2,
        var meleeWeapon: Int = 2,
        var stealth: Int = 2,
        var dance: Int = 2,
        // TECH (10 skills)
        var arts: Int = 2,
        var basicTech: Int = 2,
        var cybertech: Int = 2,
        var demolitions: Int = 2,
        var electronicsSecurityTech: Int = 2,
        var forgery: Int = 2,
        var sleightOfHand: Int = 2,
        var medicine: Int = 2,
        var vehicleTech: Int = 2,
        var weaponstech: Int = 2,
        // COOL (7 skills)
        var acting: Int = 2,
        var appearance: Int = 2,
        var interrogation: Int = 2,
        var persuasion: Int = 2,
        var streetwise: Int = 2,
        var trading: Int = 2,
        // WILL (3 skills)
        var concentration: Int = 2,
        var endurance: Int = 2,
        var resistTortureDrugs: Int = 2,
        // EMP (2 skills)
        var playInstrument: Int = 2,
        var socialReading: Int = 2
) {
    fun getSkillLevel(skill: Skill): Int {
        return when (skill) {
            Skill.ANIMAL_HANDLING -> animalHandling
            Skill.BUREAUCRACY -> bureaucracy
            Skill.CONCEAL_REVEAL_OBJECT -> concealRevealObject
            Skill.CRIMINOLOGY -> criminology
            Skill.CRYPTOGRAPHY -> cryptography
            Skill.DEDUCTION -> deduction
            Skill.FINANCE -> finance
            Skill.GAMBLE -> gamble
            Skill.KNOWLEDGE -> knowledge
            Skill.LIP_READING -> lipReading
            Skill.LOCAL_EXPERT -> localExpert
            Skill.PERCEPTION -> perception
            Skill.SCIENCE -> science
            Skill.SURVIVAL -> survival
            Skill.TACTICS -> tactics
            Skill.ARCHERY -> archery
            Skill.AUTOFIRE -> autofire
            Skill.DRIVE_LAND_VEHICLE -> driveLandVehicle
            Skill.HANDGUN -> handgun
            Skill.HEAVY_WEAPONS -> heavyWeapons
            Skill.PILOTING -> piloting
            Skill.RIDING -> riding
            Skill.SHOULDER_ARMS -> shoulderArms
            Skill.ATHLETICS -> athletics
            Skill.BRAWLING -> brawling
            Skill.EVASION -> evasion
            Skill.MARTIAL_ARTS -> martialArts
            Skill.MELEE_WEAPON -> meleeWeapon
            Skill.STEALTH -> stealth
            Skill.DANCE -> dance
            Skill.ARTS -> arts
            Skill.BASIC_TECH -> basicTech
            Skill.CYBERTECH -> cybertech
            Skill.DEMOLITIONS -> demolitions
            Skill.ELECTRONICS_SECURITY_TECH -> electronicsSecurityTech
            Skill.FORGERY -> forgery
            Skill.SLEIGHT_OF_HAND -> sleightOfHand
            Skill.MEDICINE -> medicine
            Skill.VEHICLE_TECH -> vehicleTech
            Skill.WEAPONSTECH -> weaponstech
            Skill.ACTING -> acting
            Skill.APPEARANCE -> appearance
            Skill.INTERROGATION -> interrogation
            Skill.PERSUASION -> persuasion
            Skill.STREETWISE -> streetwise
            Skill.TRADING -> trading
            Skill.CONCENTRATION -> concentration
            Skill.ENDURANCE -> endurance
            Skill.RESIST_TORTURE_DRUGS -> resistTortureDrugs
            Skill.PLAY_INSTRUMENT -> playInstrument
            Skill.SOCIAL_READING -> socialReading
        }
    }
}

data class Character(
        var role: String = "Solo",
        var roleRank: Int = 4,
        var stats: Stats = Stats(),
        var skills: Skills = Skills(),
        var maxHumanity: Int = stats.emp * 10,
        var humanity: Int = maxHumanity,
        var maxHp: Int = 10 + 5 * ceil((stats.body + stats.will) / 2.0).toInt(),
        var hp: Int = maxHp,
        var equippedArmor: String? = null,
        var cyberware: MutableList<String> = mutableListOf(),
        var inventory: MutableList<String> = mutableListOf(),
        var eddies: Int = 1000,
        var lifestyle: Lifestyle = Lifestyle.KIBBLE,
        var isStabilized: Boolean = true
) {
    val armorSP: Int get() = getEffectiveArmorSP()

    fun getWoundPenalty(): Int {
        if (cyberware.contains("Pain Editor")) return 0
        if (hp < kotlin.math.ceil(maxHp / 2.0).toInt()) return 2
        return 0
    }

    fun getEffectiveInt(): Int = maxOf(1, stats.int - getWoundPenalty())
    fun getEffectiveTech(): Int = maxOf(1, stats.tech - getWoundPenalty())
    fun getEffectiveCool(): Int = maxOf(1, stats.cool - getWoundPenalty())
    fun getEffectiveWill(): Int = maxOf(1, stats.will - getWoundPenalty())
    fun getEffectiveEmp(): Int = maxOf(1, stats.emp - getWoundPenalty())

    fun getEffectiveRef(): Int {
        val wornPenalty = ItemDatabase.armorStats[equippedArmor]?.penalty ?: 0
        var cyberPenalty = 0
        cyberware.forEach { cyber ->
            val pen = ItemDatabase.cyberwareStats[cyber]?.armorPenalty ?: 0
            if (pen > cyberPenalty) cyberPenalty = pen
        }
        val penalty = maxOf(wornPenalty, cyberPenalty)
        return maxOf(1, stats.ref - penalty - getWoundPenalty())
    }

    fun getEffectiveDex(): Int {
        val wornPenalty = ItemDatabase.armorStats[equippedArmor]?.penalty ?: 0
        var cyberPenalty = 0
        cyberware.forEach { cyber ->
            val pen = ItemDatabase.cyberwareStats[cyber]?.armorPenalty ?: 0
            if (pen > cyberPenalty) cyberPenalty = pen
        }
        val penalty = maxOf(wornPenalty, cyberPenalty)
        return maxOf(1, stats.dex - penalty - getWoundPenalty())
    }

    fun getEffectiveMove(): Int {
        val wornPenalty = ItemDatabase.armorStats[equippedArmor]?.penalty ?: 0
        var cyberPenalty = 0
        var moveBonus = 0
        cyberware.forEach { cyber ->
            val pen = ItemDatabase.cyberwareStats[cyber]?.armorPenalty ?: 0
            if (pen > cyberPenalty) cyberPenalty = pen
            moveBonus += ItemDatabase.cyberwareStats[cyber]?.moveBonus ?: 0
        }
        val penalty = maxOf(wornPenalty, cyberPenalty)
        return maxOf(1, stats.move + moveBonus - penalty - getWoundPenalty())
    }

    fun getEffectiveBody(): Int {
        var effectiveBody = stats.body
        cyberware.forEach { cyber ->
            val override = ItemDatabase.cyberwareStats[cyber]?.bodyOverride
            if (override != null && override > effectiveBody) {
                effectiveBody = override
            }
        }
        return maxOf(1, effectiveBody - getWoundPenalty())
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

        // 1. Base Capacities
        slots[CyberwareCategory.INTERNAL] = 7
        slots[CyberwareCategory.EXTERNAL] = 7
        slots[CyberwareCategory.FASHIONWARE] = 7
        slots[CyberwareCategory.NEURALWARE] = 0 // Neuralware slots are provided by Neural Link
        slots[CyberwareCategory.CYBEROPTIC] = 0
        slots[CyberwareCategory.CYBERAUDIO] = 0
        slots[CyberwareCategory.CYBERARM] = 0
        slots[CyberwareCategory.CYBERLEG] = 0
        slots[CyberwareCategory.BORGWARE] = 99 // Borgware is limited by humanity, not slots

        // 2. Add slots from foundations/borgware
        cyberware.forEach { cyber ->
            val stats = ItemDatabase.cyberwareStats[cyber]
            if (stats != null && stats.providesSlotType != null) {
                slots[stats.providesSlotType] =
                        (slots[stats.providesSlotType] ?: 0) + stats.providesSlots
            }
        }

        // 3. Subtract consumed slots
        cyberware.forEach { cyber ->
            val stats = ItemDatabase.cyberwareStats[cyber]
            if (stats != null && stats.consumesSlotType != null) {
                slots[stats.consumesSlotType] =
                        (slots[stats.consumesSlotType] ?: 0) - stats.slotCost
            }
        }

        return slots
    }

    fun canInstallCyberware(name: String): Pair<Boolean, String> {
        val stats =
                ItemDatabase.cyberwareStats[name]
                        ?: return Pair(false, "Cyberware '$name' not found in database.")

        // 1. Check Exclusivity
        if (stats.exclusivityGroup != null) {
            cyberware.forEach { existing ->
                if (ItemDatabase.cyberwareStats[existing]?.exclusivityGroup ==
                                stats.exclusivityGroup
                ) {
                    return Pair(
                            false,
                            "Cannot install $name. Already have an item from the '${stats.exclusivityGroup}' group installed."
                    )
                }
            }
        }

        // 2. Check Foundation Requirement
        if (stats.requiresFoundation != null) {
            if (!cyberware.contains(stats.requiresFoundation)) {
                return Pair(
                        false,
                        "Requires foundation '${stats.requiresFoundation}' to be installed first."
                )
            }
        }

        // 3. Check Slot Availability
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

    fun getEffectiveStatForSkill(skill: Skill): Int {
        return when (SkillDatabase.getStatForSkill(skill)) {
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

    fun getCyberwareSkillModifier(skill: Skill): Int {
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

    /**
     * Performs a standard Cyberpunk RED 1d10 roll with exploding (10) and imploding (1) logic.
     * Returns the total (Base + Roll) and a breakdown string.
     */
    fun performDiceRoll(base: Int): Pair<Int, String> {
        val roll = (1..10).random()
        var breakdown = "1d10($roll)"
        var total = base + roll

        if (roll == 10) {
            val explode = (1..10).random()
            breakdown += " + Explode($explode)"
            total += explode
        } else if (roll == 1) {
            val implode = (1..10).random()
            breakdown += " - Implode($implode)"
            total -= implode
        }

        return Pair(total, breakdown)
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
        val (total, breakdown) = performDiceRoll(statValue)
        val resultString = "Stat(${stat.name}:$statValue) + $breakdown = $total"
        return Pair(total, resultString)
    }

    fun rollSkill(skill: Skill): Pair<Int, String> {
        val stat = getEffectiveStatForSkill(skill)
        val baseSkillLevel = skills.getSkillLevel(skill)
        val cyberMod = getCyberwareSkillModifier(skill)
        val totalSkillLevel = baseSkillLevel + cyberMod

        val base = stat + totalSkillLevel
        val (total, breakdown) = performDiceRoll(base)

        var resultString = "Stat($stat) + Skill(${skill.displayName}:$baseSkillLevel)"
        if (cyberMod > 0) resultString += " + CyberwareMod($cyberMod)"
        resultString += " + $breakdown = $total"
        return Pair(total, resultString)
    }
}
