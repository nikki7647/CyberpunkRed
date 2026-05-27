package world.time

import world.GameState
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class TimeAdvanceResult(
    val source: String,
    val minutes: Int,
    val oldTime: LocalDateTime,
    val newTime: LocalDateTime,
    val daysAddedToHealing: Int,
    val monthsAddedToLifestyle: Int,
    val monthsAddedToHousing: Int
)

object TimeAdvanceService {
    fun advanceByMinutes(gameState: GameState, minutes: Int, source: String): TimeAdvanceResult {
        require(minutes >= 0) { "minutes must be >= 0." }

        val oldTime = gameState.world.time
        if (minutes == 0) {
            return TimeAdvanceResult(
                source = source,
                minutes = 0,
                oldTime = oldTime,
                newTime = oldTime,
                daysAddedToHealing = 0,
                monthsAddedToLifestyle = 0,
                monthsAddedToHousing = 0
            )
        }

        val newTime = oldTime.plusMinutes(minutes.toLong())
        gameState.world.time = newTime

        val healingDays = fullDaysCrossed(gameState.world.lastHealTime, newTime)
        if (healingDays > 0) {
            gameState.daysPendingHealing += healingDays
            gameState.world.lastHealTime = gameState.world.lastHealTime.plusDays(healingDays.toLong())
        }

        val lifestyleMonths = fullMonthsCrossed(gameState.world.lastLifestyleBillingTime, newTime)
        if (lifestyleMonths > 0) {
            gameState.monthsPendingLifestyle += lifestyleMonths
            gameState.world.lastLifestyleBillingTime =
                gameState.world.lastLifestyleBillingTime.plusMonths(lifestyleMonths.toLong())
        }

        val housingMonths = fullMonthsCrossed(gameState.world.lastHousingBillingTime, newTime)
        if (housingMonths > 0) {
            gameState.monthsPendingHousingCost += housingMonths
            gameState.world.lastHousingBillingTime =
                gameState.world.lastHousingBillingTime.plusMonths(housingMonths.toLong())
        }

        return TimeAdvanceResult(
            source = source,
            minutes = minutes,
            oldTime = oldTime,
            newTime = newTime,
            daysAddedToHealing = healingDays,
            monthsAddedToLifestyle = lifestyleMonths,
            monthsAddedToHousing = housingMonths
        )
    }

    private fun fullDaysCrossed(from: LocalDateTime, to: LocalDateTime): Int {
        if (!to.isAfter(from)) return 0
        return ChronoUnit.DAYS.between(from, to).toInt()
    }

    private fun fullMonthsCrossed(from: LocalDateTime, to: LocalDateTime): Int {
        if (!to.isAfter(from)) return 0
        return ChronoUnit.MONTHS.between(from, to).toInt()
    }
}
