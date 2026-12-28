package app.velastream.engine

/**
 * Multi-provider song lyrics engine (free & keyless, no account needed):
 * 1. YouTube Music (exact video ID, synced where available)
 * 2. LRCLIB (lrclib.net, synced/plain, 6 cleaned queries)
 * 3. NetEase Cloud Music (synced LRC)
 * 4. KuGou (synced LRC, base64 decoded)
 * 5. LyricsPlus (community synced endpoint)
 * 6. SimpMusic (community synced endpoint)
 * 7. lyrics.ovh (plain text fallback)
 *
 * Includes per-provider cooldown backoff so rate-limited/failing endpoints are skipped
 * automatically without hammering them, plus session caching.
 */
object Lyrics {
    data class Line(val ms: Long, val text: String)

    /** [lines] carry times when [synced]; else they are plain lyrics with time 0 */
    data class Found(val lines: List<Line>, val synced: Boolean, val youTube: Boolean = false, val source: String = "")

    // only touched from the main thread (the lyrics view asks)
    private val cache = HashMap<String, Found>()
    private val missing = HashMap<String, Boolean>()
    private val cooldownUntil = HashMap<String, Long>()
    private const val COOLDOWN_MS = 10 * 60_000L

    private val HEADERS = mapOf(
        "User-Agent" to "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36",
        "Accept" to "application/json, text/plain, */*",
        "Accept-Language" to "en-US,en;q=0.9,hi;q=0.8",
    )

    private val LRC_HEADERS = mapOf(
        "User-Agent" to "VelaStream/0.0.13 (https://github.com/masudur0411/VelaStream)",
        "Accept" to "application/json",
    )

    private fun isAvailable(provider: String): Boolean {
        val until = cooldownUntil[provider] ?: return true
        if (Sys.nowMs() >= until) {
            cooldownUntil.remove(provider)
            return true
        }
        return false
    }

    private fun markCooldown(provider: String, e: Throwable) {
        val msg = e.message.orEmpty()
        // Cool down longer on 403/429/503 or timeouts so we don't hammer rate-limited endpoints
        if ("429" in msg || "403" in msg || "503" in msg || "timeout" in msg.lowercase() || "timed out" in msg.lowercase()) {
            cooldownUntil[provider] = Sys.nowMs() + COOLDOWN_MS
        } else {
            cooldownUntil[provider] = Sys.nowMs() + 2 * 60_000L
        }
    }

    /** null: none found (or no connection) */
    suspend fun find(s: Song): Found? {
        cache[s.id]?.let { return it }
        if (missing[s.id] == true) return null

        var bestPlain: Found? = null
        fun consider(f: Found?): Found? {
            if (f == null) return null
            if (f.lines.none { it.text.isNotEmpty() }) return null
            if (f.synced) {
                cache[s.id] = f
                return f
            }
            if (bestPlain == null) bestPlain = f
            return null
        }

        // 1. YouTube Music (exact video ID — can't belong to another song)
        if (isAvailable("ytm")) consider(youTube(s.id))?.let { return it }

        val qs = queries(s.title, s.artist)

        // 2. LRCLIB (high-quality open synced LRC database)
        if (isAvailable("lrclib")) consider(lrclib(s, qs))?.let { return it }

        // 3. NetEase Cloud Music (huge synced LRC catalog for Hindi/English/Asian tracks)
        if (isAvailable("netease")) consider(netease(s, qs))?.let { return it }

        // 4. KuGou (massive synced LRC fallback)
        if (isAvailable("kugou")) consider(kugou(s, qs))?.let { return it }

        // 5. LyricsPlus community synced endpoint
        if (isAvailable("lyricsplus")) consider(lyricsPlus(s))?.let { return it }

        // 6. SimpMusic community lyrics endpoint
        if (isAvailable("simpmusic")) consider(simpmusic(s.id))?.let { return it }

        // 7. Return best plain lyrics found so far before hitting lyrics.ovh
        bestPlain?.let { cache[s.id] = it; return it }

        // 8. lyrics.ovh plain lyrics last-resort fallback
        if (isAvailable("lyricsovh")) consider(lyricsOvh(s))?.let { return it }

        bestPlain?.let { cache[s.id] = it; return it }
        missing[s.id] = true
        return null
    }

    private suspend fun lrclib(s: Song, qs: List<String>): Found? {
        for (q in qs.take(6)) {
            val list = try {
                parse(Net.get("https://lrclib.net/api/search?q=" + urlEncode(q), LRC_HEADERS)).arr
            } catch (e: Exception) {
                markCooldown("lrclib", e)
                return null
            }
            val exact = choose(list, s.lengthSec)
            val pick = exact ?: loose(list, q) ?: continue
            val synced = if (exact == null) null else pick.at("syncedLyrics").str?.takeIf { it.isNotBlank() }
            val found = if (synced != null) Found(lrc(synced), true, source = "LRCLIB")
            else Found((pick.at("plainLyrics").str ?: "").lines().map { Line(0, it.trim()) }, false, source = "LRCLIB")
            if (found.lines.none { it.text.isNotEmpty() }) continue
            return found
        }
        return null
    }

    /** NetEase Cloud Music search + synced LRC fetch */
    private suspend fun netease(s: Song, qs: List<String>): Found? {
        val q = qs.firstOrNull() ?: return null
        val neHeaders = HEADERS + mapOf("Referer" to "https://music.163.com/")
        val songs = try {
            parse(Net.get("https://music.163.com/api/search/get?s=" + urlEncode(q) + "&type=1&limit=5", neHeaders))
                .at("result.songs").arr
        } catch (e: Exception) {
            markCooldown("netease", e)
            return null
        }
        val match = songs.firstOrNull { item ->
            val durSec = (item.at("duration").str?.toLongOrNull() ?: 0L) / 1000L
            s.lengthSec == 0 || durSec == 0L || kotlin.math.abs(durSec - s.lengthSec) <= 8
        } ?: songs.firstOrNull() ?: return null
        val id = match.at("id").str ?: return null
        val lrcRaw = try {
            parse(Net.get("https://music.163.com/api/song/lyric?id=$id&lv=1&tv=-1", neHeaders))
                .at("lrc.lyric").str.orEmpty()
        } catch (e: Exception) {
            markCooldown("netease", e)
            return null
        }
        if (lrcRaw.isBlank()) return null
        val timed = lrc(lrcRaw)
        return if (timed.size >= 2) Found(timed, true, source = "NetEase")
        else Found(lrcRaw.lines().map { Line(0, it.trim()) }, false, source = "NetEase")
    }

    /** KuGou search + candidate + base64 LRC fetch */
    private suspend fun kugou(s: Song, qs: List<String>): Found? {
        val q = qs.firstOrNull() ?: return null
        val candidates = try {
            parse(Net.get("https://lyrics.kugou.com/search?ver=1&man=yes&client=pc&keyword=" + urlEncode(q) + "&duration=" + (s.lengthSec * 1000), HEADERS))
                .at("candidates").arr
        } catch (e: Exception) {
            markCooldown("kugou", e)
            return null
        }
        val pick = candidates.firstOrNull() ?: return null
        val id = pick.at("id").str ?: return null
        val key = pick.at("accesskey").str ?: return null
        val encoded = try {
            parse(Net.get("https://lyrics.kugou.com/download?ver=1&client=pc&id=$id&accesskey=$key&fmt=lrc&charset=utf8", HEADERS))
                .at("content").str.orEmpty()
        } catch (e: Exception) {
            markCooldown("kugou", e)
            return null
        }
        if (encoded.isBlank()) return null
        val decoded = runCatching { decodeBase64(encoded) }.getOrNull().orEmpty()
        if (decoded.isBlank()) return null
        val timed = lrc(decoded)
        return if (timed.size >= 2) Found(timed, true, source = "KuGou")
        else Found(decoded.lines().map { Line(0, it.trim()) }, false, source = "KuGou")
    }

    /** LyricsPlus community worker endpoint */
    private suspend fun lyricsPlus(s: Song): Found? {
        val (titleClean, artistClean) = cleanPair(s.title, s.artist)
        if (titleClean.isBlank()) return null
        val url = "https://lyricsplus.prjktla.workers.dev/v2/lyrics/get?title=" + urlEncode(titleClean) +
            "&artist=" + urlEncode(artistClean) + "&duration=" + s.lengthSec
        val obj = try {
            parse(Net.get(url, HEADERS))
        } catch (e: Exception) {
            markCooldown("lyricsplus", e)
            return null
        }
        val lines = obj.at("lyrics").arr.mapNotNull { el ->
            val txt = el.at("text").str?.trim().orEmpty()
            if (txt.isEmpty()) return@mapNotNull null
            val ms = el.at("time").str?.toLongOrNull() ?: 0L
            Line(ms, txt)
        }
        if (lines.size < 2) return null
        val synced = lines.any { it.ms > 0L }
        return Found(lines, synced, source = "LyricsPlus")
    }

    /** SimpMusic community lyrics API */
    private suspend fun simpmusic(videoId: String): Found? {
        val arr = try {
            parse(Net.get("https://api-lyrics.simpmusic.org/v1/" + urlEncode(videoId), HEADERS)).arr
        } catch (e: Exception) {
            markCooldown("simpmusic", e)
            return null
        }
        val pick = arr.firstOrNull { !it.at("syncedLyrics").str.isNullOrBlank() }
            ?: arr.firstOrNull { !it.at("plainLyrics").str.isNullOrBlank() }
            ?: return null
        val synced = pick.at("syncedLyrics").str?.takeIf { it.isNotBlank() }
        return if (synced != null) Found(lrc(synced), true, source = "SimpMusic")
        else Found((pick.at("plainLyrics").str ?: "").lines().map { Line(0, it.trim()) }, false, source = "SimpMusic")
    }

    /** Fallback plain lyrics provider (api.lyrics.ovh) */
    private suspend fun lyricsOvh(s: Song): Found? {
        val (titleClean, artistClean) = cleanPair(s.title, s.artist)
        if (artistClean.isBlank() || titleClean.isBlank()) return null
        val url = "https://api.lyrics.ovh/v1/" + urlEncode(artistClean) + "/" + urlEncode(titleClean)
        val raw = try {
            parse(Net.get(url, HEADERS)).at("lyrics").str?.trim().orEmpty()
        } catch (e: Exception) {
            markCooldown("lyricsovh", e)
            return null
        }
        if (raw.length < 20) return null
        val lines = raw.lines().map { Line(0, it.trim()) }
        return if (lines.none { it.text.isNotEmpty() }) null else Found(lines, false, source = "lyrics.ovh")
    }

    /** YouTube Music's own lyrics tab (browse id starting MPLY). */
    private suspend fun youTube(videoId: String): Found? = runCatching {
        val next = InnerTube.call("next", mapOf("videoId" to videoId), Clients.MUSIC)
        val tab = next.findAll("browseEndpoint").firstOrNull { it.at("browseId").str?.startsWith("MPLY") == true } ?: return null
        val body = mapOf("browseId" to tab.at("browseId").str, "params" to tab.at("params").str)
        val timed = InnerTube.call("browse", body, Clients.MUSIC_ANDROID)
            .findAll("timedLyricsData").firstOrNull().arr
            .mapNotNull { l ->
                val ms = l.at("cueRange.startTimeMilliseconds").str?.toLongOrNull() ?: return@mapNotNull null
                Line(ms, (l.at("lyricLine").str ?: "").trim())
            }
        if (timed.count { it.text.isNotEmpty() && it.text.any { c -> c != '♪' && !c.isWhitespace() } } >= 2) {
            return Found(timed, true, youTube = true, source = "YouTube Music")
        }
        val plain = InnerTube.call("browse", body, Clients.MUSIC)
            .findAll("musicDescriptionShelfRenderer").firstOrNull()
            ?.at("description.runs")?.arr?.joinToString("") { it.at("text").str ?: "" }.orEmpty()
        if (plain.isBlank()) null else Found(plain.lines().map { Line(0, it.trim()) }, false, youTube = true, source = "YouTube Music")
    }.onFailure { markCooldown("ytm", it) }.getOrNull()

    private fun cleanPair(title: String, artist: String): Pair<String, String> {
        val artistClean = clean(artist.removeSuffix(" - Topic").replace(Regex("(?i)vevo|official|\\bchannel\\b|\\(.*?\\)|\\[.*?]"), " "))
        val titleClean = clean(
            title
                .replace(Regex("^[^:]{2,25}:\\s*"), "")
                .replace(Regex("(?i)\\b(official|music video|full video|lyrical|lyrics?( video)?|audio|visualizer|hd|4k)\\b"), " ")
                .replace(Regex("[\\[【(（].*?[\\]】)）]"), " "),
        )
        return titleClean to artistClean
    }

    /** the result whose length matches the song's (within 5 seconds), timed lyrics first */
    private fun choose(list: List<kotlinx.serialization.json.JsonElement>, len: Int): kotlinx.serialization.json.JsonElement? {
        val fits = list.filter { r ->
            if (r.at("instrumental").bool) return@filter false
            val d = r.at("duration").str?.toDoubleOrNull() ?: return@filter len == 0
            len == 0 || kotlin.math.abs(d - len) <= 5
        }
        return fits.firstOrNull { !it.at("syncedLyrics").str.isNullOrBlank() } ?: fits.firstOrNull { !it.at("plainLyrics").str.isNullOrBlank() }
    }

    /** a result whose song name is in what was searched for, when no length fits */
    private fun loose(list: List<kotlinx.serialization.json.JsonElement>, q: String): kotlinx.serialization.json.JsonElement? {
        val query = q.lowercase()
        return list.firstOrNull { r ->
            val name = clean(r.at("trackName").str ?: "").lowercase()
            !r.at("instrumental").bool && name.length >= 3 && query.contains(name) && !r.at("plainLyrics").str.isNullOrBlank()
        }
    }

    /** Generates cleaned search queries handling YouTube / Bollywood / K-pop title patterns. */
    fun queries(title: String, channel: String): List<String> {
        var t = title.replace(Regex("[\\[【].*?[\\]】]"), " ")
        var artistFromTitle: String? = null
        Regex("^(.*?)(?:^|\\s)['‘\"“](.+?)['’\"”](?=\\s|$)(.*)$").find(t.trim())?.let { m ->
            if (m.groupValues[1].isNotBlank()) artistFromTitle = m.groupValues[1].trim()
            t = m.groupValues[2] + " " + m.groupValues[3]
        }
        if (artistFromTitle == null) Regex("^(.+?)\\s+[-_–]\\s+(.+)$").find(t.trim())?.let { m ->
            artistFromTitle = m.groupValues[1].trim(); t = m.groupValues[2]
        }
        t = t.replace(Regex("^[^:]{2,25}:\\s*"), " ")
        t = t.replace(Regex("(?i)\\b(official|full video|music video|m/?v|lyrical|lyrics?( video)?|audio|visualizer|performance video|live clip|hd|4k)\\b"), " ")
        val main = clean(t.replace(Regex("\\(.*?\\)+|（.*?）"), " "))
        val inner = Regex("\\(([^()]+)\\)").findAll(t).map { clean(it.groupValues[1]) }
            .firstOrNull { it.isNotEmpty() && !Regex("(?i)^(feat|ft|prod|with|from|ost)\\b").containsMatchIn(it) }
        val ch = channel.removeSuffix(" - Topic").replace(Regex("(?i)vevo|official|\\bchannel\\b"), " ")
        val chMain = clean(ch.replace(Regex("[\\[(（].*?[\\])）]"), " "))
        val chInner = Regex("[\\[(（]([^\\])）]+)[\\])）]").find(ch)?.groupValues?.get(1)?.let(::clean)
        val artists = listOfNotNull(artistFromTitle?.let { clean(it.replace(Regex("\\(.*?\\)"), " ")) }, chInner, chMain).filter { it.isNotEmpty() }.distinct()
        val titles = listOfNotNull(main.takeIf { it.isNotEmpty() }, inner).distinct()
        return buildList {
            for (a in artists.take(2)) for (x in titles) add("$x $a")
            titles.firstOrNull()?.let { add(it) }
        }.distinct()
    }

    private fun clean(s: String) = s.replace(Regex("[\"'“”‘’|]"), " ").replace(Regex("\\s+"), " ").trim()

    /** Pure-Kotlin RFC 4648 Base64 decoder (works identically on Android, JVM & native). */
    private fun decodeBase64(input: String): String {
        val table = IntArray(128) { -1 }
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        for (i in chars.indices) table[chars[i].code] = i
        val out = ArrayList<Byte>(input.length * 3 / 4)
        var acc = 0
        var bits = 0
        for (ch in input) {
            if (ch == '=') break
            val code = ch.code
            if (code >= 128) continue
            val v = table[code]
            if (v < 0) continue
            acc = (acc shl 6) or v
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out.add(((acc shr bits) and 0xFF).toByte())
            }
        }
        return out.toByteArray().decodeToString()
    }

    /** "[01:02.34] words" (a line may carry several times) */
    fun lrc(text: String): List<Line> {
        val stamp = Regex("\\[(\\d+):(\\d+(?:\\.\\d+)?)]")
        return text.lines().flatMap { l ->
            val times = stamp.findAll(l).toList()
            if (times.isEmpty()) return@flatMap emptyList()
            val words = l.substring(times.last().range.last + 1).trim()
            times.map { m -> Line((m.groupValues[1].toLong() * 60_000 + (m.groupValues[2].toDouble() * 1000).toLong()), words) }
        }.sortedBy { it.ms }
    }
}
