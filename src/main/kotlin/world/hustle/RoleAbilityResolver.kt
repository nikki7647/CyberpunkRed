package world.hustle

import utils.NaturalInt
import utils.DiceRollUtil
import world.character.Character
import world.character.role.RoleRank
import world.character.role.RoleType

object RoleAbilityResolver {
    private enum class RankBand { ONE_TO_FOUR, FIVE_TO_SEVEN, EIGHT_TO_TEN }
    private data class HustleEntry(
        val text: String,
        val payoutsByRankBand: IntArray
    )

    // Indexed as [roll - 1].
    private val hustleEntriesByRole: Map<RoleType, Array<HustleEntry>> = mapOf(
        RoleType.ROCKERBOY to arrayOf(
            HustleEntry("Played a small local gig.", intArrayOf(200, 300, 600)),
            HustleEntry("No gigs or jobs to be had this week.", intArrayOf(0, 100, 300)),
            HustleEntry("Played a big gig for a rich Corporate or Local Personality.", intArrayOf(300, 500, 800)),
            HustleEntry("Got some royalties in for your most recent Data Pool download.", intArrayOf(300, 500, 800)),
            HustleEntry("Opening act for a Big-Name group.", intArrayOf(300, 500, 800)),
            HustleEntry("Personal appearance netted you a large fee.", intArrayOf(200, 300, 600))
        ),
        RoleType.SOLO to arrayOf(
            HustleEntry("Bodyguard work, low-end client.", intArrayOf(100, 200, 500)),
            HustleEntry("Bodyguard work, high-end client.", intArrayOf(200, 300, 600)),
            HustleEntry("Difficult hit or extraction.", intArrayOf(200, 300, 600)),
            HustleEntry("Hired out as muscle to a Fixer, Corp, or Gang.", intArrayOf(100, 200, 500)),
            HustleEntry("Attracted undue attention, had to lay low.", intArrayOf(0, 100, 300)),
            HustleEntry("Basic enforcer or hitman work for a local Corp.", intArrayOf(100, 200, 500))
        ),
        RoleType.NETRUNNER to arrayOf(
            HustleEntry("Cracked a small system and sold the data.", intArrayOf(100, 200, 500)),
            HustleEntry("Cracked a major Corporate system and sold the data.", intArrayOf(200, 300, 600)),
            HustleEntry("You got sidetracked and didn’t hack anything this week.", intArrayOf(0, 100, 300)),
            HustleEntry("Found a valuable data cache in an abandoned system and sold it.", intArrayOf(200, 300, 600)),
            HustleEntry("Brought down a major system with ransomware and got paid off to uninstall it.", intArrayOf(200, 300, 600)),
            HustleEntry("Sabotaged or otherwise disabled a major system for a faceless client.", intArrayOf(200, 300, 600))
        ),
        RoleType.TECH to arrayOf(
            HustleEntry("No jobs this week.", intArrayOf(0, 100, 300)),
            HustleEntry("Rebuilt some tech you scavenged in the Combat Zone.", intArrayOf(100, 200, 500)),
            HustleEntry("Helped a client break into some place or installed security systems for a client.", intArrayOf(200, 300, 600)),
            HustleEntry("Did some modifications or repairs to some cybertech.", intArrayOf(100, 200, 500)),
            HustleEntry("Did some modifications or repairs to some weapons.", intArrayOf(100, 200, 500)),
            HustleEntry("Sabotaged or otherwise disabled something for a client.", intArrayOf(100, 200, 500))
        ),
        RoleType.MEDTECH to arrayOf(
            HustleEntry("Patched up someone after a firefight.", intArrayOf(100, 200, 500)),
            HustleEntry("Sold cyberware from a \"failed\" medical case.", intArrayOf(200, 300, 600)),
            HustleEntry("Helped Trauma Team on some backup work when they were overloaded.", intArrayOf(100, 200, 500)),
            HustleEntry("Did some minor \"free clinic\" work for locals. You can’t eat goodwill though.", intArrayOf(0, 100, 300)),
            HustleEntry("Did a major medical procedure for a very well-heeled client.", intArrayOf(200, 300, 600)),
            HustleEntry("Designed and delivered medicines or street drugs to a client.", intArrayOf(100, 200, 500))
        ),
        RoleType.MEDIA to arrayOf(
            HustleEntry("Wrote an expose that covered a major topic, made a big sale.", intArrayOf(300, 500, 800)),
            HustleEntry("Wrote a popular \"puff piece\" that got you some notice and some cash.", intArrayOf(200, 300, 600)),
            HustleEntry("Did some boring ad writing to pay the bills.", intArrayOf(200, 300, 600)),
            HustleEntry("Exposed a big story that got you a few enemies and some cash.", intArrayOf(200, 300, 600)),
            HustleEntry("No good stories or leads this week.", intArrayOf(0, 100, 300)),
            HustleEntry("Wrote an expose that blew the lid off a major topic.", intArrayOf(300, 500, 800))
        ),
        RoleType.LAWMAN to arrayOf(
            HustleEntry("Made a few minor busts, business as usual.", intArrayOf(100, 200, 500)),
            HustleEntry("Got a reward from a grateful citizen. Or was it a bribe?", intArrayOf(200, 300, 600)),
            HustleEntry("Bust went bad, and it came out of your salary.", intArrayOf(0, 100, 300)),
            HustleEntry("Nothing much happened this week. Collected a paycheck and that was it.", intArrayOf(100, 200, 500)),
            HustleEntry("Pulled off a major drug or smuggling bust and gained a bonus from the boss.", intArrayOf(200, 300, 600)),
            HustleEntry("Took down a big gang and got some of a \"civil seizure\" bonus.", intArrayOf(200, 300, 600))
        ),
        RoleType.EXEC to arrayOf(
            HustleEntry("Landed a moderate success on a project, earned a reward bonus.", intArrayOf(300, 500, 800)),
            HustleEntry("Nothing much happened, and Corporate was unimpressed. Lost a bonus.", intArrayOf(0, 100, 300)),
            HustleEntry("Collected a paycheck and that was it.", intArrayOf(200, 300, 600)),
            HustleEntry("Got some dirt on a rival and used it to score a bonus.", intArrayOf(300, 500, 800)),
            HustleEntry("Pulled off a major project success and gained a bonus from the Head Office.", intArrayOf(300, 500, 800)),
            HustleEntry("Took out a legitimate target that was threatening a job and took their funding.", intArrayOf(200, 300, 600))
        ),
        RoleType.FIXER to arrayOf(
            HustleEntry("Got a Media some information for a good bribe.", intArrayOf(200, 300, 600)),
            HustleEntry("Got a Rocker a good Gig for your 12% fee.", intArrayOf(200, 300, 600)),
            HustleEntry("Helped a client locate a desirable item they needed and got a cut.", intArrayOf(200, 300, 600)),
            HustleEntry("Deal went south; you’re keeping your head down till it blows over.", intArrayOf(0, 100, 300)),
            HustleEntry("Got a Solo or Netrunner a profitable \"job\" and took your agency fee.", intArrayOf(200, 300, 600)),
            HustleEntry("Brought in a rare, illegal, or very hard to get item for a client.", intArrayOf(300, 500, 800))
        ),
        RoleType.NOMAD to arrayOf(
            HustleEntry("Made a legit shipment.", intArrayOf(100, 200, 500)),
            HustleEntry("Protected a shipment.", intArrayOf(100, 200, 500)),
            HustleEntry("Smuggled some small contraband.", intArrayOf(100, 200, 500)),
            HustleEntry("Smuggled a huge shipment.", intArrayOf(200, 300, 600)),
            HustleEntry("Delivered a client safely to destination.", intArrayOf(100, 200, 500)),
            HustleEntry("Couldn’t find work this week, legit or otherwise.", intArrayOf(0, 100, 300))
        )
    )

    fun abilitySummary(character: Character): String {
        val roleState = character.roleCapability?.role ?: throw IllegalStateException(
            buildMissingCapabilitiesError(character)
        )
        val role = roleState.role
        val rank = roleState.rank

        val abilityName = when (role) {
            RoleType.ROCKERBOY -> "Charismatic Impact"
            RoleType.SOLO -> "Combat Awareness"
            RoleType.NETRUNNER -> "Interface"
            RoleType.TECH -> "Maker"
            RoleType.MEDTECH -> "Medicine"
            RoleType.MEDIA -> "Credibility"
            RoleType.EXEC -> "Teamwork"
            RoleType.LAWMAN -> "Backup"
            RoleType.FIXER -> "Operator"
            RoleType.NOMAD -> "Moto"
        }
        return "$abilityName (Rank ${rank.value})"
    }

    fun hustle(character: Character): HustleResult {
        val roleState = character.roleCapability?.role ?: throw IllegalStateException(
            buildMissingCapabilitiesError(character)
        )
        if (character.eddiesCapability == null) {
            throw IllegalStateException(buildMissingCapabilitiesError(character))
        }
        val role = roleState.role
        val rank = roleState.rank
        val roll = DiceRollUtil.roll1d6()

        val rankBand = when (rank.value) {
            in 1..4 -> RankBand.ONE_TO_FOUR
            in 5..7 -> RankBand.FIVE_TO_SEVEN
            in 8..10 -> RankBand.EIGHT_TO_TEN
            else -> error("Unsupported role rank ${rank.value}.")
        }

        val entries = hustleEntriesByRole[role] ?: error("No hustle table for role $role.")
        val entry = entries[roll - 1]
        val payoutEb = entry.payoutsByRankBand[rankBand.ordinal]

        return HustleResult(
            payoutEb = NaturalInt(payoutEb),
            narrativeKey = entry.text,
            roll = roll
        )
    }

    private fun buildMissingCapabilitiesError(character: Character): String {
        val missing = mutableListOf<String>()
        if (character.roleCapability == null) {
            missing.add("RoleCapability")
        }
        if (character.eddiesCapability == null) {
            missing.add("EddiesCapability")
        }
        return "Character '${character.id}' missing capabilities: ${missing.joinToString(", ")}."
    }
}
