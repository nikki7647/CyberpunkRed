package world.item.housing

import kotlin.reflect.KClass
import world.character.Character
import world.item.housing.hq.HQ
import world.item.housing.hq.improvement.EvidenceWall
import world.item.housing.hq.improvement.Improvement
import world.item.housing.hq.improvement.RentReduction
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
    val maxOccupancy: PositiveInt = PositiveInt(1),
    baseSecurityDV: Int = 9, // Simple Electronic Lock
    hq: HQ? = null,
    owner: Character?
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
    hq,
    owner = owner
) {
    override val allowedImprovementTypes: Set<KClass<out Improvement>> = setOf(
        EvidenceWall::class,
        RentReduction::class
    )
    override val maxImprovements: NaturalInt = NaturalInt(1)

    protected override fun generateNewHQForSelf(): HQ = HQ(this, mutableListOf(), mutableSetOf())
}
