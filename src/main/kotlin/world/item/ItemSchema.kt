package world.item

/**
 * Represents the base schema for all item instances in the Cyberpunk RED universe.
 * This class tracks the common attributes required for all items existing in the world.
 */
abstract class Item(
    val id: String,
    val name: String,
    val value: Int,
    val descriptionFlavor: String,
    val descriptionMechanics: String,
    val size: String,
    val weight: String,
    val location: String,
    val isConcealable: Boolean,
    val tags: Set<String>
)
