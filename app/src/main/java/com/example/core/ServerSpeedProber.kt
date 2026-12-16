package com.example.core

import android.content.Context
import com.example.model.TunnelSettings
import com.example.model.VpnProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.roundToInt

/**
 * Measures real end-to-end download throughput (in Kbps) through each candidate [VpnProfile]
 * by spinning up isolated temporary Xray/sing-box loopback HTTP proxies via [ServiceServerMatcher]
 * and streaming a bounded test payload through one server at a time (preventing bandwidth contention).
 */
object ServerSpeedProber {
    const val SPEED_UNTESTED = -1
    const val SPEED_FAILED = -2

    private const val CONNECT_TIMEOUT_MS = 4500
    private const val READ_TIMEOUT_MS = 4000
    private const val MAX_BYTES_PER_NODE = 1_572_864L // 1.5 MiB cap per server
    private const val MAX_TRANSFER_WINDOW_MS = 2_000L // 2.0s max sustained download window
    internal const val MIN_VALID_BYTES = 8 * 1024L // Require >= 8 KiB payload to avoid false positives

    private val SPEED_TEST_URLS = listOf(
        "https://speed.cloudflare.com/__down?bytes=1572864",
        "https://proof.ovh.net/files/1Mb.dat"
    )

    private val cancelExecutor = Executors.newCachedThreadPool { r ->
        Thread(r, "hasuap-speed-cancel").apply { isDaemon = true }
    }

    /**
     * Converts [bytesRead] over [elapsedMs] into Kilobits per second (Kbps).
     * Returns [SPEED_FAILED] if transferred bytes or elapsed duration is invalid.
     */
    fun computeThroughputKbps(bytesRead: Long, elapsedMs: Long): Int {
        if (bytesRead < MIN_VALID_BYTES || elapsedMs <= 0L) return SPEED_FAILED
        val effectiveMs = elapsedMs.coerceAtLeast(15L)
        return ((bytesRead.toDouble() * 8.0) / effectiveMs.toDouble())
            .roundToInt()
            .coerceIn(1, 10_000_000)
    }

    fun formatSpeed(kbps: Int, mbpsUnit: String, kbpsUnit: String): String {
        if (kbps <= 0) return ""
        return when {
            kbps >= 100_000 -> "${kbps / 1000} $mbpsUnit"
            kbps >= 1_000 -> String.format(Locale.US, "%.1f %s", kbps / 1000.0, mbpsUnit)
            else -> "$kbps $kbpsUnit"
        }
    }

    suspend fun measureAllDownloadSpeeds(
        context: Context,
        profiles: List<VpnProfile>,
        settings: TunnelSettings,
        onNodeStarted: (profileId: String) -> Unit = {},
        onNodeMeasured: (profileId: String, speedKbps: Int) -> Unit = { _, _ -> }
    ): Map<String, Int> = withContext(Dispatchers.IO) {
        val eligible = profiles
            .filter { it.id.isNotBlank() && it.address.isNotBlank() && it.port in 1..65535 }
            .distinctBy { it.id }
            .sortedWith(
                compareBy<VpnProfile>(
                    { if (it.lowPriority) 1 else 0 },
                    { p ->
                        when {
                            p.lastPingMs in 1..60000 -> p.lastPingMs
                            p.lastPingMs == LatencyProber.PING_UNTESTED -> 90000
                            else -> 99999
                        }
                    },
                    { it.name.lowercase() }
                )
            )
        if (eligible.isEmpty()) return@withContext emptyMap()

        LiveLogBuffer.i(
            "SpeedTest",
            "Starting real download speed probe through ${eligible.size} server(s)"
        )
        val results = ConcurrentHashMap<String, Int>()

        ServiceServerMatcher.probeWithLoopbackProxies(
            context = context,
            profiles = eligible,
            settings = settings,
            onNodeFailed = { failed ->
                results[failed.id] = SPEED_FAILED
                onNodeMeasured(failed.id, SPEED_FAILED)
            },
            onBatchReady = { batch, portByProfileId, engineTag ->
                // Test sequentially within the batch so servers never share or throttle each other's link
                for (profile in batch) {
                    currentCoroutineContext().ensureActive()
                    val port = portByProfileId[profile.id]
                    if (port == null || port !in 1..65535) {
                        results[profile.id] = SPEED_FAILED
                        onNodeMeasured(profile.id, SPEED_FAILED)
                        continue
                    }
                    onNodeStarted(profile.id)
                    val kbps = measureViaHttpProxy(port)
                    results[profile.id] = kbps
                    onNodeMeasured(profile.id, kbps)
                    val label = if (kbps > 0) formatSpeed(kbps, "Mbps", "Kbps") else "failed"
                    LiveLogBuffer.d("SpeedTest", "${profile.name} [$engineTag]: $label")
                }
            }
        )

        val okCount = results.values.count { it > 0 }
        val topKbps = results.values.filter { it > 0 }.maxOrNull() ?: 0
        val topLabel = if (topKbps > 0) formatSpeed(topKbps, "Mbps", "Kbps") else "—"
        LiveLogBuffer.i("SpeedTest", "Completed download speed probe: $okCount/${eligible.size} ok (top $topLabel)")
        results.toMap()
    }

    private suspend fun measureViaHttpProxy(proxyPort: Int): Int {
        val activeConn = AtomicReference<HttpURLConnection?>(null)
        val cancelHandle: DisposableHandle? = currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
            if (cause != null) {
                val c = activeConn.getAndSet(null)
                if (c != null) {
                    runCatching { cancelExecutor.execute { runCatching { c.disconnect() } } }
                }
            }
        }
        return try {
            val proxy = Proxy(Proxy.Type.HTTP, InetSocketAddress("127.0.0.1", proxyPort))
            for (url in SPEED_TEST_URLS) {
                currentCoroutineContext().ensureActive()
                val kbps = downloadAndMeasureKbps(url, proxy, activeConn)
                if (kbps > 0) {
                    return kbps
                }
            }
            SPEED_FAILED
        } finally {
            cancelHandle?.dispose()
            activeConn.getAndSet(null)?.let { conn ->
                runCatching { cancelExecutor.execute { runCatching { conn.disconnect() } } }
            }
        }
    }

    private fun downloadAndMeasureKbps(
        urlStr: String,
        proxy: Proxy,
        activeConn: AtomicReference<HttpURLConnection?>
    ): Int {
        var conn: HttpURLConnection? = null
        return try {
            val parsed = URL(urlStr)
            conn = (parsed.openConnection(proxy) as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) Hasuap/1.0")
                setRequestProperty("Accept", "*/*")
                setRequestProperty("Accept-Encoding", "identity")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Connection", "close")
            }
            activeConn.set(conn)

            val code = conn.responseCode
            if (code !in 200..299) {
                return SPEED_FAILED
            }

            val buf = ByteArray(16 * 1024)
            var totalBytes = 0L
            val transferStartNs = System.nanoTime()
            val maxDeadlineNs = transferStartNs + TimeUnit.MILLISECONDS.toNanos(MAX_TRANSFER_WINDOW_MS)

            conn.inputStream.use { input ->
                while (totalBytes < MAX_BYTES_PER_NODE) {
                    if (Thread.currentThread().isInterrupted) break
                    val read = input.read(buf)
                    if (read <= 0) break
                    totalBytes += read
                    if (System.nanoTime() >= maxDeadlineNs && totalBytes >= MIN_VALID_BYTES) {
                        break
                    }
                }
            }

            val elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - transferStartNs)
            computeThroughputKbps(totalBytes, elapsedMs)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            SPEED_FAILED
        } finally {
            activeConn.compareAndSet(conn, null)
            runCatching { conn?.disconnect() }
        }
    }
}
