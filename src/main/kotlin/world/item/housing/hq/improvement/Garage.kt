package world.item.housing.hq.improvement

/**
 * A Garage provides secure parking and a workspace for vehicles.
 */
class Garage(val capacity: Int, initialUpgradeLevel: Int = 0) : Improvement(
    maxUpgradeLevel = 1,
    benefitsTable = mapOf(
        0 to "As many as $capacity ground cars can park here.",
        1 to "As many as $capacity ground cars can park here. A Nomad crew member can spend one " +
             "week here (if all their vehicles are at full HP) to re-spec their Moto Role " +
             "Ability choices, swapping out upgrades or vehicles as desired."
    ),
    initialUpgradeLevel = initialUpgradeLevel
) {
}
