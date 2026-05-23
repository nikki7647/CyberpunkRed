package world.item.housing.corpOwnership

import world.util.NaturalInt

/**
 * Corporate ownership contract details attached to a housing object.
 *
 * If a housing has a non-null [CorpOwnership], it is treated as corp-owned.
 */
data class CorpOwnership(
    var monthlyCost: NaturalInt = NaturalInt(0),
    val contractConditions: MutableList<String> = mutableListOf()
)
