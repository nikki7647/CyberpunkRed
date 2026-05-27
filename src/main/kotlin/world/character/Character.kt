package world.character

import world.character.capability.ArmorCapability
import world.character.capability.CombatCapability
import world.character.capability.CyberwareCapability
import world.character.capability.EddiesCapability
import world.character.capability.HousingCapability
import world.character.capability.HumanityCapability
import world.character.capability.InventoryCapability
import world.character.capability.IPCapability
import world.character.capability.LifestyleCapability
import world.character.capability.RoleCapability
import world.character.capability.SkillCapability
import world.character.capability.StatCapability

/**
 * Abstract base class for all simulation characters.
 *
 * Contains identity and optional capability buckets used by all character types.
 *
 * @param id Stable unique ID used as the canonical registry key.
 * @param displayName Human-readable name used in UI and narration.
 * @param location Current world location label.
 * @param isAlive Whether this character is currently alive in simulation state.
 * @param housingCapability Optional housing-association capability.
 * @param combatCapability Optional combat-state capability.
 * @param cyberwareCapability Optional cyberware capability.
 * @param eddiesCapability Optional eddies capability.
 * @param inventoryCapability Optional inventory capability.
 * @param roleCapability Optional role/rank capability.
 * @param statCapability Optional stats capability.
 * @param skillCapability Optional skills capability.
 * @param humanityCapability Optional humanity capability.
 * @param armorCapability Optional armor capability.
 * @param lifestyleCapability Optional lifestyle capability.
 * @param ipCapability Optional improvement points capability.
 */
abstract class Character(
    open val id: String,
    open var displayName: String,
    open var location: String = "Unknown",
    open var isAlive: Boolean = true,
    open var housingCapability: HousingCapability? = null,
    open var combatCapability: CombatCapability? = null,
    open var cyberwareCapability: CyberwareCapability? = null,
    open var eddiesCapability: EddiesCapability? = null,
    open var inventoryCapability: InventoryCapability? = null,
    open var roleCapability: RoleCapability? = null,
    open var statCapability: StatCapability? = null,
    open var skillCapability: SkillCapability? = null,
    open var humanityCapability: HumanityCapability? = null,
    open var armorCapability: ArmorCapability? = null,
    open var lifestyleCapability: LifestyleCapability? = null,
    open var ipCapability: IPCapability? = null
) {
    abstract fun getEffectiveStat(stat: Stat): Int?
    abstract fun getEffectiveSkill(skill: Skill): Int?

    override fun toString(): String {
        val sb = StringBuilder()
        sb.appendLine("Character: \"$displayName\" [ID: $id]")
        sb.appendLine("Type: ${this::class.simpleName}")
        sb.appendLine("\n--- Core ---")
        sb.appendLine("Location: $location")
        sb.appendLine("Alive: $isAlive")

        sb.appendLine("\n--- Capabilities ---")
        sb.appendLine(housingCapability?.toString() ?: "Housing Capability: (not established)")
        sb.appendLine(combatCapability?.toString() ?: "Combat Capability: (not established)")
        sb.appendLine(cyberwareCapability?.toString() ?: "Cyberware Capability: (not established)")
        sb.appendLine(eddiesCapability?.toString() ?: "Eddies Capability: (not established)")
        sb.appendLine(inventoryCapability?.toString() ?: "Inventory Capability: (not established)")
        sb.appendLine(roleCapability?.toString() ?: "Role Capability: (not established)")
        sb.appendLine(statCapability?.toString() ?: "Stat Capability: (not established)")
        sb.appendLine(skillCapability?.toString() ?: "Skill Capability: (not established)")
        sb.appendLine(humanityCapability?.toString() ?: "Humanity Capability: (not established)")
        sb.appendLine(armorCapability?.toString() ?: "Armor Capability: (not established)")
        sb.appendLine(lifestyleCapability?.toString() ?: "Lifestyle Capability: (not established)")
        sb.appendLine(ipCapability?.toString() ?: "IP Capability: (not established)")

        return sb.toString().trim()
    }
}
