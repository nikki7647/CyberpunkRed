package world.skill

import world.character.Skill
import world.character.Stat

object SkillDatabase {
    val skillStatMap: Map<Skill, Stat> = mapOf(
            // INT (16 skills)
            Skill.ANIMAL_HANDLING to Stat.INT,
            Skill.BUREAUCRACY to Stat.INT,
            Skill.CONCEAL_REVEAL_OBJECT to Stat.INT,
            Skill.CRIMINOLOGY to Stat.INT,
            Skill.CRYPTOGRAPHY to Stat.INT,
            Skill.DEDUCTION to Stat.INT,
            Skill.FINANCE to Stat.INT,
            Skill.GAMBLE to Stat.INT,
            Skill.KNOWLEDGE to Stat.INT,
            Skill.LIP_READING to Stat.INT,
            Skill.LOCAL_EXPERT to Stat.INT,
            Skill.PERCEPTION to Stat.INT,
            Skill.SCIENCE to Stat.INT,
            Skill.SURVIVAL to Stat.INT,
            Skill.TACTICS to Stat.INT,
            // REF (8 skills)
            Skill.ARCHERY to Stat.REF,
            Skill.AUTOFIRE to Stat.REF,
            Skill.DRIVE_LAND_VEHICLE to Stat.REF,
            Skill.HANDGUN to Stat.REF,
            Skill.HEAVY_WEAPONS to Stat.REF,
            Skill.PILOTING to Stat.REF,
            Skill.RIDING to Stat.REF,
            Skill.SHOULDER_ARMS to Stat.REF,
            // DEX (6 skills)
            Skill.ATHLETICS to Stat.DEX,
            Skill.BRAWLING to Stat.DEX,
            Skill.EVASION to Stat.DEX,
            Skill.MARTIAL_ARTS to Stat.DEX,
            Skill.MELEE_WEAPON to Stat.DEX,
            Skill.STEALTH to Stat.DEX,
            Skill.DANCE to Stat.DEX,
            // TECH (10 skills)
            Skill.ARTS to Stat.TECH,
            Skill.BASIC_TECH to Stat.TECH,
            Skill.CYBERTECH to Stat.TECH,
            Skill.DEMOLITIONS to Stat.TECH,
            Skill.ELECTRONICS_SECURITY_TECH to Stat.TECH,
            Skill.FORGERY to Stat.TECH,
            Skill.SLEIGHT_OF_HAND to Stat.TECH,
            Skill.MEDICINE to Stat.TECH,
            Skill.VEHICLE_TECH to Stat.TECH,
            Skill.WEAPONSTECH to Stat.TECH,
            Skill.PLAY_INSTRUMENT to Stat.TECH,
            // COOL (6 skills)
            Skill.ACTING to Stat.COOL,
            Skill.APPEARANCE to Stat.COOL,
            Skill.INTERROGATION to Stat.COOL,
            Skill.PERSUASION to Stat.COOL,
            Skill.STREETWISE to Stat.COOL,
            Skill.TRADING to Stat.COOL,
            // WILL (3 skills)
            Skill.CONCENTRATION to Stat.WILL,
            Skill.ENDURANCE to Stat.WILL,
            Skill.RESIST_TORTURE_DRUGS to Stat.WILL,
            // EMP (2 skills)
            Skill.SOCIAL_READING to Stat.EMP
    )

    fun getStatForSkill(skill: Skill): Stat {
        return skillStatMap[skill] ?: Stat.INT
    }
}
