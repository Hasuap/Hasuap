package com.example.core

import com.example.model.Subscription
import kotlin.math.ceil

data class SubscriptionQuotaStatus(
    val usedBytes: Long,
    val totalBytes: Long,
    val remainingBytes: Long,
    val usageRatio: Float,
    val usagePercent: Int,
    val hasTrafficLimit: Boolean,
    val hasTrafficTelemetry: Boolean,
    val expireEpochSec: Long,
    val daysRemaining: Int?,
    val isExpired: Boolean,
    val isExpiringSoon: Boolean,
    val isNearQuota: Boolean,
    val isExhausted: Boolean
) {
    val shouldShowQuotaSection: Boolean
        get() = hasTrafficLimit || hasTrafficTelemetry || expireEpochSec > 0L
}

object SubscriptionQuotaEvaluator {
    private const val SECONDS_PER_DAY = 86_400L
    private const val EXPIRING_SOON_DAYS = 3
    private const val NEAR_QUOTA_RATIO = 0.85f

    fun evaluate(
        sub: Subscription,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): SubscriptionQuotaStatus {
        val used = (sub.uploadBytes.coerceAtLeast(0L) + sub.downloadBytes.coerceAtLeast(0L)).coerceAtLeast(0L)
        val total = sub.totalBytes.coerceAtLeast(0L)
        val hasLimit = total > 0L
        val hasTelemetry = hasLimit || sub.uploadBytes > 0L || sub.downloadBytes > 0L
        val remaining = if (hasLimit) (total - used).coerceAtLeast(0L) else 0L
        val ratio = if (hasLimit) (used.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
        val percent = if (hasLimit) ((used.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
        val exhausted = hasLimit && used >= total
        val nearQuota = hasLimit && !exhausted && ratio >= NEAR_QUOTA_RATIO

        val exp = SubscriptionFetcher.normalizeEpochSeconds(sub.expireEpochSec)
        val expired = exp > 0L && nowEpochSec >= exp
        val daysLeft = if (exp > 0L) {
            val delta = exp - nowEpochSec
            if (delta <= 0L) 0 else ceil(delta.toDouble() / SECONDS_PER_DAY.toDouble()).toInt().coerceAtLeast(1)
        } else {
            null
        }
        val expiringSoon = exp > 0L && !expired && (daysLeft ?: Int.MAX_VALUE) <= EXPIRING_SOON_DAYS

        return SubscriptionQuotaStatus(
            usedBytes = used,
            totalBytes = total,
            remainingBytes = remaining,
            usageRatio = ratio,
            usagePercent = percent,
            hasTrafficLimit = hasLimit,
            hasTrafficTelemetry = hasTelemetry,
            expireEpochSec = exp,
            daysRemaining = daysLeft,
            isExpired = expired,
            isExpiringSoon = expiringSoon,
            isNearQuota = nearQuota,
            isExhausted = exhausted
        )
    }
}

object SubscriptionRefreshPlanner {
    private const val MIN_CHECK_INTERVAL_MS = 60_000L
    private const val MAX_IDLE_SLEEP_MS = 30 * 60_000L

    fun findDueSubscriptions(
        subscriptions: List<Subscription>,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): List<Subscription> {
        return subscriptions.filter { sub ->
            if (sub.paused || sub.autoUpdateHours <= 0 || sub.url.isBlank()) return@filter false
            val intervalSec = sub.autoUpdateHours.coerceIn(1, 720) * 3600L
            sub.lastUpdatedEpochSec <= 0L || (nowEpochSec - sub.lastUpdatedEpochSec) >= intervalSec
        }
    }

    fun computeNextDelayMs(
        subscriptions: List<Subscription>,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): Long {
        val activeAuto = subscriptions.filter { !it.paused && it.autoUpdateHours > 0 && it.url.isNotBlank() }
        if (activeAuto.isEmpty()) return MAX_IDLE_SLEEP_MS

        var earliestRemainingMs = MAX_IDLE_SLEEP_MS
        activeAuto.forEach { sub ->
            val intervalSec = sub.autoUpdateHours.coerceIn(1, 720) * 3600L
            val nextEpoch = if (sub.lastUpdatedEpochSec <= 0L) nowEpochSec else sub.lastUpdatedEpochSec + intervalSec
            val remMs = ((nextEpoch - nowEpochSec) * 1000L).coerceAtLeast(MIN_CHECK_INTERVAL_MS)
            if (remMs < earliestRemainingMs) earliestRemainingMs = remMs
        }
        return earliestRemainingMs.coerceIn(MIN_CHECK_INTERVAL_MS, MAX_IDLE_SLEEP_MS)
    }
}
