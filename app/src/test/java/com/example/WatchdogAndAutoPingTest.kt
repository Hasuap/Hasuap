package com.example

import com.example.data.LocalAppPrefs
import com.example.data.StealthKeepAliveConfig
import com.example.vpn.ConnectionDropEvaluator
import com.example.vpn.TrafficDropDetector
import com.example.vpn.WatchdogAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchdogAndAutoPingTest {

    @Test
    fun defaults_matchExpectedValues() {
        val prefs = LocalAppPrefs()
        assertTrue(prefs.pingAutoRefreshEnabled)
        assertEquals(5, prefs.pingAutoRefreshMinutes)
        assertEquals(5, prefs.sanitizedPingAutoRefreshMinutes)
        assertTrue(prefs.stealth.autoDetectDrop)
        assertTrue(prefs.stealth.autoReconnectOnDrop)
        assertEquals(25, prefs.stealth.dropCheckIntervalSec)
        assertEquals(25, prefs.stealth.sanitizedDropCheckIntervalSec)

        val clampedPrefs = LocalAppPrefs(
            pingAutoRefreshMinutes = 0,
            stealth = StealthKeepAliveConfig(dropCheckIntervalSec = 999)
        )
        assertEquals(1, clampedPrefs.sanitizedPingAutoRefreshMinutes)
        assertEquals(300, clampedPrefs.stealth.sanitizedDropCheckIntervalSec)
    }

    @Test
    fun evaluator_handlesWarmupOfflineTrafficBypassAndCoreFailure() {
        val eval = ConnectionDropEvaluator(
            warmupMs = 8_000L,
            maxConsecutiveFailures = 2,
            baseReconnectCooldownMs = 15_000L,
            maxReconnectCooldownMs = 120_000L
        )

        assertEquals(
            WatchdogAction.SKIP_WARMUP,
            eval.evaluatePreProbe(
                connectedAtMs = 10_000L,
                nowMs = 14_000L,
                coreDead = false,
                physicalNetworkAvailable = true,
                recentRxBytesPerSec = 0L
            )
        )
        assertEquals(
            WatchdogAction.SKIP_OFFLINE,
            eval.evaluatePreProbe(
                connectedAtMs = 10_000L,
                nowMs = 25_000L,
                coreDead = false,
                physicalNetworkAvailable = false,
                recentRxBytesPerSec = 0L
            )
        )
        assertEquals(WatchdogAction.SUSPECT_RESET_NETWORK, eval.evaluateProbeOutcome(false))
        assertEquals(1, eval.consecutiveFailures)

        // Flowing RX bytes clears suspect failure counter
        assertEquals(
            WatchdogAction.HEALTHY_RESET,
            eval.evaluatePreProbe(
                connectedAtMs = 10_000L,
                nowMs = 27_000L,
                coreDead = false,
                physicalNetworkAvailable = true,
                recentRxBytesPerSec = 10_000L
            )
        )
        assertEquals(0, eval.consecutiveFailures)

        // Two missed probes confirm drop, then cooldown backs off exponentially
        assertEquals(WatchdogAction.SUSPECT_RESET_NETWORK, eval.evaluateProbeOutcome(false))
        assertEquals(WatchdogAction.DECLARE_DROP, eval.evaluateProbeOutcome(false))

        assertTrue(eval.canTriggerAutoReconnect(50_000L))
        eval.recordAutoReconnect(50_000L)
        assertFalse(eval.canTriggerAutoReconnect(60_000L))
        assertTrue(eval.canTriggerAutoReconnect(65_000L))
        eval.recordAutoReconnect(65_000L)
        assertEquals(30_000L, eval.currentCooldownMs())
        assertFalse(eval.canTriggerAutoReconnect(90_000L))
        assertTrue(eval.canTriggerAutoReconnect(95_000L))

        // Dead core triggers immediate drop even in warmup window
        assertEquals(
            WatchdogAction.DECLARE_DROP,
            eval.evaluatePreProbe(
                connectedAtMs = 100_000L,
                nowMs = 101_000L,
                coreDead = true,
                physicalNetworkAvailable = true,
                recentRxBytesPerSec = 0L
            )
        )
    }

    @Test
    fun autoPingDelay_computesRemainingIntervalAndClampsBounds() {
        assertEquals(
            300_000L,
            ConnectionDropEvaluator.computeNextPingDelayMs(
                intervalMinutes = 5,
                lastCompletedAtMs = 100_000L,
                nowMs = 100_000L
            )
        )
        assertEquals(
            120_000L,
            ConnectionDropEvaluator.computeNextPingDelayMs(
                intervalMinutes = 5,
                lastCompletedAtMs = 100_000L,
                nowMs = 280_000L
            )
        )
        assertEquals(
            5_000L,
            ConnectionDropEvaluator.computeNextPingDelayMs(
                intervalMinutes = 5,
                lastCompletedAtMs = 100_000L,
                nowMs = 500_000L
            )
        )
        assertEquals(
            60_000L,
            ConnectionDropEvaluator.computeNextPingDelayMs(
                intervalMinutes = 0,
                lastCompletedAtMs = 0L,
                nowMs = 1_000L
            )
        )
        assertEquals(
            1440L * 60_000L,
            ConnectionDropEvaluator.computeNextPingDelayMs(
                intervalMinutes = 5000,
                lastCompletedAtMs = 0L,
                nowMs = 1_000L
            )
        )
    }

    @Test
    fun trafficDropDetector_triggersQuicklyOnSharpCollapseAndRespectsCooldown() {
        val detector = TrafficDropDetector()

        // Active sustained download does not trigger
        assertFalse(detector.onSample(80_000L, 1_000L))
        assertFalse(detector.onSample(120_000L, 2_000L))
        assertFalse(detector.onSample(95_000L, 3_000L))

        // Slowdown that still moves > 4 KB/s does not trigger false positive
        assertFalse(detector.onSample(8_000L, 4_000L))

        // Sharp drop to near zero for 1 tick prepares, 2nd consecutive low tick triggers probe
        assertFalse(detector.onSample(400L, 5_000L))
        assertTrue(detector.onSample(0L, 6_000L))

        // Cooldown prevents immediate re-trigger on resumed micro-traffic + drop within 12s
        assertFalse(detector.onSample(60_000L, 7_000L))
        assertFalse(detector.onSample(0L, 8_000L))
        assertFalse(detector.onSample(0L, 9_000L))

        // After cooldown elapses and new active flow stalls, detector triggers again
        assertFalse(detector.onSample(70_000L, 19_000L))
        assertFalse(detector.onSample(75_000L, 20_000L))
        assertFalse(detector.onSample(200L, 21_000L))
        assertTrue(detector.onSample(0L, 22_000L))
    }

    @Test
    fun trafficDropDetector_resetsStallCountIfTrafficRecoversBeforeSecondTick() {
        val detector = TrafficDropDetector()
        assertFalse(detector.onSample(60_000L, 1_000L))
        assertFalse(detector.onSample(0L, 2_000L))
        // Resumed above stallThreshold before 2nd tick clears stall counter
        assertFalse(detector.onSample(18_000L, 3_000L))
        assertFalse(detector.onSample(0L, 4_000L))
        // Now 2nd consecutive low tick triggers
        assertTrue(detector.onSample(0L, 5_000L))
    }

    @Test
    fun stealthConfig_defaultsAutoFailoverOnDropEnabledAndStringsPresent() {
        val cfg = StealthKeepAliveConfig()
        assertTrue(cfg.autoFailoverOnDrop)
        val ru = com.example.i18n.stringsFor(com.example.i18n.AppLanguage.RU)
        val en = com.example.i18n.stringsFor(com.example.i18n.AppLanguage.EN)
        assertTrue(ru.dropAutoFailoverTitle.isNotBlank())
        assertTrue(en.dropAutoFailoverTitle.isNotBlank())
        val formattedRu = String.format(ru.msgDropFailoverSwitched, "Frankfurt #2", 42)
        assertTrue(formattedRu.contains("Frankfurt #2") && formattedRu.contains("42"))
    }

    @Test
    fun nodeFailoverTracker_quarantinesStalledNodeSelectsFastestHealthyAndResetsOnHealthy() {
        val tracker = com.example.vpn.NodeFailoverTracker()
        val p1 = com.example.model.VpnProfile(
            id = "n1",
            name = "Node 1",
            address = "1.1.1.1",
            port = 443,
            protocol = com.example.model.ProtocolType.VLESS.key,
            lastPingMs = 20
        )
        val p2 = com.example.model.VpnProfile(
            id = "n2",
            name = "Node 2",
            address = "2.2.2.2",
            port = 443,
            protocol = com.example.model.ProtocolType.VLESS.key,
            lastPingMs = 65
        )
        val p3 = com.example.model.VpnProfile(
            id = "n3",
            name = "Node 3",
            address = "3.3.3.3",
            port = 443,
            protocol = com.example.model.ProtocolType.VLESS.key,
            lastPingMs = 35
        )
        val profiles = listOf(p1, p2, p3)
        val manualSettings = com.example.model.TunnelSettings(
            selectionMode = com.example.model.SelectionMode.MANUAL.key
        )

        // n1 stalls at t = 1_000ms -> 2 min quarantine (120_000ms)
        tracker.recordStall("n1", nowMs = 1_000L)
        assertTrue(tracker.isQuarantined("n1", nowMs = 60_000L))
        assertEquals(1, tracker.getRecord("n1")?.strikeCount)

        // Even in MANUAL mode, failover skips stalled n1 and picks fastest healthy alternative n3 (35ms < 65ms)
        val firstPick = tracker.selectFailoverCandidate(
            profiles = profiles,
            failedId = "n1",
            settings = manualSettings,
            nowMs = 2_000L
        )
        assertEquals("n3", firstPick?.id)

        // Next n3 stalls at t = 10_000ms -> n2 is the only non-quarantined node left
        tracker.recordStall("n3", nowMs = 10_000L)
        val secondPick = tracker.selectFailoverCandidate(
            profiles = profiles,
            failedId = "n3",
            settings = manualSettings,
            nowMs = 11_000L
        )
        assertEquals("n2", secondPick?.id)

        // If n1 stalls a second time within reset window, quarantine escalates to 5 min
        tracker.recordStall("n1", nowMs = 20_000L)
        assertEquals(2, tracker.getRecord("n1")?.strikeCount)
        assertEquals(20_000L + 5 * 60_000L, tracker.getRecord("n1")?.quarantineUntilMs)

        // When all alternatives are quarantined while n2 stalls, pick least-recently-quarantined (earliest expiry -> n3)
        val fallbackPick = tracker.selectFailoverCandidate(
            profiles = profiles,
            failedId = "n2",
            settings = manualSettings,
            nowMs = 25_000L
        )
        assertEquals("n3", fallbackPick?.id)

        // Marking healthy clears stall history completely
        tracker.recordHealthy("n1")
        assertFalse(tracker.isQuarantined("n1", nowMs = 30_000L))
        assertEquals(null, tracker.getRecord("n1"))
    }
}
