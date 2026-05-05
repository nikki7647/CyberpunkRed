import java.util.Scanner

/**
 * Handles the mechanical execution of [PURCHASE] tags.
 * Verifies funds and updates the player's eddies and inventory.
 */
object PurchaseHandler : InterruptionHandler {

    private var pendingPurchase: GameEvent.PurchaseRequested? = null

    init {
        // Subscribe to purchase events
        EventManager.subscribe { event ->
            if (event is GameEvent.PurchaseRequested) {
                pendingPurchase = event
            }
        }
    }

    override fun hasPendingInterruption(): Boolean {
        return pendingPurchase != null
    }

    override fun handle(gameState: GameState, scanner: Scanner): String? {
        val purchase = pendingPurchase ?: return null
        val player = gameState.player

        println("\n==================================================")
        println("           TRANSACTION PROCESSING")
        println("==================================================")
        println("Item: ${purchase.item}")
        println("Price: ${purchase.price}eb")
        println("Current Balance: ${player.eddies}eb")

        val resultStr: String
        if (player.eddies >= purchase.price) {
            // Deduct money
            player.eddies -= purchase.price
            
            // Add to inventory (if requested and it's a valid item)
            if (purchase.addToInventory && purchase.item.isNotBlank() && purchase.price > 0) {
                player.inventory.add(purchase.item)
            }
            
            resultStr = "[System] Success. Purchase of '${purchase.item}' processed. ${purchase.price}eb deducted. New Balance: ${player.eddies}eb. Narrate the acquisition."
            println("\n$resultStr")
        } else {
            resultStr = "[System Warning] Insufficient funds. Player has ${player.eddies}eb, but '${purchase.item}' costs ${purchase.price}eb. Transaction cancelled. Narrate the refusal."
            println("\n$resultStr")
        }

        // Clear the pending purchase
        pendingPurchase = null
        
        return resultStr
    }
}
