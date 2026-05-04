import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.ceil



data class World(
        var location: String = "Night City - The Afterlife Bar",
        var time: LocalDateTime = LocalDateTime.of(2045, 1, 2, 20, 0)
) {
    fun getFormattedTime(): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy - HH:mm")
        return time.format(formatter)
    }
}

data class GameState(val player: Character = Character(), val world: World = World())
