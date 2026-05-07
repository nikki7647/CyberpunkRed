package world.character

enum class Skill(val associatedStat: Stat) {
    // INT (16 skills)
    ANIMAL_HANDLING(Stat.INT),
    BUREAUCRACY(Stat.INT),
    CONCEAL_REVEAL_OBJECT(Stat.INT),
    CRIMINOLOGY(Stat.INT),
    CRYPTOGRAPHY(Stat.INT),
    DEDUCTION(Stat.INT),
    FINANCE(Stat.INT), // accounting + business
    GAMBLE(Stat.INT),
    KNOWLEDGE(Stat.INT), // education + library_search
    LIP_READING(Stat.INT),
    LOCAL_EXPERT(Stat.INT),
    PERCEPTION(Stat.INT),
    SCIENCE(Stat.INT),
    SURVIVAL(Stat.INT), // tracking + wilderness_survival
    TACTICS(Stat.INT),
    // REF (8 skills)
    ARCHERY(Stat.REF),
    AUTOFIRE(Stat.REF),
    DRIVE_LAND_VEHICLE(Stat.REF),
    HANDGUN(Stat.REF),
    HEAVY_WEAPONS(Stat.REF),
    PILOTING(Stat.REF), // pilot_air_vehicle + pilot_sea_vehicle
    RIDING(Stat.REF),
    SHOULDER_ARMS(Stat.REF),
    // DEX (6 skills)
    ATHLETICS(Stat.DEX), // absorbs contortionist
    BRAWLING(Stat.DEX),
    EVASION(Stat.DEX),
    MARTIAL_ARTS(Stat.DEX),
    MELEE_WEAPON(Stat.DEX),
    STEALTH(Stat.DEX),
    DANCE(Stat.DEX),
    // TECH (10 skills)
    ARTS(Stat.TECH), // paint_draw_sculpt + photography_film + composition
    BASIC_TECH(Stat.TECH),
    CYBERTECH(Stat.TECH),
    DEMOLITIONS(Stat.TECH),
    ELECTRONICS_SECURITY_TECH(Stat.TECH),
    FORGERY(Stat.TECH),
    SLEIGHT_OF_HAND(Stat.TECH), // pick_lock + pick_pocket
    MEDICINE(Stat.TECH), // first_aid + paramedic
    VEHICLE_TECH(Stat.TECH), // air + land + sea vehicle tech
    WEAPONSTECH(Stat.TECH),
    // COOL (7 skills)
    ACTING(Stat.COOL),
    APPEARANCE(Stat.COOL), // personal_grooming + wardrobe_style
    INTERROGATION(Stat.COOL),
    PERSUASION(Stat.COOL), // absorbs bribery
    STREETWISE(Stat.COOL),
    TRADING(Stat.COOL),
    // WILL (3 skills)
    CONCENTRATION(Stat.WILL),
    ENDURANCE(Stat.WILL),
    RESIST_TORTURE_DRUGS(Stat.WILL),
    // EMP (2 skills)
    PLAY_INSTRUMENT(Stat.TECH),
    SOCIAL_READING(Stat.EMP); // conversation + human_perception

    companion object {
        fun fromString(name: String): Skill? {
            val normalized =
                    name.lowercase()
                            .replace("_", "")
                            .replace(" ", "")
                            .replace("/", "")
                            .replace("&", "")
            return values().find {
                it.name
                        .lowercase()
                        .replace("_", "")
                        .replace(" ", "")
                        .replace("/", "")
                        .replace("&", "") == normalized
            }
        }
    }
}

data class Skills(
        // INT (16 skills)
        private var animalHandling: Int = 2,
        private var bureaucracy: Int = 2,
        private var concealRevealObject: Int = 2,
        private var criminology: Int = 2,
        private var cryptography: Int = 2,
        private var deduction: Int = 2,
        private var finance: Int = 2,
        private var gamble: Int = 2,
        private var knowledge: Int = 2,
        private var lipReading: Int = 2,
        private var localExpert: Int = 2,
        private var perception: Int = 2,
        private var science: Int = 2,
        private var survival: Int = 2,
        private var tactics: Int = 2,
        // REF (8 skills)
        private var archery: Int = 2,
        private var autofire: Int = 2,
        private var driveLandVehicle: Int = 2,
        private var handgun: Int = 2,
        private var heavyWeapons: Int = 2,
        private var piloting: Int = 2,
        private var riding: Int = 2,
        private var shoulderArms: Int = 2,
        // DEX (6 skills)
        private var athletics: Int = 2,
        private var brawling: Int = 2,
        private var evasion: Int = 2,
        private var martialArts: Int = 2,
        private var meleeWeapon: Int = 2,
        private var stealth: Int = 2,
        private var dance: Int = 2,
        // TECH (10 skills)
        private var arts: Int = 2,
        private var basicTech: Int = 2,
        private var cybertech: Int = 2,
        private var demolitions: Int = 2,
        private var electronicsSecurityTech: Int = 2,
        private var forgery: Int = 2,
        private var sleightOfHand: Int = 2,
        private var medicine: Int = 2,
        private var vehicleTech: Int = 2,
        private var weaponstech: Int = 2,
        // COOL (7 skills)
        private var acting: Int = 2,
        private var appearance: Int = 2,
        private var interrogation: Int = 2,
        private var persuasion: Int = 2,
        private var streetwise: Int = 2,
        private var trading: Int = 2,
        // WILL (3 skills)
        private var concentration: Int = 2,
        private var endurance: Int = 2,
        private var resistTortureDrugs: Int = 2,
        // EMP (2 skills)
        private var playInstrument: Int = 2,
        private var socialReading: Int = 2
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
