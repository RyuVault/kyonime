package eu.kanade.tachiyomi.ui.player.loader

import android.util.Log
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.network.NetworkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.util.concurrent.TimeUnit

/**
 * Last-resort resolver for the video hosts KYONIME players hit most often.
 * Runs only when the source extension returned no playable URL (null, empty or literal "null").
 * It fetches the hoster page with the extension's own headers and pulls the direct HLS/MP4 link
 * out of the markup; it never bypasses a paywall, it only reads URLs the page already exposes.
 */
object KyonimeHostFallback {
    private const val TAG = "KyonimeHostFallback"

    private val client by lazy {
        Injekt.get<NetworkHelper>().client.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(40, TimeUnit.SECONDS)
            .build()
    }

    private val hlsRegex = Regex("""https?://[^\s"'<>\\]+?\.m3u8(?:\?[^\s"'<>\\]*)?""")
    private val mp4Regex = Regex("""https?://[^\s"'<>\\]+?\.mp4(?:\?[^\s"'<>\\]*)?""")

    /** Hostname families this fallback knows how to read, in probe order. */
    private val mp4uploadHosts = listOf("mp4upload.com", "mp4upload.to")
    private val voeHosts = listOf("voe.sx", "voe.to", "voe-network.net")
    private val doodHosts = listOf("dood", "dsvplay.com", "mp4cache.com", "doodstream.com")
    private val streamtapeHosts = listOf("streamtape.com", "streamtape.to", "streamtape.net", "shavetape.cash")

    /**
     * Tries to turn an unresolved [video] into a direct-stream [Video].
     * @return the resolved video, or null when the host is unknown, the page is unreachable,
     *         or no media link was found in the response body.
     */
    suspend fun resolve(video: Video): Video? = withContext(Dispatchers.IO) {
        val rawUrl = video.videoUrl.trim()
        if (rawUrl.isEmpty() || rawUrl == "null" || rawUrl.startsWith("magnet")) return@withContext null
        if (rawUrl.contains(".m3u8") || rawUrl.contains(".mp4")) return@withContext null

        val host = rawUrl.toHttpUrlOrNull()?.host?.lowercase() ?: return@withContext null
        val family = familyOf(host) ?: return@withContext null
        val body = fetch(rawUrl, video) ?: run {
            Log.w(TAG, "resolve($family): page fetch failed for host=$host")
            return@withContext null
        }
        val normalized = body.replace("\\/", "/")
        val media = when (family) {
            "mp4upload" -> pick(normalized, preferred = listOf(mp4Regex, hlsRegex))
            "voe" -> pick(normalized, preferred = listOf(hlsRegex, mp4Regex))
            "dood" -> pick(normalized, preferred = listOf(mp4Regex, hlsRegex))
            "streamtape" -> pick(normalized, preferred = listOf(mp4Regex, hlsRegex))
            else -> null
        }
        if (media == null) {
            Log.w(TAG, "resolve($family): no media URL found on $host (page ${body.length} chars)")
            return@withContext null
        }
        Log.i(TAG, "resolve($family): recovered direct URL from $host")
        video.copy(videoUrl = media, initialized = true, preferred = true)
    }

    private fun familyOf(host: String): String? = when {
        mp4uploadHosts.any { host == it || host.endsWith(".$it") } -> "mp4upload"
        voeHosts.any { host == it || host.endsWith(".$it") } -> "voe"
        doodHosts.any { host == it || host.endsWith(".$it") || host.contains(it) } -> "dood"
        streamtapeHosts.any { host == it || host.endsWith(".$it") } -> "streamtape"
        else -> null
    }

    private fun fetch(url: String, video: Video): String? = try {
        val builder = Request.Builder().url(url).get()
        video.headers?.let { headers ->
            headers.names().forEach { name -> builder.header(name, headers[name] ?: "") }
        }
        client.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "fetch ${response.code} for ${response.request.url.host}")
                null
            } else {
                response.body?.string()
            }
        }
    } catch (e: Exception) {
        Log.w(TAG, "fetch failed: ${e.javaClass.simpleName}")
        null
    }

    private fun pick(text: String, preferred: List<Regex>): String? {
        for (regex in preferred) {
            val match = regex.find(text)?.value
            if (!match.isNullOrBlank()) return match
        }
        return null
    }
}
