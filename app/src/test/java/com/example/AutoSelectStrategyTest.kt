package com.example

import com.example.core.LatencyProber
import com.example.core.ServerMatchStatus
import com.example.core.ServerServiceMatchResult
import com.example.core.ServerSpeedProber
import com.example.core.ServiceServerMatcher
import com.example.model.AutoSelectConfig
import com.example.model.AutoSelectStrategy
import com.example.model.IncyPreset
import com.example.model.RoutingFlags
import com.example.model.SelectionMode
import com.example.model.TunnelSettings
import com.example.model.VpnProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AutoSelectStrategyTest {

    @Test
    fun strategyFromKey_andConfigRoundTrip_handleAliasesAndDefaults() {
        assertEquals(AutoSelectStrategy.DEFAULT, AutoSelectStrategy.fromKey(null))
        assertEquals(AutoSelectStrategy.DEFAULT, AutoSelectStrategy.fromKey("default"))
        assertEquals(AutoSelectStrategy.DEFAULT, AutoSelectStrategy.fromKey("unknown"))
        assertEquals(AutoSelectStrategy.HIDDIFY, AutoSelectStrategy.fromKey("hiddify"))
        assertEquals(AutoSelectStrategy.HIDDIFY, AutoSelectStrategy.fromKey("Hiddfy"))
        assertEquals(AutoSelectStrategy.FASTEST, AutoSelectStrategy.fromKey("fastest"))
        assertEquals(AutoSelectStrategy.FASTEST, AutoSelectStrategy.fromKey("speed"))

        val hiddifyConfig = AutoSelectConfig(strategy = AutoSelectStrategy.HIDDIFY.key, preferFavorites = true)
        val restoredHiddify = AutoSelectConfig.fromMap(hiddifyConfig.toMap())
        assertEquals(AutoSelectStrategy.HIDDIFY.key, restoredHiddify.strategy)
        assertEquals(AutoSelectStrategy.HIDDIFY, restoredHiddify.strategyEnum)

        val fastestConfig = AutoSelectConfig(strategy = AutoSelectStrategy.FASTEST.key)
        val restoredFastest = AutoSelectConfig.fromMap(fastestConfig.toMap())
        assertEquals(AutoSelectStrategy.FASTEST, restoredFastest.strategyEnum)
    }

    @Test
    fun latencyProber_selectBestNode_distinguishesDefaultHiddifyAndFastest() {
        val fastRegular = VpnProfile(id = "fast", name = "US Fast", address = "1.1.1.1", port = 443, lastPingMs = 35)
        val slowFavorite = VpnProfile(
            id = "fav_de",
            name = "DE Favorite",
            address = "2.2.2.2",
            port = 443,
            lastPingMs = 95,
            favorite = true
        )
        val currentPreferred = VpnProfile(
            id = "de_cur",
            name = "DE Current",
            address = "3.3.3.3",
            port = 443,
            lastPingMs = 70
        )
        val profiles = listOf(slowFavorite, currentPreferred, fastRegular)

        // DEFAULT in URLTEST with preferFavorites=true picks slowFavorite
        val defaultFav = LatencyProber.selectBestNode(
            profiles = profiles,
            settings = TunnelSettings(
                selectionMode = SelectionMode.URLTEST.key,
                urlTestToleranceMs = 100,
                autoSelectConfig = AutoSelectConfig(
                    strategy = AutoSelectStrategy.DEFAULT.key,
                    preferFavorites = true
                )
            ),
            currentSelectedId = "de_cur"
        )
        assertEquals("fav_de", defaultFav?.id)

        // DEFAULT in FALLBACK with fallbackSortByPing=false keeps list order (slowFavorite is first in list)
        val defaultFallbackListOrder = LatencyProber.selectBestNode(
            profiles = listOf(currentPreferred, fastRegular),
            settings = TunnelSettings(
                selectionMode = SelectionMode.FALLBACK.key,
                autoSelectConfig = AutoSelectConfig(
                    strategy = AutoSelectStrategy.DEFAULT.key,
                    fallbackSortByPing = false
                )
            ),
            currentSelectedId = "de_cur"
        )
        assertEquals("de_cur", defaultFallbackListOrder?.id)

        // HIDDIFY in FALLBACK sorts by latency even when fallbackSortByPing=false,
        // and honors fallbackToleranceMs hysteresis for current node
        val hiddifyFallbackWithinTolerance = LatencyProber.selectBestNode(
            profiles = listOf(currentPreferred, fastRegular),
            settings = TunnelSettings(
                selectionMode = SelectionMode.FALLBACK.key,
                autoSelectConfig = AutoSelectConfig(
                    strategy = AutoSelectStrategy.HIDDIFY.key,
                    fallbackSortByPing = false,
                    fallbackToleranceMs = 100
                )
            ),
            currentSelectedId = "de_cur" // 70 - 35 = 35 <= 100 -> stays on de_cur
        )
        assertEquals("de_cur", hiddifyFallbackWithinTolerance?.id)

        val hiddifyFallbackExceedsTolerance = LatencyProber.selectBestNode(
            profiles = listOf(currentPreferred.copy(lastPingMs = 200), fastRegular),
            settings = TunnelSettings(
                selectionMode = SelectionMode.FALLBACK.key,
                autoSelectConfig = AutoSelectConfig(
                    strategy = AutoSelectStrategy.HIDDIFY.key,
                    fallbackSortByPing = false,
                    fallbackToleranceMs = 100
                )
            ),
            currentSelectedId = "de_cur" // 200 - 35 = 165 > 100 -> switches to fast
        )
        assertEquals("fast", hiddifyFallbackExceedsTolerance?.id)

        // FASTEST ignores preferFavorites, preferredRegions, list order, and urlTestToleranceMs
        val fastestWinner = LatencyProber.selectBestNode(
            profiles = profiles,
            settings = TunnelSettings(
                selectionMode = SelectionMode.URLTEST.key,
                urlTestToleranceMs = 500,
                autoSelectConfig = AutoSelectConfig(
                    strategy = AutoSelectStrategy.FASTEST.key,
                    preferFavorites = true,
                    preferredRegions = "DE"
                )
            ),
            currentSelectedId = "de_cur"
        )
        assertEquals("fast", fastestWinner?.id)
    }

    @Test
    fun serviceServerMatcher_fastestStrategyPrioritizesLowestLatencyOverFavoritesAndRegions() {
        val fastRegular = VpnProfile(id = "fast", name = "US Fast", address = "1.1.1.1", port = 443, lastPingMs = 25)
        val slowFavorite = VpnProfile(
            id = "fav_nl",
            name = "NL Favorite",
            address = "2.2.2.2",
            port = 443,
            lastPingMs = 140,
            favorite = true
        )
        val lowPriSuperFast = VpnProfile(
            id = "low",
            name = "Low Fast",
            address = "3.3.3.3",
            port = 443,
            lastPingMs = 10,
            lowPriority = true
        )

        val fastestOrder = ServiceServerMatcher.orderServiceAutoCandidates(
            profiles = listOf(slowFavorite, lowPriSuperFast, fastRegular),
            rules = AutoSelectConfig(
                strategy = AutoSelectStrategy.FASTEST.key,
                preferFavorites = true,
                preferredRegions = "NL"
            ),
            activeProfileId = "fav_nl"
        )
        assertEquals(listOf("fast", "fav_nl", "low"), fastestOrder.map { it.id })

        val results = listOf(
            ServerServiceMatchResult(profile = slowFavorite, status = ServerMatchStatus.AVAILABLE, latencyMs = 140),
            ServerServiceMatchResult(profile = fastRegular, status = ServerMatchStatus.AVAILABLE, latencyMs = 25)
        )
        val winner = ServiceServerMatcher.selectBestWorkingResult(
            results = results,
            rules = AutoSelectConfig(
                strategy = AutoSelectStrategy.FASTEST.key,
                preferFavorites = true,
                preferredRegions = "NL"
            )
        )
        assertEquals("fast", winner?.profile?.id)
    }

    @Test
    fun serverSpeedProber_computesAndFormatsThroughputAndClampsModel() {
        assertEquals(ServerSpeedProber.SPEED_FAILED, ServerSpeedProber.computeThroughputKbps(0L, 1000L))
        assertEquals(ServerSpeedProber.SPEED_FAILED, ServerSpeedProber.computeThroughputKbps(4096L, 500L))
        assertEquals(ServerSpeedProber.SPEED_FAILED, ServerSpeedProber.computeThroughputKbps(100_000L, 0L))
        // 1,000,000 bytes * 8 bits / 1000 ms = 8000 Kbps (8.0 Mbps)
        assertEquals(8000, ServerSpeedProber.computeThroughputKbps(1_000_000L, 1000L))
        // 1,572,864 bytes * 8 / 250 ms = 50331.6 -> 50332 Kbps
        assertEquals(50332, ServerSpeedProber.computeThroughputKbps(1_572_864L, 250L))

        assertEquals("8.0 Mbps", ServerSpeedProber.formatSpeed(8000, "Mbps", "Kbps"))
        assertEquals("142 Mbps", ServerSpeedProber.formatSpeed(142_300, "Mbps", "Kbps"))
        assertEquals("650 Kbps", ServerSpeedProber.formatSpeed(650, "Mbps", "Kbps"))
        assertEquals("", ServerSpeedProber.formatSpeed(ServerSpeedProber.SPEED_UNTESTED, "Mbps", "Kbps"))

        val defaultProfile = VpnProfile(id = "d", name = "Default")
        assertEquals(-1, defaultProfile.lastSpeedKbps)
        val clampedHigh = VpnProfile(id = "h", name = "High", lastSpeedKbps = 99_999_999).toCreateMap()
        assertEquals(10_000_000, clampedHigh["lastSpeedKbps"])
        val clampedLow = VpnProfile(id = "l", name = "Low", lastSpeedKbps = -99).toCreateMap()
        assertEquals(-2, clampedLow["lastSpeedKbps"])
    }

    @Test
    fun fastestStrategy_prefersHigherMeasuredDownloadSpeedOverLowerPing() {
        val lowPingSlowDownload = VpnProfile(
            id = "low_ping",
            name = "DE Low Ping",
            address = "1.1.1.1",
            port = 443,
            lastPingMs = 25,
            lastSpeedKbps = 4_200,
            favorite = true
        )
        val highThroughputServer = VpnProfile(
            id = "high_bw",
            name = "NL High Bandwidth",
            address = "2.2.2.2",
            port = 443,
            lastPingMs = 85,
            lastSpeedKbps = 68_500
        )
        val untestedServer = VpnProfile(
            id = "untested",
            name = "FI Untested",
            address = "3.3.3.3",
            port = 443,
            lastPingMs = 40,
            lastSpeedKbps = -1
        )
        val lowPriFastest = VpnProfile(
            id = "low_pri",
            name = "LowPri",
            address = "4.4.4.4",
            port = 443,
            lastPingMs = 15,
            lastSpeedKbps = 120_000,
            lowPriority = true
        )

        val fastestSettings = TunnelSettings(
            selectionMode = SelectionMode.URLTEST.key,
            autoSelectConfig = AutoSelectConfig(
                strategy = AutoSelectStrategy.FASTEST.key,
                preferFavorites = true,
                preferredRegions = "DE"
            )
        )
        val picked = LatencyProber.selectBestNode(
            profiles = listOf(lowPingSlowDownload, untestedServer, highThroughputServer, lowPriFastest),
            settings = fastestSettings,
            currentSelectedId = "low_ping"
        )
        assertEquals("high_bw", picked?.id)

        val orderedForService = ServiceServerMatcher.orderServiceAutoCandidates(
            profiles = listOf(lowPingSlowDownload, untestedServer, highThroughputServer, lowPriFastest),
            rules = fastestSettings.autoSelectConfig,
            activeProfileId = "low_ping"
        )
        assertEquals(
            listOf("high_bw", "low_ping", "untested", "low_pri"),
            orderedForService.map { it.id }
        )

        val serviceWinner = ServiceServerMatcher.selectBestWorkingResult(
            results = listOf(
                ServerServiceMatchResult(lowPingSlowDownload, ServerMatchStatus.AVAILABLE, latencyMs = 25),
                ServerServiceMatchResult(highThroughputServer, ServerMatchStatus.AVAILABLE, latencyMs = 85)
            ),
            rules = fastestSettings.autoSelectConfig
        )
        assertEquals("high_bw", serviceWinner?.profile?.id)
    }

    @Test
    fun defaultSettings_disableTlsFragmentAdBlockAndRegionBypass() {
        val defaults = TunnelSettings()
        assertFalse(defaults.tlsConfig.fragmentEnabled)
        assertFalse(defaults.routingFlags.blockAds)
        assertFalse(defaults.routingFlags.bypassRegion)

        val restoredFlags = RoutingFlags.fromMap(emptyMap<String, Any>())
        assertFalse(restoredFlags.blockAds)
        assertFalse(restoredFlags.bypassRegion)

        val balanced = defaults.applyPreset(IncyPreset.BALANCED)
        assertFalse(balanced.tlsConfig.fragmentEnabled)
        assertFalse(balanced.routingFlags.blockAds)
        assertFalse(balanced.routingFlags.bypassRegion)
    }

    @Test
    fun autoSelectStrategy_isPreservedAcrossPresetsModesAndMapRoundTrips() {
        AutoSelectStrategy.entries.forEach { targetStrategy ->
            var current = TunnelSettings(
                selectionMode = SelectionMode.URLTEST.key,
                autoSelectConfig = AutoSelectConfig(
                    strategy = targetStrategy.key,
                    preferFavorites = true,
                    fallbackSortByPing = true,
                    fallbackToleranceMs = 450,
                    maxPingMs = 300,
                    autoProbeOnConnect = false,
                    interruptConnectionsOnSwitch = true,
                    preferredRegions = "NL, FI",
                    excludeNameKeywords = "info, expire",
                    targetServiceId = "youtube"
                )
            )

            // Applying presets must never reset autoSelectConfig.strategy
            IncyPreset.entries.forEach { preset ->
                current = current.applyPreset(preset)
                assertEquals(targetStrategy, current.autoSelectConfig.strategyEnum)
                assertEquals("youtube", current.autoSelectConfig.targetServiceId)
            }

            // Switching selectionMode must preserve autoSelectConfig.strategy
            SelectionMode.entries.forEach { mode ->
                current = current.copy(selectionMode = mode.key)
                assertEquals(targetStrategy, current.autoSelectConfig.strategyEnum)
            }

            // Map serialization round-trip preserves strategy and nested config
            val createMap = current.toCreateMap()
            val restoredAuto = AutoSelectConfig.fromMap(createMap["autoSelectConfig"] as? Map<*, *>)
            assertEquals(targetStrategy.key, restoredAuto.strategy)
            assertEquals(targetStrategy, restoredAuto.strategyEnum)
            assertEquals("youtube", restoredAuto.targetServiceId)
        }
    }
}
