package world.item

/**
 * Represents the base schema for all item instances in the Cyberpunk RED universe.
 * This class tracks the common attributes required for all items existing in the world.
 */
abstract class Item(
    val id: String,
    val name: String,
    var value: Int,
    var descriptionFlavor: String,
    var descriptionMechanics: String,
    /**
     * The physical size/bulk of the item. 
     * 100 represents the total volume a standard player character can comfortably carry.
     */
    var size: Int,
    var isConcealable: Boolean,
    val tags: MutableSet<String>,
    var location: String
)
