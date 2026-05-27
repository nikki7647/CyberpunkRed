package utils

/**
 * Utility for Cyberpunk RED dice mechanics.
 */
object DiceRollUtil {
    fun roll1d6(): Int = (1..6).random()

    /**
     * Performs a standard Cyberpunk RED 1d10 roll with exploding (10) and imploding (1) logic.
     * Returns a Pair of (Total including base, Breakdown string).
     */
    fun roll1d10ForCheck(base: Int): Pair<Int, String> {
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
}
