package world.item.housing.improvement

import world.util.NaturalInt

/** Represents an improvement that can be added to a housing property. */
abstract class Improvement(
        /** The maximum level this improvement can be upgraded to. */
        private val maxUpgradeLevel: NaturalInt,

        /** A mapping of upgrade levels to their respective narrative or mechanical benefits. */
        private val benefitsTable: Map<Int, String>,

        /** The starting upgrade level for this improvement instance. */
        initialUpgradeLevel: NaturalInt
) {
    init {
        require(initialUpgradeLevel.value <= maxUpgradeLevel.value) {
            "Initial upgrade level ($initialUpgradeLevel) cannot exceed max upgrade level " +
                    "($maxUpgradeLevel) for ${this::class.simpleName}."
        }
    }

    companion object {
        /** The standard cost for acquiring or upgrading an improvement. */
        const val IMPROVEMENT_AND_UPGRADE_IP_COST = 40

        /** Benefits table for Evidence Wall improvements by upgrade level. */
        val EVIDENCE_WALL_BENEFITS = mapOf(
            0 to "Provides a +2 bonus to Criminology, Knowledge, Deduction, Cryptography, Forgery, and " +
                 "Arts checks made inside the property.",
            1 to "Provides a +3 bonus to Lawman tenants and a +2 bonus to tenants in " +
                 "all other roles for Criminology, Knowledge, Deduction, Cryptography, Forgery, and " +
                 "Arts checks made in the property. Media tenants also gain +1 to Credibility Rank " +
                 "(Believability only) for related stories."
        )

        /** Benefits table for Garage improvements by upgrade level. */
        val GARAGE_BENEFITS = mapOf(
            0 to "All tenants can park their land vehicles here.",
            1 to "All tenants can park their land vehicles here. A Nomad tenant can spend one " +
                 "week here (if all their vehicles are at full HP) to re-spec their Moto Role " +
                 "Ability choices, swapping out upgrades or vehicles as desired."
        )

        /** Benefits table for Lockup improvements by upgrade level. */
        val LOCKUP_BENEFITS = mapOf(
            0 to "A soundproof place where a tenants can keep a single prisoner. Escape requires BODY 13+",
            1 to "A soundproof facility with separate cells for up to three prisoners. Escape requires " +
                 "BODY 13+. Lawmen gain a +2 bonus to Interrogation checks against prisoners held " +
                 "here for at least one day."
        )

        /** Benefits table for Lounge improvements by upgrade level. */
        val LOUNGE_BENEFITS = mapOf(
            0 to "During in-person meetings held in the Lounge, Fixer tenants gain a +2 bonus to " +
                 "Bureaucracy, Finance, Persuasion, Social Reading, and Trading checks.",
            1 to "During in-person meetings held in the Lounge, Fixer tenants gain a +2 bonus to " +
                 "Bureaucracy, Finance, Persuasion, Social Reading, and Trading checks. Additionally, " +
                 "Fixer and Media tenants gain a +2 bonus to all checks made to set up meetings " +
                 "with their professional networks (Contacts, Clients, Access, or Sources)."
        )

        /** Benefits table for Medbay improvements by upgrade level. */
        val MEDBAY_BENEFITS = mapOf(
            0 to "With access to a Medbay, tenants naturally heal as if their BODY was 2 points higher. " +
                 "Medtech tenants gain a +2 bonus to Medicine checks when using this facility.",
            1 to "With access to a Medbay, tenants naturally heal as if their BODY was 2 points higher. " +
                 "Medtech tenants gain a +2 bonus to Medicine checks when using this facility and " +
                 "can use Science to Upgrade, Fabricate, and Invent Street Drugs as if they were a " +
                 "Tech using the Maker Role Ability."
        )

        /** Benefits table for Morale Boost improvements by upgrade level. */
        val MORALE_BOOST_BENEFITS = mapOf(
            0 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb.",
            1 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. At the " +
                 "beginning of every month, each tenant member can restore 1d6/2 Humanity (up to " +
                 "their Maximum Humanity).",
            2 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. At the " +
                 "beginning of every month, each tenant member can restore 1d6/2 Humanity (up to " +
                 "their Maximum Humanity). Members of the tenants naturally heal as if their BODY was " +
                 "1 point higher (stacks with Medbay).",
            3 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. Members of " +
                 "the tenants naturally heal as if their BODY was 1 point higher (stacks with " +
                 "Medbay). At the beginning of every month, each tenant member can restore 1d6 " +
                 "Humanity (up to their Maximum Humanity).",
            4 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. Members of " +
                 "the tenants naturally heal as if their BODY was 1 point higher (stacks with " +
                 "Medbay). At the beginning of every month, each tenant member can restore 1d6 " +
                 "Humanity (up to their Maximum Humanity). Fixer tenant members gain a +2 to " +
                 "Trading Checks when negotiating pay increases; non-Fixers can haggle to " +
                 "increase pay by 20% as if they were a Fixer with Operator Rank 5.",
            5 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. Members of " +
                 "the tenants naturally heal as if their BODY was 1 point higher (stacks with " +
                 "Medbay). At the beginning of every month, each tenant member can restore 1d6 " +
                 "Humanity (up to their Maximum Humanity). Fixer tenant members gain a +2 to " +
                 "Trading Checks when negotiating pay increases; non-Fixers can haggle to " +
                 "increase pay by 20% as if they were a Fixer with Operator Rank 5. While " +
                 "Hustling, members can roll twice on the table and take whichever outcome they " +
                 "prefer.",
            6 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. Members of " +
                 "the tenants naturally heal as if their BODY was 1 point higher (stacks with " +
                 "Medbay). At the beginning of every month, each tenant member can restore 1d6 " +
                 "Humanity (up to their Maximum Humanity). Fixer tenant members gain a +2 to " +
                 "Trading Checks when negotiating pay increases; non-Fixers can haggle to " +
                 "increase pay by 20% as if they were a Fixer with Operator Rank 5. When " +
                 "Hustling, members can roll twice on the table and gain income from both rolls.",
            7 to "Lowers the monthly Lifestyle Cost for all members of the tenants by 50eb. Members of " +
                 "the tenants naturally heal as if their BODY was 1 point higher (stacks with " +
                 "Medbay). Fixer tenant members gain a +2 to Trading Checks when negotiating pay " +
                 "increases; non-Fixers can haggle to increase pay by 20% as if they were a Fixer " +
                 "with Operator Rank 5. When Hustling, members can roll twice on the table and " +
                 "gain income from both rolls. At the beginning of every month, each tenant member " +
                 "can roll 1d6 twice and take the highest result to restore Humanity (up to their " +
                 "Maximum Humanity)."
        )

        /** 
         * Function that generates the benefits table for Rent Reduction improvements, 
         * dynamically building it based on the original maximum occupancy.
         */
        val RENT_REDUCTION_BENEFITS: (world.util.PositiveInt) -> Map<Int, String> = { originalMaxOccupancy ->
            (0..originalMaxOccupancy.value).associateWith { level ->
                val baseBenefit = "Refer to the RentReduction.HOUSING_CATEGORIES table with the current housing class " +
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
            }
        }

        /** Benefits table for Server Room improvements by upgrade level. */
        val SERVER_ROOM_BENEFITS = mapOf(
            0 to "The property now has a NET Architecture (20,000eb budget).",
            1 to "The property now has a NET Architecture (20,000eb budget). Additionally, a Netrunner " +
                 "tenant can use Electronics/Security Tech to Upgrade, Fabricate, and Invent " +
                 "Cyberdecks, Cyberdeck Hardware, and Cyberdeck Programs as if they were a Tech " +
                 "using the Maker Role Ability. The Netrunner's Upgrade, Fabrication, or Invention " +
                 "Expertise is equal to their Interface Rank for this purpose."
        )

        /** Benefits table for Training Area improvements by upgrade level. */
        val TRAINING_AREA_BENEFITS = mapOf(
            0 to "tenants can use one week of downtime to Practice one Skill: Athletics, " +
                 "Archery, Autofire, Brawling, Evasion, Handgun, Heavy Weapons, Martial Arts, " +
                 "Melee Weapon, or Shoulder Arms. Gains a +1 bonus until next IP reward or " +
                 "until Practicing again.",
            1 to "tenants can use one week of downtime to Practice one Skill (Athletics, " +
                 "Archery, Autofire, Brawling, Evasion, Handgun, Heavy Weapons, Martial Arts, " +
                 "Melee Weapon, or Shoulder Arms) for a +1 bonus. Additionally, Solo tenants " +
                 "can select two different Skills from the list; both are considered Practiced."
        )

        /** Benefits table for Workshop improvements by upgrade level. */
        val WORKSHOP_BENEFITS = mapOf(
            0 to "Whenever a Tech tenant uses Upgrade, Fabrication, or Invention Maker " +
                 "Expertise in the Workshop, they can assign an equal amount of time to a second " +
                 "project without spending additional downtime.",
            1 to "Whenever a Tech tenant uses Upgrade, Fabrication, or Invention Maker " +
                 "Expertise in the Workshop, they can assign an equal amount of time to a second " +
                 "AND a third project without spending additional downtime."
        )

        /** Benefits table for Workstation improvements by upgrade level. */
        val WORKSTATION_BENEFITS = mapOf(
            0 to "Improves one Exec Team Member (chosen when purchased). This Team Member is " +
                 "considered a full tenant: they gain IP/Cash alongside their Exec. They " +
                 "are loyal to their Exec, not the Corp. If the Workstation is lost, they stop " +
                 "gaining IP/Cash but keep previous benefits.",
            1 to "Improved Team Members no longer use the Loyalty System; they remain loyal unless " +
                 "actively betrayed. If this Upgraded Workstation is lost, the tenants MUST restore " +
                 "it before spending property IP on anything else. If they fail to do so, the Improved " +
                 "Team Member returns to the Corporation and is replaced by a standard Team Member."
        )
    }

    /** The current level of upgrades applied to this improvement. */
    var upgradeLevel: NaturalInt = initialUpgradeLevel
        private set

    /** Calculates the total IP value/cost of this improvement based on its current level. */
    fun getIpValue(): Int = IMPROVEMENT_AND_UPGRADE_IP_COST * (upgradeLevel.value + 1)

    /**
     * Retrieves the narrative or mechanical benefit associated with the current upgrade level.
     * @throws RuntimeException if the benefits table does not contain an entry for the current
     * level.
     */
    fun getBenefit(): String {
        return benefitsTable[upgradeLevel.value]
                ?: throw RuntimeException(
                        "${this::class.simpleName} benefit table missing entry for level: $upgradeLevel"
                )
    }

    /**
     * Attempts to upgrade the improvement.
     * @throws IllegalStateException if the maximum upgrade level has already been reached.
     */
    fun upgrade() {
        check(upgradeLevel.value < maxUpgradeLevel.value) {
            "Cannot upgrade ${this::class.simpleName}: Maximum upgrade level (${maxUpgradeLevel.value}) has already been reached."
        }
        upgradeLevel = NaturalInt(upgradeLevel.value + 1)
    }
}
