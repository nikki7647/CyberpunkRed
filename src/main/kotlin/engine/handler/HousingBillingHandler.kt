package engine.handler

import world.GameState
import world.item.housing.Housing
import java.util.Scanner

object HousingBillingHandler : InterruptionHandler {

    override fun hasPendingInterruption(gameState: GameState): Boolean {
        return gameState.monthsPendingHousingCost > 0
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        if (!hasPendingInterruption(gameState)) return null

        val totalMonths = gameState.monthsPendingHousingCost
        val player = gameState.player
        val summary = mutableListOf<String>()

        if (totalMonths > 1) {
            println("You have $totalMonths months of housing expenses to settle.")
        }

        repeat(totalMonths) { monthIndex ->
            val monthNum = monthIndex + 1
            val housing = player.housingCapability?.tenantOf
            if (housing == null) {
                summary.add("Month $monthNum: no housing assigned; no housing cost charged.")
                return@repeat
            }

            val amount = housing.getMonthlyCost().value
            val isOwner = housing.owner?.id == player.id
            val feeLabel = when {
                housing.isCorpOwned() -> "corp monthly cost"
                isOwner -> "maintenance"
                else -> "rent"
            }

            if (amount <= 0) {
                if (isOwner) {
                    housing.HQ?.isMaintenancePaid = true
                }
                summary.add("Month $monthNum: $feeLabel is 0eb for housing '${housing.name}'.")
                return@repeat
            }

            println("\n==================================================")
            println("      HOUSING PAYMENT ($monthNum / $totalMonths)")
            println("==================================================")
            println("Housing: ${housing.name} [${housing.id}]")
            println("Charge Type: $feeLabel")
            println("Amount Due: ${amount}eb")
            println("Current Balance: ${player.eddies}eb")

            val paid = if (player.eddies >= amount) {
                choosePayment(scanner, amount, feeLabel, housing)
            } else {
                println("Insufficient funds for this charge.")
                false
            }

            if (paid) {
                player.eddies -= amount
                if (isOwner) {
                    housing.HQ?.isMaintenancePaid = true
                }
                summary.add("Month $monthNum: paid $amount eb for $feeLabel at '${housing.name}'.")
            } else {
                if (isOwner) {
                    housing.HQ?.isMaintenancePaid = false
                    summary.add("Month $monthNum: unpaid owner $feeLabel at '${housing.name}'. HQ maintenance marked unpaid.")
                } else {
                    evictPlayerFromHousing(player.id, housing)
                    summary.add("Month $monthNum: unpaid $feeLabel at '${housing.name}'. Player evicted.")
                }
            }
        }

        gameState.monthsPendingHousingCost = 0

        val result = "Housing cost processing complete for $totalMonths month(s). " +
            "${summary.joinToString(" ")} Current Balance: ${player.eddies}eb. " +
            "Concisely narrate consequences of housing payments and status changes."
        println("\n$result")
        return result
    }

    private fun choosePayment(scanner: Scanner, amount: Int, feeLabel: String, housing: Housing): Boolean {
        println("Do you want to pay this $feeLabel for '${housing.name}'?")
        println("1. Yes, pay ${amount}eb")
        println("2. No, do not pay")
        var choice = -1
        while (choice !in 1..2) {
            print("Select 1-2: ")
            val input = scanner.nextLine()
            choice = input.toIntOrNull() ?: -1
            if (choice !in 1..2) {
                println("Invalid selection. Please choose 1 or 2.")
            }
        }
        return choice == 1
    }

    private fun evictPlayerFromHousing(playerId: String, housing: Housing) {
        val tenant = housing.tenants.firstOrNull { it.id == playerId } ?: return
        housing.removeTenant(tenant)
        if (tenant.housingCapability?.tenantOf?.id == housing.id) {
            tenant.housingCapability?.tenantOf = null
        }
    }
}
