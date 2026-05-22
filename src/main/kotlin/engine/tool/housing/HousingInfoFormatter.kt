package engine.tool.housing

import java.security.MessageDigest
import world.item.housing.Housing
import world.item.housing.implementable.CorpOwnedHousing

object HousingInfoFormatter {

    data class FormattedHousingInfo(
        val text: String,
        val snapshotToken: String
    )

    fun format(housing: Housing): FormattedHousingInfo {
        val snapshotToken = computeSnapshotToken(housing)
        val sb = StringBuilder()

        sb.appendLine(housing.toString())
        sb.appendLine()
        sb.appendLine("--- Indexed Lists ---")
        sb.appendLine("Descriptors:")
        if (housing.descriptors.isEmpty()) {
            sb.appendLine("(none)")
        } else {
            housing.descriptors.forEachIndexed { index, value ->
                sb.appendLine("[D${index + 1}] $value")
            }
        }

        sb.appendLine("Additional Mechanics:")
        if (housing.additionalMechanics.isEmpty()) {
            sb.appendLine("(none)")
        } else {
            housing.additionalMechanics.forEachIndexed { index, value ->
                sb.appendLine("[M${index + 1}] $value")
            }
        }

        if (housing is CorpOwnedHousing) {
            sb.appendLine("Contract Conditions:")
            if (housing.contractConditions.isEmpty()) {
                sb.appendLine("(none)")
            } else {
                housing.contractConditions.forEachIndexed { index, value ->
                    sb.appendLine("[C${index + 1}] $value")
                }
            }
        }

        sb.appendLine()
        sb.appendLine("Snapshot Token: $snapshotToken")
        sb.appendLine("Note: Re-read housing before index-based removals if state may have changed.")

        return FormattedHousingInfo(
            text = sb.toString().trim(),
            snapshotToken = snapshotToken
        )
    }

    fun computeSnapshotToken(housing: Housing): String {
        val descriptorsPart = "D:${housing.descriptors.size}|" + housing.descriptors.joinToString("||")
        val mechanicsPart = "M:${housing.additionalMechanics.size}|" + housing.additionalMechanics.joinToString("||")
        val contractsPart = if (housing is CorpOwnedHousing) {
            "C:${housing.contractConditions.size}|" + housing.contractConditions.joinToString("||")
        } else {
            "C:0|"
        }

        val payload = "$descriptorsPart###$mechanicsPart###$contractsPart"
        val bytes = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }.take(16)
    }
}
