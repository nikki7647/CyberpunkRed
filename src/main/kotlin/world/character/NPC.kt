package world.character

/**
 * Non-player character model used for world actors outside player control.
 *
 * This class intentionally stays lightweight and can be extended later with
 * richer NPC tiers or specialized behaviors.
 *
 * @param id Stable unique ID used as the registry key.
 * @param displayName Human-readable NPC name.
 * @param location Current world location label for this NPC.
 * @param dispositionToPlayer Scalar relationship value toward the player.
 * @param tags Lightweight metadata tags for routing/filtering NPC behavior.
 * @param isAlive Whether the NPC is currently alive.
 * @param cyberware Installed cyberware identifiers.
 * @param inventory Item identifiers currently carried by the NPC.
 * @param eddies Current Eurodollar balance.
 * @param ownedHousings Housing IDs currently owned by this NPC.
 */
class NPC(
    override val id: String,
    override var displayName: String,
    var location: String,
    var dispositionToPlayer: Int = 0,
    var tags: MutableSet<String> = mutableSetOf(),
    override var isAlive: Boolean = true,
    override var cyberware: MutableList<String> = mutableListOf(),
    override var inventory: MutableList<String> = mutableListOf(),
    override var eddies: Int = 0,
    override var ownedHousings: MutableList<String> = mutableListOf()
) : Character(
    id = id,
    displayName = displayName,
    isAlive = isAlive,
    cyberware = cyberware,
    inventory = inventory,
    eddies = eddies,
    ownedHousings = ownedHousings
)
