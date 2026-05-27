package world.character.role

enum class RoleType {
    ROCKERBOY,
    SOLO,
    NETRUNNER,
    TECH,
    MEDTECH,
    MEDIA,
    EXEC,
    LAWMAN,
    FIXER,
    NOMAD;

    companion object {
        fun fromString(name: String): RoleType? {
            val normalized = name.lowercase().replace("_", "").replace(" ", "")
            return entries.find {
                it.name.lowercase().replace("_", "").replace(" ", "") == normalized
            }
        }
    }
}

@JvmInline
value class RoleRank(val value: Int) {
    init {
        require(value in 1..10) { "Role rank must be 1..10" }
    }
}

data class Role(
    val role: RoleType,
    var rank: RoleRank
) {
    fun ipCostForNextRank(): Int {
        require(rank.value < 10) { "Role is already at max rank 10." }
        val nextRank = rank.value + 1
        return 60 * nextRank
    }
}
