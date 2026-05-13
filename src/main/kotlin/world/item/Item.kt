package world.item

import world.util.NaturalInt

/**
 * Represents the base schema for all item instances in the Cyberpunk RED universe.
 * This class tracks the common attributes required for all items existing in the world.
 */
abstract class Item(
    /** The unique identifier of this item instance in the game state. */
    val id: String,

    /** The name of the item (what it is called). */
    var name: String,

    /** The monetary value of the item in Eurobucks (eb). */
    var value: NaturalInt,

    /** A short description of the item to give it unique flavor in the world. */
    var flavor: String,

    /** List of non-quantifiable or schema-defying mechanics (for AI interpretation). */
    val additionalMechanics: MutableList<String> = mutableListOf(),

    /**
     * The physical size/bulk of the item. 
     * 100 represents the total volume a standard player character can comfortably carry.
     */
    var size: NaturalInt,

    /** Whether the item can be concealed while carried. */
    var isConcealable: Boolean,

    /** Catch-all strings for attributes not covered by the schema (for AI interpretation). */
    val descriptors: MutableList<String> = mutableListOf(),

    /** Where the item is currently located in the world. */
    var location: String
)
