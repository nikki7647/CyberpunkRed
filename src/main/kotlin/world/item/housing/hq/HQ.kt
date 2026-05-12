package world.item.housing.hq

import kotlin.reflect.KClass
import world.item.housing.hq.improvement.Improvement
import world.character.Character

/**
 * Represents the Headquarters (HQ) functionality for a housing property.
 * This class encapsulates improvements and their limitations.
 */
class HQ(
    /** The maximum number of HQ improvements this property can support. */
    val maxImprovements: Int,

    /** The types of improvements allowed in this specific HQ. */
    val allowedTypes: Set<KClass<out Improvement>>,

    /** Initial list of improvements. */
    initialImprovements: MutableList<Improvement>,

    /** The set of characters that belong to this HQ's crew. */
    val crew: MutableSet<Character>,
) {
    /** Private backing field for HQ improvements. */
    private val _improvements: MutableList<Improvement> = initialImprovements

    /** A read-only view of the currently installed HQ improvements. */
    val improvements: List<Improvement>
        get() = _improvements

    /**
     * Adds an improvement to the HQ.
     * @return true if added successfully, false if capacity or type restrictions are violated.
     */
    fun addImprovement(improvement: Improvement): Boolean {
        if (_improvements.size >= maxImprovements) {
            return false
        }
        
        if (!allowedTypes.contains(improvement::class)) {
            return false
        }

        return _improvements.add(improvement)
    }

    /**
     * Removes an improvement from the HQ.
     * @return true if found and removed, false otherwise.
     */
    fun removeImprovement(improvement: Improvement): Boolean {
        return _improvements.remove(improvement)
    }
}
