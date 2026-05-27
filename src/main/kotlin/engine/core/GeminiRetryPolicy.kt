package engine.core

import java.io.InterruptedIOException
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

object GeminiRetryPolicy {
    private val retryableStatusCodes: Set<Int> = setOf(429, 500, 502, 503, 504)

    const val maxAttempts: Int = 5
    private const val baseDelayMs: Long = 750
    private const val maxDelayMs: Long = 12_000
    private const val maxRetryAfterMs: Long = 30_000
    private const val jitterMin: Double = 0.75
    private const val jitterMax: Double = 1.25

    fun isRetryableStatus(code: Int): Boolean = code in retryableStatusCodes

    fun isRetryableException(e: Exception): Boolean {
        return e is InterruptedIOException
    }

    fun computeDelayMs(attempt: Int, retryAfterHeader: String?): Long {
        val retryAfterMs = parseRetryAfterMs(retryAfterHeader)
        if (retryAfterMs != null) {
            return retryAfterMs
        }

        val exponent = (attempt - 1).coerceAtLeast(0)
        val raw = min(
            maxDelayMs.toDouble(),
            baseDelayMs * 2.0.pow(exponent.toDouble())
        )
        val jitterMultiplier = Random.nextDouble(jitterMin, jitterMax)
        return (raw * jitterMultiplier).toLong().coerceAtLeast(0L)
    }

    private fun parseRetryAfterMs(retryAfterHeader: String?): Long? {
        val value = retryAfterHeader?.trim()?.ifEmpty { null } ?: return null

        value.toLongOrNull()?.let { seconds ->
            return (seconds * 1000).coerceIn(0L, maxRetryAfterMs)
        }

        return try {
            val target = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME)
            val now = ZonedDateTime.now(ZoneOffset.UTC)
            val deltaMs = java.time.Duration.between(now, target).toMillis()
            deltaMs.coerceIn(0L, maxRetryAfterMs)
        } catch (_: Exception) {
            null
        }
    }
}
