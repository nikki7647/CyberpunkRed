package world.item.housing.improvement

/**
 * Improvement container attached to a housing object.
 *
 * A null HQ means the housing currently has no installed improvements.
 */
data class HQ(
    val improvements: MutableList<Improvement> = mutableListOf(),
    var isMaintenancePaid: Boolean = true
)
