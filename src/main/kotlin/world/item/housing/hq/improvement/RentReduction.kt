package world.item.housing.hq.improvement

import world.item.housing.*
import world.util.NaturalInt
import world.util.PositiveInt

/**
 * The Rent Reduction Improvement gives edgerunners who live in their HQ a break on the rent.
 * It also allows for expanding the occupancy of the HQ by adding additional beds through upgrades.
 */
class RentReduction(
    /** The original maximum occupancy the housing unit had before improvements. */
    val originalMaxOccupancy: PositiveInt,
    initialUpgradeLevel: NaturalInt = NaturalInt(0)
) : Improvement(
    maxUpgradeLevel = NaturalInt(originalMaxOccupancy.value),
    benefitsTable = (0..originalMaxOccupancy.value).associateWith { level ->
        val baseBenefit = "Refer to the $HOUSING_CATEGORIES table with the current housing class " +
                "to calculate the new rent. This improvement treats the cost of rent as if it were one " +
                "category lower (Cube Hotel rent drops to 100eb.). If the housing is not rented, " +
                "this provides no benefit. If the current rent is already lower than the new reduced " +
                "rent, keep the lower value."
        if (level == 0) {
            baseBenefit
        } else {
            "$baseBenefit Adds space for $level additional tenant(s) without increasing " +
                    "the housing cost."
        }
    },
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
