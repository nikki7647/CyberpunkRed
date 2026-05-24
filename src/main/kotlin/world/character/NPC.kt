package world.character

import world.character.capability.ArmorCapability
import world.character.capability.CombatCapability
import world.character.capability.CyberwareCapability
import world.character.capability.DispositionCapability
import world.character.capability.EconomyCapability
import world.character.capability.HousingCapability
import world.character.capability.HumanityCapability
import world.character.capability.LifestyleCapability
import world.character.capability.RoleCapability
import world.character.capability.SkillCapability
import world.character.capability.StatCapability

/**
 * Non-player character model used for world actors outside player control.
 *
 * @param id Stable unique ID used as the registry key.
 * @param displayName Human-readable NPC name.
 * @param location Current world location label for this NPC.
 * @param isAlive Whether the NPC is currently alive.
 * @param dispositionCapability NPC-specific social disposition/tag capability.
 * @param housingCapability Character housing capability (nullable).
 * @param combatCapability Character combat capability (nullable).
 * @param cyberwareCapability Character cyberware capability (nullable).
 * @param economyCapability Character economy capability (nullable).
 * @param roleCapability Character role capability (nullable).
 * @param statCapability Character stat capability (nullable).
 * @param skillCapability Character skill capability (nullable).
 * @param humanityCapability Character humanity capability (nullable).
 * @param armorCapability Character armor capability (nullable).
 * @param lifestyleCapability Character lifestyle capability (nullable).
 */
class NPC(
    override val id: String,
    override var displayName: String,
    override var location: String,
    override var isAlive: Boolean = true,
    dispositionCapability: DispositionCapability? = null,
    override var housingCapability: HousingCapability? = null,
    override var combatCapability: CombatCapability? = null,
    override var cyberwareCapability: CyberwareCapability? = null,
    override var economyCapability: EconomyCapability? = null,
    override var roleCapability: RoleCapability? = null,
    override var statCapability: StatCapability? = null,
    override var skillCapability: SkillCapability? = null,
    override var humanityCapability: HumanityCapability? = null,
    override var armorCapability: ArmorCapability? = null,
    override var lifestyleCapability: LifestyleCapability? = null
) : Character(
    id = id,
    displayName = displayName,
    location = location,
    isAlive = isAlive,
    housingCapability = housingCapability,
    combatCapability = combatCapability,
    cyberwareCapability = cyberwareCapability,
    economyCapability = economyCapability,
    roleCapability = roleCapability,
    statCapability = statCapability,
    skillCapability = skillCapability,
    humanityCapability = humanityCapability,
    armorCapability = armorCapability,
    lifestyleCapability = lifestyleCapability
) {
    var dispositionCapability: DispositionCapability? = dispositionCapability

    override fun toString(): String {
        return buildString {
            appendLine(super@NPC.toString())
            appendLine(dispositionCapability?.toString() ?: "Disposition Capability: (not established)")
        }.trim()
    }
}
