package engine.core

import java.util.Locale

data class TokenUsage(
    val promptTokenCount: Int,
    val candidatesTokenCount: Int,
    val totalTokenCount: Int,
    val cachedContentTokenCount: Int = 0,
    val thoughtsTokenCount: Int = 0
)

data class ModelPricing(
    val inputPerTokenUsd: Double,
    val outputPerTokenUsd: Double,
    val cachedPerTokenUsd: Double
)

data class CostBreakdown(
    val nonCachedInputTokens: Int,
    val cachedInputTokens: Int,
    val outputTokens: Int,
    val inputCostUsd: Double,
    val cachedCostUsd: Double,
    val outputCostUsd: Double,
    val totalCostUsd: Double
)

object PricingCatalog {
    private val pricingByModel: Map<String, ModelPricing> = mapOf(
        "gemini-2.5-flash-lite" to ModelPricing(
            inputPerTokenUsd = 0.10 / 1_000_000.0,
            outputPerTokenUsd = 0.40 / 1_000_000.0,
            cachedPerTokenUsd = 0.01 / 1_000_000.0
        ),
        "gemini-3.1-flash-lite" to ModelPricing(
            inputPerTokenUsd = 0.25 / 1_000_000.0,
            outputPerTokenUsd = 1.50 / 1_000_000.0,
            cachedPerTokenUsd = 0.025 / 1_000_000.0
        ),
        "gemini-2.5-flash" to ModelPricing(
            inputPerTokenUsd = 0.30 / 1_000_000.0,
            outputPerTokenUsd = 2.50 / 1_000_000.0,
            cachedPerTokenUsd = 0.03 / 1_000_000.0
        ),
        "gemini-3.5-flash" to ModelPricing(
            inputPerTokenUsd = 1.50 / 1_000_000.0,
            outputPerTokenUsd = 9.00 / 1_000_000.0,
            cachedPerTokenUsd = 0.15 / 1_000_000.0
        )
    )

    fun resolve(modelId: String): ModelPricing? = pricingByModel[modelId]
}

object UsageCostFormatter {
    fun appendFooter(narration: String, modelId: String, usage: TokenUsage?): String {
        if (usage == null) return narration
        val pricing = PricingCatalog.resolve(modelId) ?: return narration

        val breakdown = computeCostBreakdown(usage, pricing)

        val footer = buildString {
            appendLine()
            appendLine()
            appendLine("[System] Token Usage:")
            appendLine(
                "[System] prompt=${usage.promptTokenCount}, " +
                    "cached=${usage.cachedContentTokenCount}, " +
                    "output=${usage.candidatesTokenCount}, " +
                    "total=${usage.totalTokenCount}, " +
                    "thoughts=${usage.thoughtsTokenCount}"
            )
            appendLine("[System] Estimated Cost (USD):")
            appendLine(
                "[System] input=${formatUsd(breakdown.inputCostUsd)}, " +
                    "cached=${formatUsd(breakdown.cachedCostUsd)}, " +
                    "output=${formatUsd(breakdown.outputCostUsd)}, " +
                    "total=${formatUsd(breakdown.totalCostUsd)}"
            )
        }

        return narration + footer
    }

    private fun computeCostBreakdown(usage: TokenUsage, pricing: ModelPricing): CostBreakdown {
        val cachedTokens = usage.cachedContentTokenCount.coerceAtLeast(0)
        val nonCachedInputTokens = (usage.promptTokenCount - cachedTokens).coerceAtLeast(0)
        val outputTokens = usage.candidatesTokenCount.coerceAtLeast(0)

        val inputCost = nonCachedInputTokens * pricing.inputPerTokenUsd
        val cachedCost = cachedTokens * pricing.cachedPerTokenUsd
        val outputCost = outputTokens * pricing.outputPerTokenUsd
        val totalCost = inputCost + cachedCost + outputCost

        return CostBreakdown(
            nonCachedInputTokens = nonCachedInputTokens,
            cachedInputTokens = cachedTokens,
            outputTokens = outputTokens,
            inputCostUsd = inputCost,
            cachedCostUsd = cachedCost,
            outputCostUsd = outputCost,
            totalCostUsd = totalCost
        )
    }

    private fun formatUsd(value: Double): String {
        return String.format(Locale.US, "%.6f", value)
    }
}
