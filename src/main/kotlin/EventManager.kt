/**
 * A lightweight event bus for engine-level triggers. Allows components to communicate without
 * direct coupling.
 */
object EventManager {
    private val listeners = mutableListOf<(GameEvent) -> Unit>()

    /** Subscribe to all game events. */
    fun subscribe(listener: (GameEvent) -> Unit) {
        listeners.add(listener)
    }

    /** Broadcast an event to all subscribers. */
    fun broadcast(event: GameEvent) {
        listeners.forEach { it(event) }
    }
}

/** Sealed class representing all possible engine triggers. */
sealed class GameEvent {
    /** Triggered when the in-game clock crosses a month boundary. */
    data class MonthRollover(
            val oldMonth: Int,
            val newMonth: Int,
            val oldYear: Int,
            val newYear: Int
    ) : GameEvent()

    /**
     * Triggered when Gemini proposes a list of skill approaches.
     */
    data class SkillChoiceRequired(val choices: List<SkillChoice>) : GameEvent()

    /**
     * Triggered when Gemini emits a [PURCHASE] tag.
     */
    data class PurchaseRequested(val item: String, val price: Int, val addToInventory: Boolean = true) : GameEvent()
}
