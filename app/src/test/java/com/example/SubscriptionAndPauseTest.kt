package com.example

import com.example.core.ConfigBackupManager
import com.example.data.LocalVaultRepository
import com.example.data.PreferencesRepository
import com.example.model.ConnectionState
import com.example.model.ProtocolType
import com.example.model.Subscription
import com.example.model.SubscriptionScopeFilter
import com.example.model.VpnProfile
import com.example.vpn.HasuapVpnService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SubscriptionAndPauseTest {

    @Test
    fun subscriptionScopeFilter_excludesPausedAndRespectsSelected() {
        val subs = listOf(
            Subscription(id = "sub_a", name = "Sub A", url = "https://a.example.com", paused = false),
            Subscription(id = "sub_b", name = "Sub B", url = "https://b.example.com", paused = true),
            Subscription(id = "sub_c", name = "Sub C", url = "https://c.example.com", paused = false)
        )
        val profiles = listOf(
            VpnProfile(id = "p_a1", name = "A1", address = "a1.test", port = 443, protocol = ProtocolType.VLESS.key, subscriptionId = "sub_a"),
            VpnProfile(id = "p_b1", name = "B1", address = "b1.test", port = 443, protocol = ProtocolType.VLESS.key, subscriptionId = "sub_b"),
            VpnProfile(id = "p_c1", name = "C1", address = "c1.test", port = 443, protocol = ProtocolType.VLESS.key, subscriptionId = "sub_c"),
            VpnProfile(id = "p_manual", name = "Manual", address = "m.test", port = 443, protocol = ProtocolType.VLESS.key, subscriptionId = null)
        )

        // All active: excludes sub_b, keeps sub_a, sub_c, manual
        val allActive = SubscriptionScopeFilter.filterProfiles(profiles, subs, null)
        assertEquals(listOf("p_a1", "p_c1", "p_manual"), allActive.map { it.id })

        // Selected sub_c: keeps only sub_c
        val onlyC = SubscriptionScopeFilter.filterProfiles(profiles, subs, "sub_c")
        assertEquals(listOf("p_c1"), onlyC.map { it.id })

        // Selected paused sub_b: effective becomes null and falls back to active pool
        assertNull(SubscriptionScopeFilter.effectiveSelectedSubscriptionId(subs, "sub_b"))
        val fallbackFromPaused = SubscriptionScopeFilter.filterProfiles(profiles, subs, "sub_b")
        assertEquals(listOf("p_a1", "p_c1", "p_manual"), fallbackFromPaused.map { it.id })

        // Pause helper check
        val pausedIds = setOf("sub_b")
        assertTrue(SubscriptionScopeFilter.isProfilePaused(profiles[1], pausedIds))
        assertFalse(SubscriptionScopeFilter.isProfilePaused(profiles[0], pausedIds))
        assertFalse(SubscriptionScopeFilter.isProfilePaused(profiles[3], pausedIds))
    }

    @Test
    fun localVaultRepository_updateAndPauseSubscriptionPersistAcrossReloads() = runBlocking {
        val dir = File(RuntimeEnvironment.getApplication().cacheDir, "sub_pause_${System.nanoTime()}").apply { mkdirs() }
        try {
            val repo = LocalVaultRepository.inDirectory(dir)
            val id = repo.addSubscription(
                Subscription(
                    name = "Original",
                    url = "https://old.example.com/sub",
                    autoUpdateHours = 12,
                    nodeCount = 7
                )
            ).getOrThrow()

            repo.setSubscriptionPaused(id, true).getOrThrow()
            var loaded = LocalVaultRepository.inDirectory(dir).observeSubscriptions().first().first { it.id == id }
            assertTrue(loaded.paused)

            repo.updateSubscription(
                loaded.copy(
                    name = "Renamed",
                    url = "https://new.example.com/sub",
                    autoUpdateHours = 24
                )
            ).getOrThrow()

            loaded = LocalVaultRepository.inDirectory(dir).observeSubscriptions().first().first { it.id == id }
            assertEquals("Renamed", loaded.name)
            assertEquals("https://new.example.com/sub", loaded.url)
            assertEquals(24, loaded.autoUpdateHours)
            assertTrue(loaded.paused)
            assertEquals(7, loaded.nodeCount)

            repo.setSubscriptionPaused(id, false).getOrThrow()
            loaded = LocalVaultRepository.inDirectory(dir).observeSubscriptions().first().first { it.id == id }
            assertFalse(loaded.paused)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun preferencesRepository_persistsSelectedSubscriptionId() = runBlocking {
        val prefsRepo = PreferencesRepository(RuntimeEnvironment.getApplication())
        val initial = prefsRepo.prefs.first().selectedSubscriptionId

        prefsRepo.setSelectedSubscriptionId("sub_123")
        assertEquals("sub_123", prefsRepo.prefs.first().selectedSubscriptionId)

        prefsRepo.setSelectedSubscriptionId(null)
        assertNull(prefsRepo.prefs.first().selectedSubscriptionId)

        // Restore prior state
        prefsRepo.setSelectedSubscriptionId(initial)
    }

    @Test
    fun configBackupManager_preservesSubscriptionPausedFlag() {
        val json = """
            [
              {"name": "ActiveSub", "url": "https://active.example.com/sub", "autoUpdateHours": 6, "paused": false},
              {"name": "PausedSub", "url": "https://paused.example.com/sub", "autoUpdateHours": 24, "paused": true}
            ]
        """.trimIndent()
        val zipBytes = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry("subscriptions.json"))
                zos.write(json.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            baos.toByteArray()
        }

        val bundle = ConfigBackupManager.parseZipBackup(zipBytes)
        assertEquals(2, bundle.subscriptions.size)
        assertEquals("ActiveSub", bundle.subscriptions[0].name)
        assertFalse(bundle.subscriptions[0].paused)
        assertEquals("PausedSub", bundle.subscriptions[1].name)
        assertTrue(bundle.subscriptions[1].paused)
    }

    @Test
    fun vpnService_hasDistinctPauseAndResumeActions() {
        val actions = setOf(
            HasuapVpnService.ACTION_CONNECT,
            HasuapVpnService.ACTION_DISCONNECT,
            HasuapVpnService.ACTION_PAUSE,
            HasuapVpnService.ACTION_RESUME,
            HasuapVpnService.ACTION_UPDATE_RUNTIME_OPTIONS
        )
        assertEquals(5, actions.size)
        assertTrue(ConnectionState.entries.contains(ConnectionState.PAUSED))
    }
}
