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
    val size: Int,
    val weight: Int,
    val location: String,
    val isConcealable: Boolean,
    val tags: Set<String>
)

/**
 * Interface for items that can be stacked (e.g., Ammo, Meds, Money).
 */
interface Stackable {
    var quantity: Int
}
