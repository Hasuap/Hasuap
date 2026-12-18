package com.example.vpn

import com.example.core.LatencyProber
import com.example.model.SelectionMode
import com.example.model.TunnelSettings
import com.example.model.VpnProfile

/**
 * Tracks temporarily stalled or dropped VPN nodes with an escalating quarantine cooldown
 * so auto-failover avoids repeatedly bouncing back to a dead or throttled endpoint.
 */
class NodeFailoverTracker(
    private val cooldownsMs: LongArray = longArrayOf(
        2 * 60_000L,   // 1st stall -> 2 min
        5 * 60_000L,   // 2nd stall -> 5 min
        10 * 60_000L   // 3rd+ stall -> 10 min
    ),
    private val resetWindowMs: Long = 30 * 60_000L
) {
    data class StallRecord(
        val strikeCount: Int,
        val lastStallAtMs: Long,
        val quarantineUntilMs: Long
    )

    private val lock = Any()
    private val records = mutableMapOf<String, StallRecord>()

    fun recordStall(
        profileId: String?,
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (profileId.isNullOrBlank()) return
        synchronized(lock) {
            val prev = records[profileId]
            val baseStrikes = if (prev != null && (nowMs - prev.lastStallAtMs) <= resetWindowMs) {
                prev.strikeCount
            } else {
                0
            }
            val nextStrikes = baseStrikes + 1
            val cooldown = cooldownsMs[(nextStrikes - 1).coerceIn(0, cooldownsMs.lastIndex)]
            records[profileId] = StallRecord(
                strikeCount = nextStrikes,
                lastStallAtMs = nowMs,
                quarantineUntilMs = nowMs + cooldown
            )
        }
    }

    fun recordHealthy(profileId: String?) {
        if (profileId.isNullOrBlank()) return
        synchronized(lock) {
            records.remove(profileId)
        }
    }

    fun isQuarantined(
        profileId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean = synchronized(lock) {
        val rec = records[profileId] ?: return@synchronized false
        if (nowMs >= rec.quarantineUntilMs) {
            if (nowMs - rec.lastStallAtMs > resetWindowMs) {
                records.remove(profileId)
            }
            false
        } else {
            true
        }
    }

    fun activeQuarantinedIds(nowMs: Long = System.currentTimeMillis()): Set<String> = synchronized(lock) {
        val staleKeys = mutableListOf<String>()
        val active = HashSet<String>()
        records.forEach { (id, rec) ->
            if (nowMs < rec.quarantineUntilMs) {
                active.add(id)
            } else if (nowMs - rec.lastStallAtMs > resetWindowMs) {
                staleKeys.add(id)
            }
        }
        staleKeys.forEach { records.remove(it) }
        active
    }

    fun getRecord(profileId: String): StallRecord? = synchronized(lock) {
        records[profileId]
    }

    fun clear() {
        synchronized(lock) {
            records.clear()
        }
    }

    /**
     * Picks the best healthy alternative node, excluding [failedId] and any currently
     * quarantined nodes. Falls back to the least-recently-stalled reachable alternative if
     * all alternatives are currently in quarantine.
     *
     * Note: When selecting an alternative node, even if [settings] is in MANUAL mode,
     * selection uses URLTEST semantics so the fastest reachable healthy candidate wins.
     */
    fun selectFailoverCandidate(
        profiles: List<VpnProfile>,
        failedId: String?,
        settings: TunnelSettings,
        nowMs: Long = System.currentTimeMillis()
    ): VpnProfile? {
        if (profiles.isEmpty()) return null
        val alternatives = if (!failedId.isNullOrBlank()) {
            profiles.filterNot { it.id == failedId }
        } else {
            profiles
        }
        if (alternatives.isEmpty()) return null

        val quarantined = activeQuarantinedIds(nowMs)
        val nonQuarantined = alternatives.filterNot { it.id in quarantined }
        val failoverSettings = if (settings.selectionModeEnum == SelectionMode.MANUAL) {
            settings.copy(selectionMode = SelectionMode.URLTEST.key)
        } else {
            settings
        }

        if (nonQuarantined.isNotEmpty()) {
            val reachableNonQuarantined = nonQuarantined.filter { it.lastPingMs > 0 }
            val candidatePool = reachableNonQuarantined.ifEmpty { nonQuarantined }
            return LatencyProber.selectBestNode(
                profiles = candidatePool,
                settings = failoverSettings,
                currentSelectedId = null
            )
        }

        // Every alternative is quarantined: pick least-recently-stalled (preferring reachable nodes)
        val reachableFallback = alternatives.filter { it.lastPingMs > 0 }
        val fallbackPool = reachableFallback.ifEmpty { alternatives }
        return synchronized(lock) {
            fallbackPool.minWithOrNull(
                compareBy<VpnProfile>(
                    { records[it.id]?.quarantineUntilMs ?: 0L },
                    { if (it.lastPingMs > 0) it.lastPingMs else Int.MAX_VALUE }
                )
            )
        }
    }
}
