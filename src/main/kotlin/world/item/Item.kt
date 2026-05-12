package world.item

/**
 * Represents the base schema for all item instances in the Cyberpunk RED universe.
 * This class tracks the common attributes required for all items existing in the world.
 */
abstract class Item(
    /** The unique identifier of this item instance in the game state. */
    val id: String,

    /** The name of the item (what it is called). */
    val name: String,

    /** The monetary value of the item in Eurobucks (eb). */
    var value: Int,

    /** A short description of the item to give it unique flavor in the world. */
    var descriptionFlavor: String,

    /** Any non-quantifiable or schema-defying mechanics (for AI interpretation). */
    var descriptionMechanics: String,

    /**
     * The physical size/bulk of the item. 
     * 100 represents the total volume a standard player character can comfortably carry.
     */
    var size: Int,

    /** Whether the item can be concealed while carried. */
    var isConcealable: Boolean,

    /** Catch-all strings for attributes not covered by the schema (for AI interpretation). */
    val tags: MutableSet<String>,

    /** Where the item is currently located in the world. */
    var location: String
)
