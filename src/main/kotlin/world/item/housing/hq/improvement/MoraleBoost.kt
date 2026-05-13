package world.item.housing.hq.improvement

import world.util.NaturalInt

/**
 * A Morale Boost is any improvement that improves the wellbeing of the crew and makes it more 
 * comfortable or improves its amenities. This represents your crew personalizing their space 
 * for fun rather than for reasons of utility. 
 *
 * This improvement is broad enough to cover most recreational and decorative upgrades, including 
 * arcade games, liquor cabinets, ping-pong tables, pool tables, saunas, home theaters, murals, 
 * basketball courts, clawfoot bathtubs, and antique fishnet leg lamps.
 *
 * Mechanical Effect: This Improvement reduces stress and, as a result, lowers the monthly 
 * Lifestyle Cost for all members of the crew by 50eb.
 */
class MoraleBoost(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(7),
    benefitsTable = mapOf(
        0 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb.",
        1 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. At the " +
             "beginning of every month, each crew member can restore 1d6/2 Humanity (up to " +
             "their Maximum Humanity).",
        2 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. At the " +
             "beginning of every month, each crew member can restore 1d6/2 Humanity (up to " +
             "their Maximum Humanity). Members of the crew naturally heal as if their BODY was " +
             "1 point higher (stacks with Medbay).",
        3 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. Members of " +
             "the crew naturally heal as if their BODY was 1 point higher (stacks with " +
             "Medbay). At the beginning of every month, each crew member can restore 1d6 " +
             "Humanity (up to their Maximum Humanity).",
        4 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. Members of " +
             "the crew naturally heal as if their BODY was 1 point higher (stacks with " +
             "Medbay). At the beginning of every month, each crew member can restore 1d6 " +
             "Humanity (up to their Maximum Humanity). Fixer crew members gain a +2 to " +
             "Trading Checks when negotiating pay increases; non-Fixers can haggle to " +
             "increase pay by 20% as if they were a Fixer with Operator Rank 5.",
        5 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. Members of " +
             "the crew naturally heal as if their BODY was 1 point higher (stacks with " +
             "Medbay). At the beginning of every month, each crew member can restore 1d6 " +
             "Humanity (up to their Maximum Humanity). Fixer crew members gain a +2 to " +
             "Trading Checks when negotiating pay increases; non-Fixers can haggle to " +
             "increase pay by 20% as if they were a Fixer with Operator Rank 5. While " +
             "Hustling, members can roll twice on the table and take whichever outcome they " +
             "prefer.",
        6 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. Members of " +
             "the crew naturally heal as if their BODY was 1 point higher (stacks with " +
             "Medbay). At the beginning of every month, each crew member can restore 1d6 " +
             "Humanity (up to their Maximum Humanity). Fixer crew members gain a +2 to " +
             "Trading Checks when negotiating pay increases; non-Fixers can haggle to " +
             "increase pay by 20% as if they were a Fixer with Operator Rank 5. When " +
             "Hustling, members can roll twice on the table and gain income from both rolls.",
        7 to "Lowers the monthly Lifestyle Cost for all members of the crew by 50eb. Members of " +
             "the crew naturally heal as if their BODY was 1 point higher (stacks with " +
             "Medbay). Fixer crew members gain a +2 to Trading Checks when negotiating pay " +
             "increases; non-Fixers can haggle to increase pay by 20% as if they were a Fixer " +
             "with Operator Rank 5. When Hustling, members can roll twice on the table and " +
             "gain income from both rolls. At the beginning of every month, each crew member " +
             "can roll 1d6 twice and take the highest result to restore Humanity (up to their " +
             "Maximum Humanity)."
    ),
    initialUpgradeLevel = initialUpgradeLevel
)
