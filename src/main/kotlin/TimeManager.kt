class TimeManager {
    companion object {
        fun extractAndUpdateTime(responseText: String, gameState: GameState): String {
            var cleanText = responseText
            val timeRegex = Regex("\\[TIME_PASSED:\\s*(\\d+)\\]")
            val match = timeRegex.find(cleanText)
            
            if (match != null) {
                val minutes = match.groupValues[1].toLong()
                val oldTime = gameState.world.time
                gameState.world.time = gameState.world.time.plusMinutes(minutes)
                val newTime = gameState.world.time
                
                cleanText = cleanText.replace(match.value, "").trim()
                println("\n[System] Clock advanced by $minutes minutes. Current Time: ${gameState.world.getFormattedTime()}")

                // Check for Day Rollover (Natural Healing)
                val daysPassed = java.time.Duration.between(gameState.world.lastHealTime, newTime).toDays().toInt()
                if (daysPassed > 0) {
                    gameState.world.lastHealTime = gameState.world.lastHealTime.plusDays(daysPassed.toLong())
                    gameState.daysPendingHealing += daysPassed
                    EventManager.broadcast(GameEvent.DayRollover(daysPassed))
                }
                
                if (oldTime.monthValue != newTime.monthValue || oldTime.year != newTime.year) {
                    val monthsPassed = java.time.temporal.ChronoUnit.MONTHS.between(
                        oldTime.withDayOfMonth(1),
                        newTime.withDayOfMonth(1)
                    ).toInt()
                    
                    if (monthsPassed > 0) {
                        gameState.monthsPendingLifestyle += monthsPassed
                        EventManager.broadcast(GameEvent.MonthRollover(
                            oldTime.monthValue, newTime.monthValue,
                            oldTime.year, newTime.year
                        ))
                    }
                }
            }
            
            return cleanText
        }
    }
}
