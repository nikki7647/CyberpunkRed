package world.item.housing

import world.item.housing.hq.HQ
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * Represents a "Cube" - the most basic and cramped housing option in Night City.
 * Typically found in Coffin Hotels.
 */
class CubeHotel(
    id: String,
    name: String,
    value: NaturalInt = NaturalInt(5000), // Purchase price estimate
    flavor: String,
    additionalMechanics: MutableList<String>,
    size: NaturalInt = NaturalInt(500),
    descriptors: MutableList<String>,
    location: String,
    monthlyRentOrHQMaintenance: NaturalInt = NaturalInt(500),
    isRented: Boolean,
    var maxOccupancy: PositiveInt = PositiveInt(1),
    baseSecurityDV: Int = 9, // Simple Electronic Lock
    hq: HQ? = null
) : Housing(
    id,
    name,
    value,
    flavor,
    additionalMechanics,
    size,
    descriptors,
    location,
    monthlyRentOrHQMaintenance,
    isRented,
    baseSecurityDV,
    hq
) {
    protected override fun generateNewHQForSelf(): HQ = HQ(this, NaturalInt(1), emptySet(), mutableListOf(), mutableSetOf())
}
