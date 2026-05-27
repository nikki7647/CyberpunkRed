package world.hustle

import utils.NaturalInt

data class HustleResult(
    val payoutEb: NaturalInt,
    val narrativeKey: String,
    val roll: Int
)
