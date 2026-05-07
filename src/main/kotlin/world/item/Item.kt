package world.item

/**
 * Represents a generic item in the Cyberpunk RED universe.
 * This is the base class for Gear, Weapons, Armor, and Cyberware.
 */
abstract class Item(
    open val name: String,
    open val cost: Int,
    open val description: String,
    open val isConcealable: Boolean = false,
    open val weightCategory: WeightCategory = WeightCategory.NONE
)

enum class WeightCategory {
    NONE,
    LIGHT,
    MEDIUM,
    HEAVY,
    VERY_HEAVY,
    SUPER_HEAVY
}
