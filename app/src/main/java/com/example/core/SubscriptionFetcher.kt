package com.example.core

import com.example.data.HwidConfig
import com.example.model.VpnProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import java.io.ByteArrayOutputStream
import java.net.URLDecoder
import java.util.concurrent.TimeUnit

data class FetchedSubscription(
    val title: String?,
    val profiles: List<VpnProfile>,
    val uploadBytes: Long,
    val downloadBytes: Long,
    val totalBytes: Long,
    val expireEpochSec: Long,
    val updateIntervalHours: Int?,
    val hasQuotaMetadata: Boolean = false
)

internal data class ParsedUserInfo(
    val uploadBytes: Long = 0L,
    val downloadBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val expireEpochSec: Long = 0L,
    val hasAnyField: Boolean = false
)

internal data class BodySubscriptionMeta(
    val title: String? = null,
    val userInfo: ParsedUserInfo? = null,
    val updateIntervalHours: Int? = null
)

object SubscriptionFetcher {
    private const val MAX_BODY_BYTES = 8 * 1024 * 1024
    private const val MILLIS_THRESHOLD_EPOCH = 10_000_000_000L

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetch(
        url: String,
        subscriptionId: String? = null,
        hwidConfig: HwidConfig = HwidConfig()
    ): Result<FetchedSubscription> =
        withContext(Dispatchers.IO) {
            runCatching {
                val headers = hwidConfig.buildHeadersMap()
                val hwidNote = if (hwidConfig.enabled && headers.containsKey("x-hwid")) {
                    "hwid=on (${hwidConfig.maskedHwid()})"
                } else {
                    "hwid=off"
                }
                LiveLogBuffer.i("SubFetch", "Fetching subscription: ${url.take(64)}… [$hwidNote]")
                val reqBuilder = Request.Builder().url(url.trim())
                headers.forEach { (k, v) ->
                    if (v.isNotBlank()) reqBuilder.header(k, v)
                }
                val request = reqBuilder.build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code} ${response.message}")
                    }
                    val body = readBoundedBody(response.body, MAX_BODY_BYTES)
                    val bodyMeta = parseBodyMetadata(body)

                    val userInfoHeader = response.header("subscription-userinfo")
                        ?: response.header("Subscription-Userinfo")
                    val rawTitle = response.header("profile-title")
                        ?: response.header("Profile-Title")
                    val rawDisposition = response.header("content-disposition")
                        ?: response.header("Content-Disposition")
                    val rawInterval = response.header("profile-update-interval")
                        ?: response.header("Profile-Update-Interval")

                    val parsedTitle = parseProfileTitle(rawTitle)
                        ?: bodyMeta.title
                        ?: parseContentDispositionTitle(rawDisposition)

                    val headerInfo = parseUserInfoHeader(userInfoHeader)
                    val effectiveInfo = when {
                        headerInfo.hasAnyField -> headerInfo
                        bodyMeta.userInfo?.hasAnyField == true -> bodyMeta.userInfo
                        else -> ParsedUserInfo()
                    }
                    val intervalHours = rawInterval?.trim()?.toIntOrNull()?.coerceIn(1, 720)
                        ?: bodyMeta.updateIntervalHours

                    val profiles = UriParser.parseBulk(body, subscriptionId)

                    LiveLogBuffer.i(
                        "SubFetch",
                        "Parsed ${profiles.size} nodes from subscription (${parsedTitle ?: "untitled"}, quota=${effectiveInfo.hasAnyField})"
                    )
                    FetchedSubscription(
                        title = parsedTitle,
                        profiles = profiles,
                        uploadBytes = effectiveInfo.uploadBytes,
                        downloadBytes = effectiveInfo.downloadBytes,
                        totalBytes = effectiveInfo.totalBytes,
                        expireEpochSec = effectiveInfo.expireEpochSec,
                        updateIntervalHours = intervalHours,
                        hasQuotaMetadata = effectiveInfo.hasAnyField
                    )
                }
            }.onFailure { err ->
                LiveLogBuffer.e("SubFetch", "Failed to fetch subscription: ${err.message}")
            }
        }

    internal fun parseProfileTitle(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val t = raw.trim()
        return if (t.startsWith("base64:", ignoreCase = true)) {
            UriParser.decodeBase64Flexible(t.substringAfter(":"))?.trim()?.takeIf { it.isNotBlank() }?.take(160)
        } else {
            t.takeIf { it.isNotBlank() }?.take(160)
        }
    }

    internal fun parseContentDispositionTitle(header: String?): String? {
        if (header.isNullOrBlank()) return null
        val utf8Match = Regex("""filename\*\s*=\s*(?:UTF-8|utf-8)''([^;]+)""")
            .find(header)?.groupValues?.getOrNull(1)?.trim()
        if (!utf8Match.isNullOrBlank()) {
            val decoded = runCatching { URLDecoder.decode(utf8Match, "UTF-8") }.getOrNull()?.trim()
            if (!decoded.isNullOrBlank()) {
                return decoded.substringBeforeLast('.').ifBlank { decoded }.take(160)
            }
        }
        val plainMatch = Regex("""filename\s*=\s*"?([^";]+)"?""", RegexOption.IGNORE_CASE)
            .find(header)?.groupValues?.getOrNull(1)?.trim()
        if (!plainMatch.isNullOrBlank()) {
            return plainMatch.substringBeforeLast('.').ifBlank { plainMatch }.take(160)
        }
        return null
    }

    internal fun parseUserInfoHeader(header: String?): ParsedUserInfo {
        if (header.isNullOrBlank()) return ParsedUserInfo()
        var up = 0L
        var down = 0L
        var total = 0L
        var expire = 0L
        var found = false
        header.split(';', ',').forEach { part ->
            val kv = part.trim().split('=', limit = 2)
            if (kv.size == 2) {
                val parsed = kv[1].trim().toDoubleOrNull()?.toLong()?.coerceAtLeast(0L) ?: return@forEach
                when (kv[0].trim().lowercase()) {
                    "upload" -> {
                        up = parsed
                        found = true
                    }
                    "download" -> {
                        down = parsed
                        found = true
                    }
                    "total" -> {
                        total = parsed
                        found = true
                    }
                    "expire" -> {
                        expire = normalizeEpochSeconds(parsed)
                        found = true
                    }
                }
            }
        }
        return ParsedUserInfo(
            uploadBytes = up,
            downloadBytes = down,
            totalBytes = total,
            expireEpochSec = expire,
            hasAnyField = found
        )
    }

    internal fun parseBodyMetadata(body: String): BodySubscriptionMeta {
        if (body.isBlank()) return BodySubscriptionMeta()
        var title: String? = null
        var userInfo: ParsedUserInfo? = null
        var intervalHours: Int? = null
        body.lineSequence().take(24).forEach { rawLine ->
            val line = rawLine.trim()
            if (!line.startsWith("#") && !line.startsWith("//")) return@forEach
            val cleaned = line.trimStart('#', '/').trim()
            val colonIdx = cleaned.indexOf(':')
            if (colonIdx <= 0) return@forEach
            val key = cleaned.substring(0, colonIdx).trim().lowercase()
            val value = cleaned.substring(colonIdx + 1).trim()
            when (key) {
                "profile-title" -> if (title == null) title = parseProfileTitle(value)
                "subscription-userinfo" -> if (userInfo == null) {
                    val parsed = parseUserInfoHeader(value)
                    if (parsed.hasAnyField) userInfo = parsed
                }
                "profile-update-interval" -> if (intervalHours == null) {
                    intervalHours = value.toIntOrNull()?.coerceIn(1, 720)
                }
            }
        }
        return BodySubscriptionMeta(title = title, userInfo = userInfo, updateIntervalHours = intervalHours)
    }

    internal fun normalizeEpochSeconds(raw: Long): Long {
        if (raw <= 0L) return 0L
        return if (raw > MILLIS_THRESHOLD_EPOCH) raw / 1000L else raw
    }

    private fun readBoundedBody(body: ResponseBody?, maxBytes: Int): String {
        if (body == null) return ""
        val declared = body.contentLength()
        if (declared > maxBytes) {
            error("Subscription response too large ($declared bytes)")
        }
        val stream = body.byteStream()
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val n = stream.read(buf)
            if (n < 0) break
            total += n
            if (total > maxBytes) {
                error("Subscription response exceeds ${maxBytes / (1024 * 1024)} MB limit")
            }
            out.write(buf, 0, n)
        }
        return out.toByteArray().toString(Charsets.UTF_8)
    }
}
