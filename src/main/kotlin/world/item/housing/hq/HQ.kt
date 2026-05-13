package world.item.housing.hq

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.Housing
import world.item.housing.hq.improvement.Improvement
import world.util.NaturalInt

/**
 * Represents the Headquarters (HQ) functionality for a housing property. This class encapsulates
 * improvements and their limitations.
 */
class HQ(
        /** The housing property this HQ represents. */
        val housing: Housing,

        /** Initial list of improvements. */
        initialImprovements: MutableList<Improvement>,

        /** The set of characters that belong to this HQ's crew. */
        val crew: MutableSet<Character>,
) {
    init {
        require(initialImprovements.size <= housing.maxImprovements.value) {
            "Cannot initialize HQ: initial improvements (${initialImprovements.size}) exceeds max improvements (${housing.maxImprovements})"
        }
        require(initialImprovements.all { it::class in housing.allowedImprovementTypes }) {
            "Cannot initialize HQ: initial list contains improvements not allowed in this HQ type"
        }
    }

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
        if (_improvements.size >= housing.maxImprovements.value) {
            return false
        }

        if (improvement::class !in housing.allowedImprovementTypes) {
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
