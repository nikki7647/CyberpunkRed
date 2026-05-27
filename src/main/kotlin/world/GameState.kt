package world

import world.character.Player
import world.item.housing.HousingFactory
import utils.HousingUtil
import world.registry.CharacterRegistry
import world.registry.HousingRegistry
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class World(
        var location: String = "Night City - The Afterlife Bar",
        var time: LocalDateTime = LocalDateTime.of(2045, 1, 2, 20, 0),
        var lastHealTime: LocalDateTime = time.toLocalDate().atStartOfDay(),
        var lastLifestyleBillingTime: LocalDateTime = time.withDayOfMonth(1).toLocalDate().atStartOfDay(),
        var lastHousingBillingTime: LocalDateTime = time.withDayOfMonth(1).toLocalDate().atStartOfDay()
) {
    fun getFormattedTime(): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy - HH:mm")
        return time.format(formatter)
    }
}

data class SkillChoice(val id: Int, val skill: String, val dv: Int, val desc: String)

data class GameState(
        val player: Player = Player(),
        val world: World = World(),
        var pendingSkillChoices: List<SkillChoice>? = null,
        var daysPendingHealing: Int = 0,
        var monthsPendingLifestyle: Int = 0,
        var monthsPendingHousingCost: Int = 0
) {
    init {
        if (!CharacterRegistry.contains(player.id)) {
            CharacterRegistry.register(player)
        }

        val starterHousingId = "housing_player_starter_cargo_container"
        val starterHousing = HousingRegistry.get(starterHousingId) ?: HousingFactory.createInstance(
            category = "CargoContainer",
            id = starterHousingId,
            name = "Starter Cargo Container",
            flavor = "A weathered cargo container retrofit with a lock, cot, and flickering light strip.",
            descriptors = listOf("starter", "rented", "cargo_container"),
            location = "Night City - Watson Docks",
            isRented = true
        ).also { HousingRegistry.register(it) }

        HousingUtil.assignTenant(player, starterHousing)
    }
}
