package world.item

import world.character.Skill
import world.character.HazardType
import world.character.CyberwareCategory

data class CyberwareStats(
        val humanityCost: Int,
        val maxHumanityLoss: Int = 2,
        val bodyOverride: Int? = null,
        val initiativeBonus: Int = 0,
        val isFoundation: Boolean = false,
        val providesSlots: Int = 0,
        val requiresFoundation: String? = null,
        val slotCost: Int = 1,
        val skillModifiers: Map<Skill, Int> = emptyMap(),
        val immunities: Set<HazardType> = emptySet(),
        val hazardResistModifiers: Map<HazardType, Int> = emptyMap(),
        val baseSP: Int = 0,
        val armorPenalty: Int = 0,
        val moveBonus: Int = 0,
        val capabilities: Set<String> = emptySet(),
        val healingBonus: Int = 0,
        val category: CyberwareCategory,
        val consumesSlotType: CyberwareCategory? = null,
        val providesSlotType: CyberwareCategory? = null,
        val exclusivityGroup: String? = null
)

data class ArmorStats(val sp: Int, val penalty: Int = 0)

object ItemDatabase {
        val armorStats =
                mapOf(
                        "Leather" to ArmorStats(4),
                        "Kevlar" to ArmorStats(7),
                        "Kevlar Vest" to ArmorStats(7),
                        "Light Armorjack" to ArmorStats(11),
                        "Medium Armorjack" to ArmorStats(12, penalty = 1),
                        "Heavy Armorjack" to ArmorStats(13, penalty = 2),
                        "Flak" to ArmorStats(15, penalty = 4),
                        "Metalgear" to ArmorStats(18, penalty = 4)
                )

        val cyberwareStats =
                mapOf(
                        "Neural Link" to
                                CyberwareStats(
                                        7,
                                        2,
                                        isFoundation = true,
                                        providesSlots = 5,
                                        slotCost = 0,
                                        capabilities = setOf("NEURAL_INTERFACE"),
                                        category = CyberwareCategory.NEURALWARE,
                                        providesSlotType = CyberwareCategory.NEURALWARE
                                ),
                        "Interface Plugs" to
                                CyberwareStats(
                                        7,
                                        2,
                                        requiresFoundation = "Neural Link",
                                        capabilities =
                                                setOf(
                                                        "VEHICLE_LINK",
                                                        "SMARTGUN_LINK",
                                                        "NEURAL_INTERFACE"
                                                ),
                                        category = CyberwareCategory.NEURALWARE,
                                        consumesSlotType = CyberwareCategory.NEURALWARE
                                ),
                        "Sandevistan" to
                                CyberwareStats(
                                        14,
                                        2,
                                        initiativeBonus = 3,
                                        requiresFoundation = "Neural Link",
                                        category = CyberwareCategory.NEURALWARE,
                                        slotCost =
                                                0 // Neuralware options don't take slots in the book
                                ),
                        "Kerenzikov" to
                                CyberwareStats(
                                        14,
                                        2,
                                        initiativeBonus = 2,
                                        requiresFoundation = "Neural Link",
                                        category = CyberwareCategory.NEURALWARE,
                                        slotCost = 0
                                ),
                        "Pain Editor" to
                                CyberwareStats(
                                        14,
                                        2,
                                        requiresFoundation = "Neural Link",
                                        category = CyberwareCategory.NEURALWARE,
                                        slotCost = 0
                                ),
                        "Cybereye" to
                                CyberwareStats(
                                        7,
                                        2,
                                        isFoundation = true,
                                        providesSlots = 3,
                                        slotCost = 0,
                                        category = CyberwareCategory.CYBEROPTIC,
                                        providesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "Targeting Scope" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cybereye",
                                        category = CyberwareCategory.CYBEROPTIC,
                                        consumesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "Image Enhance" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cybereye",
                                        skillModifiers =
                                                mapOf(
                                                        Skill.PERCEPTION to 2,
                                                        Skill.LIP_READING to 2,
                                                        Skill.CONCEAL_REVEAL_OBJECT to 2
                                                ),
                                        category = CyberwareCategory.CYBEROPTIC,
                                        consumesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "Radar/Sonar Implant" to
                                CyberwareStats(
                                        7,
                                        2,
                                        requiresFoundation = "Cybereye",
                                        skillModifiers = mapOf(Skill.PERCEPTION to 2),
                                        category = CyberwareCategory.CYBEROPTIC,
                                        consumesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "Anti-Dazzle" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cybereye",
                                        immunities = setOf(HazardType.BLINDING_FLASH),
                                        category = CyberwareCategory.CYBEROPTIC,
                                        consumesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "Low Light/Infrared/UV" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cybereye",
                                        capabilities = setOf("LOW_LIGHT_VISION"),
                                        category = CyberwareCategory.CYBEROPTIC,
                                        consumesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "TeleOptics" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cybereye",
                                        capabilities = setOf("TELESCOPIC_VISION"),
                                        category = CyberwareCategory.CYBEROPTIC,
                                        consumesSlotType = CyberwareCategory.CYBEROPTIC
                                ),
                        "Cyberaudio" to
                                CyberwareStats(
                                        7,
                                        2,
                                        isFoundation = true,
                                        providesSlots = 3,
                                        slotCost = 0,
                                        category = CyberwareCategory.CYBERAUDIO,
                                        providesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Amplified Hearing" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        skillModifiers = mapOf(Skill.PERCEPTION to 2),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Voice Stress Analyzer" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        skillModifiers =
                                                mapOf(
                                                        Skill.SOCIAL_READING to 2,
                                                        Skill.INTERROGATION to 2
                                                ),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Level Damper" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        immunities = setOf(HazardType.DEAFENING_SOUND),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Radio Communicator" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        capabilities = setOf("RADIO_COMMS"),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Bug Detector" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        capabilities = setOf("BUG_DETECTION"),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Homing Tracer" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        capabilities = setOf("HOMING_TRACER"),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Audiovox" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberaudio",
                                        skillModifiers = mapOf(Skill.PERSUASION to 2),
                                        capabilities = setOf("VOICE_MIMIC"),
                                        category = CyberwareCategory.CYBERAUDIO,
                                        consumesSlotType = CyberwareCategory.CYBERAUDIO
                                ),
                        "Nasal Filters" to
                                CyberwareStats(
                                        3,
                                        2,
                                        immunities = setOf(HazardType.AIRBORNE_TOXIN),
                                        category = CyberwareCategory.INTERNAL,
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                ),
                        "Cyberarm" to
                                CyberwareStats(
                                        14,
                                        2,
                                        isFoundation = true,
                                        providesSlots = 4,
                                        slotCost = 0,
                                        category = CyberwareCategory.CYBERARM,
                                        providesSlotType = CyberwareCategory.CYBERARM
                                ),
                        "Mantis Blades" to
                                CyberwareStats(
                                        14,
                                        2,
                                        requiresFoundation = "Cyberarm",
                                        category = CyberwareCategory.CYBERARM,
                                        consumesSlotType = CyberwareCategory.CYBERARM
                                ),
                        "Cyberleg" to
                                CyberwareStats(
                                        14,
                                        2,
                                        isFoundation = true,
                                        providesSlots = 3,
                                        slotCost = 0,
                                        category = CyberwareCategory.CYBERLEG,
                                        providesSlotType = CyberwareCategory.CYBERLEG
                                ),
                        "Jump Booster" to
                                CyberwareStats(
                                        7,
                                        2,
                                        requiresFoundation = "Cyberleg",
                                        skillModifiers = mapOf(Skill.ATHLETICS to 2),
                                        category = CyberwareCategory.CYBERLEG,
                                        consumesSlotType = CyberwareCategory.CYBERLEG
                                ),
                        "Skate Foot" to
                                CyberwareStats(
                                        3,
                                        2,
                                        requiresFoundation = "Cyberleg",
                                        moveBonus = 3,
                                        category = CyberwareCategory.CYBERLEG,
                                        consumesSlotType = CyberwareCategory.CYBERLEG
                                ),
                        "Grip Foot" to
                                CyberwareStats(
                                        7,
                                        2,
                                        requiresFoundation = "Cyberleg",
                                        capabilities = setOf("FULL_CLIMBING_SPEED"),
                                        category = CyberwareCategory.CYBERLEG,
                                        consumesSlotType = CyberwareCategory.CYBERLEG
                                ),
                        "Skin Weave" to
                                CyberwareStats(
                                        7,
                                        2,
                                        baseSP = 7,
                                        slotCost = 1,
                                        category = CyberwareCategory.EXTERNAL,
                                        consumesSlotType = CyberwareCategory.EXTERNAL
                                ),
                        "Subdermal Armor" to
                                CyberwareStats(
                                        14,
                                        2,
                                        baseSP = 11,
                                        slotCost = 1,
                                        category = CyberwareCategory.EXTERNAL,
                                        consumesSlotType = CyberwareCategory.EXTERNAL
                                ),
                        "Body Plating" to
                                CyberwareStats(
                                        14,
                                        4,
                                        baseSP = 13,
                                        armorPenalty = 2,
                                        category = CyberwareCategory.BORGWARE
                                ), // Borgware
                        "Linear Frame Beta" to
                                CyberwareStats(
                                        14,
                                        4,
                                        bodyOverride = 14,
                                        category = CyberwareCategory.BORGWARE,
                                        exclusivityGroup = "LINEAR_FRAME"
                                ), // Borgware
                        "Linear Frame Sigma" to
                                CyberwareStats(
                                        14,
                                        4,
                                        bodyOverride = 12,
                                        category = CyberwareCategory.BORGWARE,
                                        exclusivityGroup = "LINEAR_FRAME"
                                ), // Borgware
                        "MultiOptic Mount" to
                                CyberwareStats(
                                        14,
                                        4,
                                        isFoundation = true,
                                        providesSlots = 5,
                                        category = CyberwareCategory.BORGWARE,
                                        providesSlotType = CyberwareCategory.CYBEROPTIC
                                ), // Borgware: 5 extra optical slots
                        // Internal
                        "Enhanced Antibodies" to
                                CyberwareStats(
                                        14,
                                        2,
                                        healingBonus = 2,
                                        category = CyberwareCategory.INTERNAL,
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                ),
                        "Bionic Lungs" to
                                CyberwareStats(
                                        14,
                                        2,
                                        skillModifiers = mapOf(Skill.ENDURANCE to 2),
                                        capabilities = setOf("BREATHE_UNDERWATER"),
                                        category = CyberwareCategory.INTERNAL,
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                ),
                        "Toxin Binders" to
                                CyberwareStats(
                                        3,
                                        2,
                                        skillModifiers = mapOf(Skill.RESIST_TORTURE_DRUGS to 2),
                                        category = CyberwareCategory.INTERNAL,
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                ),
                        "Olfactory Boost" to
                                CyberwareStats(
                                        3,
                                        2,
                                        skillModifiers = mapOf(Skill.PERCEPTION to 2),
                                        category = CyberwareCategory.INTERNAL,
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                ),
                        "Tactile Boost" to
                                CyberwareStats(
                                        3,
                                        2,
                                        skillModifiers = mapOf(Skill.PERCEPTION to 2),
                                        category = CyberwareCategory.INTERNAL,
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                ),
                        // Neuralware
                        "Chipware Socket" to
                                CyberwareStats(
                                        7,
                                        2,
                                        requiresFoundation = "Neural Link",
                                        capabilities = setOf("SKILL_CHIP_SLOT"),
                                        category = CyberwareCategory.NEURALWARE,
                                        consumesSlotType = CyberwareCategory.NEURALWARE
                                ),
                        "Braindance Recorder" to
                                CyberwareStats(
                                        7,
                                        2,
                                        requiresFoundation = "Neural Link",
                                        capabilities = setOf("BRAINDANCE"),
                                        category = CyberwareCategory.NEURALWARE,
                                        consumesSlotType = CyberwareCategory.NEURALWARE
                                ),
                        // External
                        "Subdermal Grip" to
                                CyberwareStats(
                                        7,
                                        2,
                                        capabilities = setOf("SUBDERMAL_GRIP"),
                                        category =
                                                CyberwareCategory
                                                        .INTERNAL, // This is technically internal
                                        // but listed as external
                                        // sometimes? In RED it's
                                        // internal.
                                        consumesSlotType = CyberwareCategory.INTERNAL
                                )
                )
}
