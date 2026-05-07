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

data class Stats(
    private var int: Int = 5, // Intelligence
    private var ref: Int = 7, // Reflexes (Shooting/Driving)
    private var dex: Int = 6, // Dexterity (Dodging/Melee)
    private var tech: Int = 4, // Technique (Fixing/Crafting)
    private var cool: Int = 6, // Cool (Persuasion/Intimidation)
    private var will: Int = 5, // Willpower (Mental fortitude)
    private var move: Int = 5, // Movement speed
    private var body: Int = 6, // Physical strength/toughness
    private var emp: Int = 4 // Empathy (Humanity capacity)
) {
    fun getStatLevel(stat: Stat): Int {
        return when (stat) {
            Stat.INT -> int
            Stat.REF -> ref
            Stat.DEX -> dex
            Stat.TECH -> tech
            Stat.COOL -> cool
            Stat.WILL -> will
            Stat.MOVE -> move
            Stat.BODY -> body
            Stat.EMP -> emp
        }
    }
}
