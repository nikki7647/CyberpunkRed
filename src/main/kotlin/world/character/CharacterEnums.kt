package world.character

enum class Stat {
    INT,
    REF,
    DEX,
    TECH,
    COOL,
    WILL,
    MOVE,
    BODY,
    EMP;

    companion object {
        fun fromString(name: String): Stat? {
            val normalized = name.uppercase().trim()
            return values().find { it.name == normalized }
        }
    }
}

enum class Lifestyle(val cost: Int) {
    KIBBLE(100),
    GENERIC_PREPAK(300),
    GOOD_PREPAK(600),
    FRESH_FOOD(1500),
    LUXURY(3000)
}

enum class HazardType {
    AIRBORNE_TOXIN,
    INJECTED_TOXIN,
    INGESTED_TOXIN,
    DRUG,
    BLINDING_FLASH,
    DEAFENING_SOUND
}

enum class CyberwareCategory {
    NEURALWARE,
    CYBEROPTIC,
    CYBERAUDIO,
    INTERNAL,
    EXTERNAL,
    CYBERARM,
    CYBERLEG,
    FASHIONWARE,
    BORGWARE
}

enum class Skill(val displayName: String) {
    // INT (16 skills)
    ANIMAL_HANDLING("animal_handling"),
    BUREAUCRACY("bureaucracy"),
    CONCEAL_REVEAL_OBJECT("conceal_reveal_object"),
    CRIMINOLOGY("criminology"),
    CRYPTOGRAPHY("cryptography"),
    DEDUCTION("deduction"),
    FINANCE("finance"), // accounting + business
    GAMBLE("gamble"),
    KNOWLEDGE("knowledge"), // education + library_search
    LIP_READING("lip_reading"),
    LOCAL_EXPERT("local_expert"),
    PERCEPTION("perception"),
    SCIENCE("science"),
    SURVIVAL("survival"), // tracking + wilderness_survival
    TACTICS("tactics"),
    // REF (8 skills)
    ARCHERY("archery"),
    AUTOFIRE("autofire"),
    DRIVE_LAND_VEHICLE("drive_land_vehicle"),
    HANDGUN("handgun"),
    HEAVY_WEAPONS("heavy_weapons"),
    PILOTING("piloting"), // pilot_air_vehicle + pilot_sea_vehicle
    RIDING("riding"),
    SHOULDER_ARMS("shoulder_arms"),
    // DEX (6 skills)
    ATHLETICS("athletics"), // absorbs contortionist
    BRAWLING("brawling"),
    EVASION("evasion"),
    MARTIAL_ARTS("martial_arts"),
    MELEE_WEAPON("melee_weapon"),
    STEALTH("stealth"),
    DANCE("dance"),
    // TECH (10 skills)
    ARTS("arts"), // paint_draw_sculpt + photography_film + composition
    BASIC_TECH("basic_tech"),
    CYBERTECH("cybertech"),
    DEMOLITIONS("demolitions"),
    ELECTRONICS_SECURITY_TECH("electronics_security_tech"),
    FORGERY("forgery"),
    SLEIGHT_OF_HAND("sleight_of_hand"), // pick_lock + pick_pocket
    MEDICINE("medicine"), // first_aid + paramedic
    VEHICLE_TECH("vehicle_tech"), // air + land + sea vehicle tech
    WEAPONSTECH("weaponstech"),
    // COOL (7 skills)
    ACTING("acting"),
    APPEARANCE("appearance"), // personal_grooming + wardrobe_style
    INTERROGATION("interrogation"),
    PERSUASION("persuasion"), // absorbs bribery
    STREETWISE("streetwise"),
    TRADING("trading"),
    // WILL (3 skills)
    CONCENTRATION("concentration"),
    ENDURANCE("endurance"),
    RESIST_TORTURE_DRUGS("resist_torture_drugs"),
    // EMP (2 skills)
    PLAY_INSTRUMENT("play_instrument"),
    SOCIAL_READING("social_reading"); // conversation + human_perception

    companion object {
        fun fromString(name: String): Skill? {
            val normalized =
                    name.lowercase()
                            .replace("_", "")
                            .replace(" ", "")
                            .replace("/", "")
                            .replace("&", "")
            return values().find {
                it.displayName
                        .lowercase()
                        .replace("_", "")
                        .replace(" ", "")
                        .replace("/", "")
                        .replace("&", "") == normalized
            }
        }
    }
}
