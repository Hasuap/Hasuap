package com.example.vpn

import com.example.data.LocalAppPrefs
import kotlin.math.min

enum class TunnelHealthState {
    IDLE,
    HEALTHY,
    CHECKING,
    SUSPECT,
    DROPPED,
    RECOVERING
}

data class TunnelDropEvent(
    val id: Long = 0L,
    val reason: String = "",
    val timestampMs: Long = 0L
)

enum class WatchdogAction {
    SKIP_WARMUP,
    SKIP_OFFLINE,
    HEALTHY_RESET,
    SUSPECT_RESET_NETWORK,
    DECLARE_DROP
}

/**
 * Pure state machine evaluating tunnel liveness ticks, network availability,
 * reset-network mitigation, and exponential reconnect cooldowns.
 */
class ConnectionDropEvaluator(
    val warmupMs: Long = DEFAULT_WARMUP_MS,
    val maxConsecutiveFailures: Int = DEFAULT_MAX_CONSECUTIVE_FAILURES,
    val baseReconnectCooldownMs: Long = DEFAULT_BASE_RECONNECT_COOLDOWN_MS,
    val maxReconnectCooldownMs: Long = DEFAULT_MAX_RECONNECT_COOLDOWN_MS,
    val activeRxBypassBytesPerSec: Long = DEFAULT_ACTIVE_RX_BYPASS_BPS
) {
    var consecutiveFailures: Int = 0
        private set
    var consecutiveDrops: Int = 0
        private set
    var lastReconnectAtMs: Long = 0L
        private set

    fun resetSession() {
        consecutiveFailures = 0
        consecutiveDrops = 0
    }

    fun resetAll() {
        consecutiveFailures = 0
        consecutiveDrops = 0
        lastReconnectAtMs = 0L
    }

    fun isInWarmup(connectedAtMs: Long, nowMs: Long): Boolean =
        connectedAtMs > 0L && (nowMs - connectedAtMs) in 0L until warmupMs

    fun evaluatePreProbe(
        connectedAtMs: Long,
        nowMs: Long,
        coreDead: Boolean,
        physicalNetworkAvailable: Boolean,
        recentRxBytesPerSec: Long
    ): WatchdogAction? {
        if (coreDead) {
            consecutiveFailures = maxConsecutiveFailures
            return WatchdogAction.DECLARE_DROP
        }
        if (!physicalNetworkAvailable) {
            consecutiveFailures = 0
            return WatchdogAction.SKIP_OFFLINE
        }
        if (isInWarmup(connectedAtMs, nowMs)) {
            return WatchdogAction.SKIP_WARMUP
        }
        if (recentRxBytesPerSec >= activeRxBypassBytesPerSec) {
            consecutiveFailures = 0
            consecutiveDrops = 0
            return WatchdogAction.HEALTHY_RESET
        }
        return null
    }

    fun evaluateProbeOutcome(probeSuccess: Boolean): WatchdogAction {
        return if (probeSuccess) {
            consecutiveFailures = 0
            consecutiveDrops = 0
            WatchdogAction.HEALTHY_RESET
        } else {
            consecutiveFailures++
            if (consecutiveFailures < maxConsecutiveFailures) {
                WatchdogAction.SUSPECT_RESET_NETWORK
            } else {
                WatchdogAction.DECLARE_DROP
            }
        }
    }

    fun currentCooldownMs(): Long {
        if (consecutiveDrops <= 0) return baseReconnectCooldownMs
        val shift = min(consecutiveDrops - 1, 4)
        val scaled = baseReconnectCooldownMs shl shift
        return scaled.coerceIn(baseReconnectCooldownMs, maxReconnectCooldownMs)
    }

    fun canTriggerAutoReconnect(nowMs: Long): Boolean {
        if (lastReconnectAtMs <= 0L) return true
        val elapsed = nowMs - lastReconnectAtMs
        return elapsed < 0L || elapsed >= currentCooldownMs()
    }

    fun recordAutoReconnect(nowMs: Long) {
        lastReconnectAtMs = nowMs
        consecutiveDrops++
        consecutiveFailures = 0
    }

    companion object {
        const val DEFAULT_WARMUP_MS = 8_000L
        const val DEFAULT_MAX_CONSECUTIVE_FAILURES = 2
        const val DEFAULT_BASE_RECONNECT_COOLDOWN_MS = 15_000L
        const val DEFAULT_MAX_RECONNECT_COOLDOWN_MS = 120_000L
        const val DEFAULT_ACTIVE_RX_BYPASS_BPS = 4_096L

        fun computeNextPingDelayMs(
            intervalMinutes: Int,
            lastCompletedAtMs: Long,
            nowMs: Long,
            minDelayMs: Long = 5_000L
        ): Long {
            val safeMinutes = intervalMinutes.coerceIn(
                LocalAppPrefs.MIN_PING_AUTO_REFRESH_MIN,
                LocalAppPrefs.MAX_PING_AUTO_REFRESH_MIN
            )
            val intervalMs = safeMinutes * 60_000L
            if (lastCompletedAtMs <= 0L || nowMs <= lastCompletedAtMs) {
                return intervalMs
            }
            val elapsed = nowMs - lastCompletedAtMs
            val remaining = intervalMs - elapsed
            return remaining.coerceAtLeast(minDelayMs)
        }
    }
}

/**
 * Tracks recent 1-second RX samples and signals when sustained or peak throughput
 * collapses sharply to near-zero, allowing the watchdog to run an immediate health check
 * instead of waiting for the periodic tick.
 */
class TrafficDropDetector(
    private val minBaselineAvgBps: Long = DEFAULT_MIN_BASELINE_AVG_BPS,
    private val minHighSpikeBps: Long = DEFAULT_MIN_HIGH_SPIKE_BPS,
    private val stallThresholdBps: Long = ConnectionDropEvaluator.DEFAULT_ACTIVE_RX_BYPASS_BPS,
    private val dropRatioDivisor: Long = DEFAULT_DROP_RATIO_DIVISOR,
    private val requiredStallTicks: Int = DEFAULT_REQUIRED_STALL_TICKS,
    private val triggerCooldownMs: Long = DEFAULT_TRIGGER_COOLDOWN_MS
) {
    private val recentActiveSamples = ArrayDeque<Long>(6)
    private var consecutiveStallTicks: Int = 0
    private var lastTriggerAtMs: Long = 0L

    fun reset() {
        recentActiveSamples.clear()
        consecutiveStallTicks = 0
        lastTriggerAtMs = 0L
    }

    fun onSample(rxBytesPerSec: Long, nowMs: Long): Boolean {
        val avgRecent = if (recentActiveSamples.isEmpty()) 0L else {
            recentActiveSamples.sum() / recentActiveSamples.size
        }
        val peakRecent = recentActiveSamples.maxOrNull() ?: 0L
        val hadActiveFlow = (recentActiveSamples.size >= 2 && avgRecent >= minBaselineAvgBps) ||
            peakRecent >= minHighSpikeBps

        val referenceLevel = maxOf(avgRecent, peakRecent)
        val isStalledNow = rxBytesPerSec < stallThresholdBps &&
            (referenceLevel <= 0L || rxBytesPerSec <= referenceLevel / dropRatioDivisor)

        if (hadActiveFlow && isStalledNow) {
            consecutiveStallTicks++
            if (consecutiveStallTicks >= requiredStallTicks) {
                val cooldownElapsed = lastTriggerAtMs <= 0L ||
                    (nowMs - lastTriggerAtMs) < 0L ||
                    (nowMs - lastTriggerAtMs) >= triggerCooldownMs
                if (cooldownElapsed) {
                    lastTriggerAtMs = nowMs
                    consecutiveStallTicks = 0
                    recentActiveSamples.clear()
                    return true
                }
            }
        } else {
            consecutiveStallTicks = 0
            if (rxBytesPerSec >= stallThresholdBps) {
                if (recentActiveSamples.size >= 6) recentActiveSamples.removeFirst()
                recentActiveSamples.addLast(rxBytesPerSec)
            } else if (recentActiveSamples.isNotEmpty()) {
                recentActiveSamples.removeFirst()
            }
        }
        return false
    }

    companion object {
        const val DEFAULT_MIN_BASELINE_AVG_BPS = 20_480L
        const val DEFAULT_MIN_HIGH_SPIKE_BPS = 49_152L
        const val DEFAULT_DROP_RATIO_DIVISOR = 10L
        const val DEFAULT_REQUIRED_STALL_TICKS = 2
        const val DEFAULT_TRIGGER_COOLDOWN_MS = 12_000L
    }
}
