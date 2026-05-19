package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Morale Boost is any improvement that improves the wellbeing of the tenants and makes it more 
 * comfortable or improves its amenities. This represents your tenants personalizing their space 
 * for fun rather than for reasons of utility. 
 *
 * This improvement is broad enough to cover most recreational and decorative upgrades, including 
 * arcade games, liquor cabinets, ping-pong tables, pool tables, saunas, home theaters, murals, 
 * basketball courts, clawfoot bathtubs, and antique fishnet leg lamps.
 *
 * Mechanical Effect: This Improvement reduces stress and, as a result, lowers the monthly 
 * Lifestyle Cost for all members of the tenants by 50eb.
 */
class MoraleBoost(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(7),
    benefitsTable = Improvement.MORALE_BOOST_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
