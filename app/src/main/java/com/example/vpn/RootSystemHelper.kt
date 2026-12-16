package com.example.vpn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import com.example.core.LiveLogBuffer
import com.example.model.SplitTunnelMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.concurrent.TimeUnit

data class RootActionResult(
    val success: Boolean,
    val detail: String = ""
)

data class RootProbeStatus(
    val checked: Boolean = false,
    val checking: Boolean = false,
    val granted: Boolean = false,
    val vpnIconHidden: Boolean? = null,
    val summary: String = ""
)

/**
 * Provides both standard zero-permission Android system helpers (battery optimization check,
 * Settings shortcuts, local LAN IP discovery) and strictly allowlisted optional Root (`su`)
 * commands for hiding connections and protecting the VPN process from LMK/Doze eviction.
 *
 * Security invariant: every interpolated token (`packageName`, `port`, `pid`, `icon_blacklist`)
 * is validated against a strict regex / numeric range before building the shell command.
 */
object RootSystemHelper {

    private val PACKAGE_REGEX = Regex("^[a-zA-Z0-9._]{3,128}$")
    private val BLACKLIST_TOKEN_REGEX = Regex("^[a-z0-9_]{1,32}$")

    // --- Non-root Android system helpers (Play-policy compliant, zero special permissions) ---

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(false)
    }

    fun buildRequestBatteryOptimizationIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }

    fun openBatteryOptimizationSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isIgnoringBatteryOptimizations(context)) {
            val direct = buildRequestBatteryOptimizationIntent(context)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(direct) }.isSuccess) {
                return true
            }
        }
        val primary = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(primary) }.isSuccess) {
            return true
        }
        return openAppDetailsSettings(context)
    }

    fun openAppDetailsSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openNotificationChannelSettings(context: Context, channelId: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelIntent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(channelIntent) }.isSuccess) {
                return true
            }
            val appNotifIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(appNotifIntent) }.isSuccess) {
                return true
            }
        }
        return openAppDetailsSettings(context)
    }

    fun openSystemVpnSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun getLocalLanIpv4(): String? = runCatching {
        val ifaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching null
        while (ifaces.hasMoreElements()) {
            val nif = ifaces.nextElement()
            val name = nif.name.orEmpty().lowercase()
            if (!nif.isUp || nif.isLoopback || name.startsWith("tun") || name.startsWith("dummy")) continue
            val addrs = nif.inetAddresses
            while (addrs.hasMoreElements()) {
                val addr = addrs.nextElement()
                if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                    val host = addr.hostAddress
                    if (!host.isNullOrBlank() && !host.startsWith("172.19.0.")) {
                        return@runCatching host
                    }
                }
            }
        }
        null
    }.getOrNull()

    // --- Strictly allowlisted Root (`su`) actions ---

    suspend fun probeRoot(): RootProbeStatus = withContext(Dispatchers.IO) {
        val (ok, output) = runSu("id", timeoutMs = 4500L)
        val isRoot = ok && output.contains("uid=0")
        val iconHidden = if (isRoot) readVpnIconHiddenBlocking() else null
        if (isRoot) {
            LiveLogBuffer.i("Root", "Root access granted (${output.lineSequence().firstOrNull().orEmpty().take(64)})")
        } else {
            LiveLogBuffer.d("Root", "Root access unavailable: ${output.take(100)}")
        }
        RootProbeStatus(
            checked = true,
            checking = false,
            granted = isRoot,
            vpnIconHidden = iconHidden,
            summary = if (isRoot) "uid=0" else output.take(80)
        )
    }

    const val NAT_CHAIN_NAME = "HASUAP_PROXY"
    const val QUIC_CHAIN_NAME = "HASUAP_QUIC"

    fun resolveAppUids(
        context: Context,
        packageNames: List<String>,
        excludeUid: Int = Process.myUid()
    ): List<Int> {
        val pm = context.packageManager
        return packageNames.asSequence()
            .map { it.trim() }
            .filter { PACKAGE_REGEX.matches(it) }
            .mapNotNull { pkg ->
                runCatching { pm.getApplicationInfo(pkg, 0).uid }.getOrNull()
            }
            .filter { uid -> uid > 0 && uid != excludeUid }
            .distinct()
            .sorted()
            .toList()
    }

    fun buildClearNatProxyCommands(): List<String> = listOf(
        "iptables -t nat -D OUTPUT -p tcp -j $NAT_CHAIN_NAME 2>/dev/null || true",
        "iptables -t nat -F $NAT_CHAIN_NAME 2>/dev/null || true",
        "iptables -t nat -X $NAT_CHAIN_NAME 2>/dev/null || true",
        "iptables -t filter -D OUTPUT -p udp --dport 443 -j $QUIC_CHAIN_NAME 2>/dev/null || true",
        "iptables -t filter -F $QUIC_CHAIN_NAME 2>/dev/null || true",
        "iptables -t filter -X $QUIC_CHAIN_NAME 2>/dev/null || true"
    )

    fun buildNatProxyCommands(
        selfUid: Int,
        redirectPort: Int,
        splitMode: SplitTunnelMode,
        targetUids: List<Int>
    ): List<String> {
        require(selfUid > 0) { "Invalid self UID" }
        require(redirectPort in 1024..65535) { "Invalid redirect port" }

        val cmds = buildClearNatProxyCommands().toMutableList()
        if (splitMode == SplitTunnelMode.ALL) {
            return cmds
        }
        val cleanUids = targetUids
            .filter { uid -> uid > 0 && uid != selfUid && uid != 1051 }
            .distinct()
            .sorted()

        if (splitMode == SplitTunnelMode.ONLY && cleanUids.isEmpty()) {
            return cmds
        }

        cmds += "iptables -t nat -N $NAT_CHAIN_NAME"
        cmds += "iptables -t nat -F $NAT_CHAIN_NAME"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -m owner --uid-owner $selfUid -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -m owner --uid-owner 0 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -m owner --uid-owner 1051 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 127.0.0.0/8 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 10.0.0.0/8 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 172.16.0.0/12 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 192.168.0.0/16 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 169.254.0.0/16 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 224.0.0.0/4 -j RETURN"
        cmds += "iptables -t nat -A $NAT_CHAIN_NAME -d 240.0.0.0/4 -j RETURN"

        when (splitMode) {
            SplitTunnelMode.BYPASS -> {
                cleanUids.forEach { uid ->
                    cmds += "iptables -t nat -A $NAT_CHAIN_NAME -m owner --uid-owner $uid -j RETURN"
                }
                cmds += "iptables -t nat -A $NAT_CHAIN_NAME -p tcp -j REDIRECT --to-ports $redirectPort"
            }
            SplitTunnelMode.ONLY -> {
                cleanUids.forEach { uid ->
                    cmds += "iptables -t nat -A $NAT_CHAIN_NAME -p tcp -m owner --uid-owner $uid -j REDIRECT --to-ports $redirectPort"
                }
            }
            SplitTunnelMode.ALL -> Unit
        }
        cmds += "iptables -t nat -A OUTPUT -p tcp -j $NAT_CHAIN_NAME"
        return cmds
    }

    fun buildQuicDropCommands(
        selfUid: Int,
        splitMode: SplitTunnelMode,
        targetUids: List<Int>
    ): List<String> {
        if (selfUid <= 0 || splitMode == SplitTunnelMode.ALL) return emptyList()
        val cleanUids = targetUids
            .filter { uid -> uid > 0 && uid != selfUid && uid != 1051 }
            .distinct()
            .sorted()
        if (splitMode == SplitTunnelMode.ONLY && cleanUids.isEmpty()) return emptyList()

        val cmds = mutableListOf(
            "iptables -t filter -N $QUIC_CHAIN_NAME",
            "iptables -t filter -F $QUIC_CHAIN_NAME",
            "iptables -t filter -A $QUIC_CHAIN_NAME -m owner --uid-owner $selfUid -j RETURN",
            "iptables -t filter -A $QUIC_CHAIN_NAME -m owner --uid-owner 0 -j RETURN",
            "iptables -t filter -A $QUIC_CHAIN_NAME -m owner --uid-owner 1051 -j RETURN",
            "iptables -t filter -A $QUIC_CHAIN_NAME -d 127.0.0.0/8 -j RETURN",
            "iptables -t filter -A $QUIC_CHAIN_NAME -d 10.0.0.0/8 -j RETURN",
            "iptables -t filter -A $QUIC_CHAIN_NAME -d 172.16.0.0/12 -j RETURN",
            "iptables -t filter -A $QUIC_CHAIN_NAME -d 192.168.0.0/16 -j RETURN"
        )
        when (splitMode) {
            SplitTunnelMode.BYPASS -> {
                cleanUids.forEach { uid ->
                    cmds += "iptables -t filter -A $QUIC_CHAIN_NAME -m owner --uid-owner $uid -j RETURN"
                }
                cmds += "iptables -t filter -A $QUIC_CHAIN_NAME -p udp --dport 443 -j REJECT"
            }
            SplitTunnelMode.ONLY -> {
                cleanUids.forEach { uid ->
                    cmds += "iptables -t filter -A $QUIC_CHAIN_NAME -p udp --dport 443 -m owner --uid-owner $uid -j REJECT"
                }
            }
            SplitTunnelMode.ALL -> Unit
        }
        cmds += "iptables -t filter -I OUTPUT -p udp --dport 443 -j $QUIC_CHAIN_NAME"
        return cmds
    }

    fun applyRootProxyBlocking(
        context: Context,
        mixedPort: Int,
        redirectPort: Int,
        splitMode: SplitTunnelMode,
        splitPackages: List<String>
    ): RootActionResult {
        if (mixedPort !in 1024..65535) {
            return RootActionResult(false, "Invalid mixed port")
        }
        if (splitMode == SplitTunnelMode.ALL) {
            runSu(buildClearNatProxyCommands().joinToString(" && "))
            return applyGlobalHttpProxyBlocking(mixedPort)
        }

        // Split-tunneling active in Root Proxy mode: clear device-wide http_proxy so
        // bypassed apps connect directly, and steer selected/remaining apps via NAT redirect.
        runSu("settings put global http_proxy :0 ; settings delete global http_proxy")

        if (redirectPort !in 1024..65535 || redirectPort == mixedPort) {
            runSu(buildClearNatProxyCommands().joinToString(" && "))
            return RootActionResult(false, "Invalid redirect port")
        }

        val selfUid = Process.myUid()
        if (selfUid <= 0) {
            return RootActionResult(false, "Invalid process UID")
        }
        val targetUids = resolveAppUids(context, splitPackages, excludeUid = selfUid)
        val natCommands = buildNatProxyCommands(
            selfUid = selfUid,
            redirectPort = redirectPort,
            splitMode = splitMode,
            targetUids = targetUids
        )
        val (natOk, natOut) = runSu(natCommands.joinToString(" && "), timeoutMs = 5000L)
        if (!natOk) {
            LiveLogBuffer.w("Root", "NAT root proxy failed (${splitMode.key}): $natOut")
            runSu(buildClearNatProxyCommands().joinToString(" && "))
            if (targetUids.isEmpty() && splitMode == SplitTunnelMode.BYPASS) {
                return applyGlobalHttpProxyBlocking(mixedPort)
            }
            return RootActionResult(false, natOut)
        }

        val quicCommands = buildQuicDropCommands(
            selfUid = selfUid,
            splitMode = splitMode,
            targetUids = targetUids
        )
        if (quicCommands.isNotEmpty()) {
            val (quicOk, quicOut) = runSu(quicCommands.joinToString(" && "), timeoutMs = 4000L)
            if (!quicOk) {
                LiveLogBuffer.d("Root", "Optional UDP/443 QUIC fallback rule skipped: $quicOut")
            }
        }

        LiveLogBuffer.i(
            "Root",
            "Applied root NAT proxy -> 127.0.0.1:$redirectPort (mode=${splitMode.key}, uids=${targetUids.size})"
        )
        return RootActionResult(true, natOut)
    }

    fun applyGlobalHttpProxyBlocking(port: Int): RootActionResult {
        if (port !in 1024..65535) {
            return RootActionResult(false, "Invalid port")
        }
        val (ok, out) = runSu("settings put global http_proxy 127.0.0.1:$port")
        if (ok) {
            LiveLogBuffer.i("Root", "Applied global HTTP proxy -> 127.0.0.1:$port")
        } else {
            LiveLogBuffer.w("Root", "Failed to apply global HTTP proxy: $out")
        }
        return RootActionResult(ok, out)
    }

    fun clearGlobalHttpProxyBlocking(): RootActionResult {
        val clearNat = buildClearNatProxyCommands().joinToString(" ; ")
        val (ok, out) = runSu("$clearNat ; settings put global http_proxy :0 && settings delete global http_proxy")
        if (ok) {
            LiveLogBuffer.i("Root", "Cleared root proxy rules & global HTTP proxy")
        } else {
            LiveLogBuffer.w("Root", "Failed to clear root proxy: $out")
        }
        return RootActionResult(ok, out)
    }

    suspend fun clearGlobalHttpProxy(): RootActionResult = withContext(Dispatchers.IO) {
        clearGlobalHttpProxyBlocking()
    }

    suspend fun setVpnIconHidden(hide: Boolean): RootActionResult = withContext(Dispatchers.IO) {
        val (readOk, raw) = runSu("settings get secure icon_blacklist")
        if (!readOk) {
            return@withContext RootActionResult(false, raw)
        }
        val cleanRaw = raw.trim()
        val tokens = if (cleanRaw.isBlank() || cleanRaw.equals("null", ignoreCase = true)) {
            mutableListOf()
        } else {
            cleanRaw.split(',')
                .map { it.trim().lowercase() }
                .filter { BLACKLIST_TOKEN_REGEX.matches(it) }
                .distinct()
                .toMutableList()
        }
        if (hide) {
            if ("vpn" !in tokens) tokens.add("vpn")
        } else {
            tokens.removeAll { it == "vpn" }
        }
        val cmd = if (tokens.isEmpty()) {
            "settings delete secure icon_blacklist"
        } else {
            "settings put secure icon_blacklist ${tokens.joinToString(",")}"
        }
        val (writeOk, writeOut) = runSu(cmd)
        if (writeOk) {
            LiveLogBuffer.i("Root", if (hide) "Hidden status bar VPN icon" else "Restored status bar VPN icon")
        } else {
            LiveLogBuffer.w("Root", "icon_blacklist update failed: $writeOut")
        }
        RootActionResult(writeOk, writeOut)
    }

    suspend fun setDozeWhitelist(packageName: String, allow: Boolean): RootActionResult =
        withContext(Dispatchers.IO) {
            if (!PACKAGE_REGEX.matches(packageName)) {
                return@withContext RootActionResult(false, "Invalid package name")
            }
            val op = if (allow) "+" else "-"
            val (ok, out) = runSu("dumpsys deviceidle whitelist $op$packageName")
            if (ok) {
                LiveLogBuffer.i("Root", "Doze whitelist $op$packageName applied")
            } else {
                LiveLogBuffer.w("Root", "Doze whitelist failed: $out")
            }
            RootActionResult(ok, out)
        }

    suspend fun setBackgroundUnrestricted(packageName: String, allow: Boolean): RootActionResult =
        withContext(Dispatchers.IO) {
            if (!PACKAGE_REGEX.matches(packageName)) {
                return@withContext RootActionResult(false, "Invalid package name")
            }
            val cmd = if (allow) {
                "cmd appops set $packageName RUN_IN_BACKGROUND allow && " +
                    "cmd appops set $packageName RUN_ANY_IN_BACKGROUND allow && " +
                    "am set-standby-bucket $packageName active"
            } else {
                "cmd appops set $packageName RUN_IN_BACKGROUND default && " +
                    "cmd appops set $packageName RUN_ANY_IN_BACKGROUND default"
            }
            val (ok, out) = runSu(cmd)
            if (ok) {
                LiveLogBuffer.i(
                    "Root",
                    if (allow) "Set background AppOps=allow & standby bucket=active"
                    else "Restored default background AppOps"
                )
            } else {
                LiveLogBuffer.w("Root", "Background AppOps update failed: $out")
            }
            RootActionResult(ok, out)
        }

    fun applyOomProtectBlocking(appPid: Int, xrayPid: Long?): RootActionResult {
        if (appPid <= 0) return RootActionResult(false, "Invalid PID")
        val cmds = mutableListOf("echo -900 > /proc/$appPid/oom_score_adj")
        if (xrayPid != null && xrayPid > 0L) {
            cmds.add("echo -900 > /proc/$xrayPid/oom_score_adj")
        }
        val (ok, out) = runSu(cmds.joinToString(" ; "))
        if (ok) {
            LiveLogBuffer.i(
                "Root",
                "Applied oom_score_adj=-900 (pid=$appPid${if (xrayPid != null && xrayPid > 0) ", xray=$xrayPid" else ""})"
            )
        } else {
            LiveLogBuffer.w("Root", "oom_score_adj failed: $out")
        }
        return RootActionResult(ok, out)
    }

    suspend fun applyOomProtect(appPid: Int, xrayPid: Long?): RootActionResult =
        withContext(Dispatchers.IO) {
            applyOomProtectBlocking(appPid, xrayPid)
        }

    private fun readVpnIconHiddenBlocking(): Boolean? {
        val (ok, raw) = runSu("settings get secure icon_blacklist", timeoutMs = 2500L)
        if (!ok) return null
        val clean = raw.trim()
        if (clean.isBlank() || clean.equals("null", ignoreCase = true)) return false
        return clean.split(',').any { it.trim().equals("vpn", ignoreCase = true) }
    }

    private fun runSu(command: String, timeoutMs: Long = 4000L): Pair<Boolean, String> {
        var proc: java.lang.Process? = null
        return try {
            proc = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            val outBuilder = StringBuilder()
            val readerThread = Thread {
                runCatching {
                    BufferedReader(InputStreamReader(proc.inputStream)).use { reader ->
                        val buf = CharArray(512)
                        while (true) {
                            val n = reader.read(buf)
                            if (n <= 0) break
                            if (outBuilder.length < 1024) {
                                outBuilder.append(buf, 0, n.coerceAtMost(1024 - outBuilder.length))
                            }
                        }
                    }
                }
            }.apply {
                isDaemon = true
                start()
            }
            val finished = proc.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!finished) {
                proc.destroyForcibly()
                return false to "timeout"
            }
            readerThread.join(300L)
            val exitCode = proc.exitValue()
            (exitCode == 0) to outBuilder.toString().trim()
        } catch (e: Exception) {
            false to (e.message?.take(120) ?: "su unavailable")
        } finally {
            runCatching { proc?.destroy() }
        }
    }
}
