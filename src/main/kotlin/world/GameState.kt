package world

import world.character.Character
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.ceil



data class World(
        var location: String = "Night City - The Afterlife Bar",
        var time: LocalDateTime = LocalDateTime.of(2045, 1, 2, 20, 0),
        var lastHealTime: LocalDateTime = LocalDateTime.of(2045, 1, 2, 20, 0)
) {
    fun getFormattedTime(): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy - HH:mm")
        return time.format(formatter)
    }
}

data class SkillChoice(val id: Int, val skill: String, val dv: Int, val desc: String)

data class PurchaseRequest(val item: String, val price: Int, val addToInventory: Boolean = true)

data class GameState(
        val player: Character = Character(),
        val world: World = World(),
        var pendingSkillChoices: List<SkillChoice>? = null,
        var daysPendingHealing: Int = 0,
        var monthsPendingLifestyle: Int = 0,
        var pendingPurchase: PurchaseRequest? = null
)
