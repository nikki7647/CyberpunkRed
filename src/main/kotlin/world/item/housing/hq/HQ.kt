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
        require(initialImprovements.map { it::class }.distinct().size == initialImprovements.size) {
            "Cannot initialize HQ: duplicate improvement types provided"
        }
    }

    /** Private backing field for HQ improvements. */
    private val _improvements: MutableList<Improvement> = initialImprovements

    /** A read-only view of the currently installed HQ improvements. */
    val improvements: List<Improvement>
        get() = _improvements

    /**
     * Adds an improvement to the HQ.
     * @throws IllegalStateException if capacity or duplication restrictions are violated.
     * @throws IllegalArgumentException if the improvement type is not allowed for this housing.
     */
    fun addImprovement(improvement: Improvement) {
        check(_improvements.size < housing.maxImprovements.value) {
            "Cannot add improvement: HQ has reached its maximum capacity of ${housing.maxImprovements.value} improvements."
        }

        check(_improvements.none { it::class == improvement::class }) {
            "Cannot add improvement: This HQ already contains a ${improvement::class.simpleName}."
        }

        require(improvement::class in housing.allowedImprovementTypes) {
            "Cannot add improvement: ${improvement::class.simpleName} is not allowed in this type of housing (${housing::class.simpleName})."
        }

        _improvements.add(improvement)
    }

    /**
     * Removes an improvement from the HQ.
     * @throws IllegalStateException if the improvement was not found.
     */
    fun removeImprovement(improvement: Improvement) {
        check(_improvements.remove(improvement)) {
            "Cannot remove improvement: ${improvement::class.simpleName} was not found in this HQ."
        }
    }
}
