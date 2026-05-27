package world.character

import world.character.capability.ArmorCapability
import world.character.capability.DispositionCapability
import world.character.capability.HousingCapability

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
 * @param eddiesCapability Character eddies capability (nullable).
 * @param inventoryCapability Character inventory capability (nullable).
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
    override var isAlive: Boolean = true
) : Character(
    id = id,
    displayName = displayName,
    location = location,
    isAlive = isAlive
) {
    var dispositionCapability: DispositionCapability? = null

    override fun getEffectiveStat(stat: Stat): Int? {
        return statCapability?.stats?.getStatLevel(stat)
    }

    override fun getEffectiveSkill(skill: Skill): Int? {
        return skillCapability?.skills?.getSkillLevel(skill)
    }

    override fun toString(): String {
        return buildString {
            appendLine(super@NPC.toString())
            appendLine(dispositionCapability?.toString() ?: "Disposition Capability: (not established)")
        }.trim()
    }
}
