package world.item.housing.improvement

import world.item.housing.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * The Rent Reduction Improvement gives edgerunners who live in their property a break on the rent.
 * It also allows for expanding the occupancy of the property by adding additional beds through upgrades.
 */
class RentReduction(
    /** The original maximum occupancy the housing unit had before improvements. */
    val originalMaxOccupancy: PositiveInt,
    initialUpgradeLevel: NaturalInt = NaturalInt(0)
) : Improvement(
    maxUpgradeLevel = NaturalInt(originalMaxOccupancy.value),
    benefitsTable = Improvement.RENT_REDUCTION_BENEFITS(originalMaxOccupancy),
    initialUpgradeLevel = initialUpgradeLevel
) {

    companion object {
        /**
         * The Real Estate categories based on active housing classes, ordered by rent cost.
         * Used to calculate rent reductions.
         */
        val HOUSING_CATEGORIES = listOf(
            CubeHotel::class.simpleName!! to NaturalInt(500),
            CargoContainer::class.simpleName!! to NaturalInt(1000),
            StudioApartment::class.simpleName!! to NaturalInt(1500),
            TwoBedroomApartment::class.simpleName!! to NaturalInt(2500),
            BeavervilleHouse::class.simpleName!! to NaturalInt(5000),
            UpscaleConapt::class.simpleName!! to NaturalInt(7500),
            BeavervilleMcMansion::class.simpleName!! to NaturalInt(10000),
            LuxuryPenthouse::class.simpleName!! to NaturalInt(15000)
        )
    }
}
