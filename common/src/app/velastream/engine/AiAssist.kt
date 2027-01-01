package app.velastream.engine

import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * Ask about a video with your own AI (#314): its transcript and the question go to the chat address set in
 * Settings → Integrations, one that speaks OpenAI's chat completions (OpenAI, Gemini's OpenAI address, OpenRouter,
 * Ollama or LM Studio on your own computer...), with your own key. Nothing is sent anywhere until you ask.
 */
object AiAssist {
    /** a transcript longer than this is cut (about 25,000 words: well inside today's models, and what a small local one can take is up to you) */
    private const val MAX_CHARS = 150_000

    /** the address the chat goes to: a base ending in /v1 (or Gemini's /openai) gets /chat/completions added */
    fun endpoint(base: String): String {
        val b = base.trim().trimEnd('/')
        return if (b.endsWith("/chat/completions")) b else "$b/chat/completions"
    }

    /** the transcript as the AI reads it: each line after its time, [m:ss] */
    fun transcript(lines: List<Vtt.Line>): String {
        val sb = StringBuilder()
        for (l in lines) {
            val t = l.text.replace('\n', ' ').trim()
            if (t.isEmpty()) continue
            val s = l.startMs / 1000
            val stamp = if (s >= 3600) "${s / 3600}:${(s / 60 % 60).toString().padStart(2, '0')}:${(s % 60).toString().padStart(2, '0')}"
                else "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
            sb.append('[').append(stamp).append("] ").append(t).append('\n')
            if (sb.length > MAX_CHARS) { sb.append("[…the rest of the transcript is cut]\n"); break }
        }
        return sb.toString()
    }

    data class Turn(val user: Boolean, val text: String)

    /** the AI's answer to the last of [turns], with the video's title and transcript before the conversation */
    suspend fun ask(base: String, key: String, model: String, title: String, lines: List<Vtt.Line>, language: String, turns: List<Turn>): String {
        val system = "You help someone watching a YouTube video. Answer only from the video's transcript below; if it doesn't say, say so. " +
            "When you refer to a moment, give its time in square brackets exactly as in the transcript, like [12:34], so it can be tapped. " +
            "Keep answers short and plain. Answer in the language whose code is \"$language\" unless the question is in another language.\n\n" +
            "Title: $title\n\nTranscript:\n" + transcript(lines)
        val body = buildJsonObject {
            put("model", model.trim().ifEmpty { "gpt-4o-mini" })
            put("stream", false)
            putJsonArray("messages") {
                addJsonObject { put("role", "system"); put("content", system) }
                for (t in turns) addJsonObject { put("role", if (t.user) "user" else "assistant"); put("content", t.text) }
            }
        }.toString()
        val headers = buildMap {
            if (key.isNotBlank()) put("Authorization", "Bearer ${key.trim()}")
        }
        val r = parse(Net.post(endpoint(base), body, headers, waitSec = 300))
        return r.at("choices.0.message.content").str?.trim()?.ifEmpty { null }
            ?: r.at("error.message").str?.let { throw IllegalStateException(it) }
            ?: throw IllegalStateException("no answer")
    }

    private val TIME = Regex("""\[(\d{1,2}(?::\d{2}){1,2})]""")

    /** the times an answer gives, [m:ss] or [h:mm:ss], with where they sit in it and the place in the video (ms) */
    fun times(answer: String): List<Triple<IntRange, String, Long>> = TIME.findAll(answer).map { m ->
        val parts = m.groupValues[1].split(':').map { it.toLong() }
        val sec = parts.fold(0L) { a, p -> a * 60 + p }
        Triple(m.range, m.groupValues[1], sec * 1000)
    }.toList()

    /** generates 4-8 concise video chapters from [lines] as (startMs, title) pairs */
    suspend fun chapters(base: String, key: String, model: String, title: String, lines: List<Vtt.Line>, language: String): List<Pair<Long, String>> {
        val raw = ask(
            base, key, model, title, lines, language,
            listOf(Turn(true, "Divide this video into 4 to 8 concise chapters. Reply ONLY with one chapter per line in exact format: [m:ss] Chapter title")),
        )
        return raw.lines().mapNotNull { line ->
            val m = TIME.find(line) ?: return@mapNotNull null
            val sec = m.groupValues[1].split(':').map { it.toLong() }.fold(0L) { a, p -> a * 60 + p }
            val name = line.substring(m.range.last + 1).trim().trimStart('-', ':', ' ')
            if (name.isEmpty()) null else (sec * 1000) to name
        }.distinctBy { it.first }.sortedBy { it.first }
    }

    private val FILLERS = setOf(
        "so", "well", "now", "okay", "ok", "alright", "um", "uh", "like", "basically",
        "actually", "literally", "anyway", "anyways", "guys", "hey", "hello", "hi",
        "yeah", "yes", "and", "but", "then", "just", "here", "there", "this", "that",
    )
    private val TRANSITIONS = listOf(
        "first", "second", "third", "fourth", "fifth", "next", "moving on", "now let's",
        "now we", "another", "finally", "in conclusion", "to summarize", "summary",
        "step ", "part ", "number ", "tip ", "reason ", "chapter ", "bonus", "outro",
        "sabse pehle", "agla", "finally",
    )
    private val BRACKETED = Regex("""\[[^\]]*]|\([^)]*\)""")

    /**
     * 100% offline smart chapter generator (no AI URL or API key required).
     * Detects topic shifts via pause gaps, transition phrases, and vocabulary novelty.
     */
    fun offlineChapters(title: String, lines: List<Vtt.Line>): List<Pair<Long, String>> {
        val clean = lines.mapNotNull { l ->
            val t = l.text.replace(BRACKETED, " ").replace('\n', ' ').replace(Regex("\\s+"), " ").trim()
            if (t.length < 3) null else l.copy(text = t)
        }
        if (clean.size < 6) return emptyList()
        val startMs = clean.first().startMs
        val endMs = maxOf(clean.last().endMs, clean.last().startMs)
        val totalMs = endMs - startMs
        if (totalMs < 45_000L) return emptyList()

        val target = (totalMs / 120_000L).toInt().coerceIn(4, 8)
        val minGap = (totalMs / (target + 1)).coerceAtLeast(20_000L)

        fun wordsAt(idx: Int): Set<String> = (idx until minOf(clean.size, idx + 4))
            .flatMap { clean[it].text.lowercase().split(Regex("[^a-z0-9\\u0900-\\u097F]+")) }
            .filter { it.length >= 3 && it !in FILLERS }
            .toSet()

        fun prevWordsAt(idx: Int): Set<String> = (maxOf(0, idx - 5) until idx)
            .flatMap { clean[it].text.lowercase().split(Regex("[^a-z0-9\\u0900-\\u097F]+")) }
            .filter { it.length >= 3 && it !in FILLERS }
            .toSet()

        data class Candidate(val idx: Int, val ms: Long, val score: Double)
        val candidates = mutableListOf<Candidate>()
        for (i in 1 until clean.size - 1) {
            val ms = clean[i].startMs
            if (ms - startMs < minGap / 2 || endMs - ms < 15_000L) continue
            val pause = (clean[i].startMs - clean[i - 1].endMs).coerceAtLeast(0L)
            val lower = clean[i].text.lowercase()
            val cueBonus = if (TRANSITIONS.any { lower.startsWith(it) || " $it" in lower }) 2.5 else 0.0
            val cur = wordsAt(i)
            val prev = prevWordsAt(i)
            val novelty = if (cur.isEmpty()) 0.0 else cur.count { it !in prev }.toDouble() / cur.size
            val pauseScore = (pause / 1000.0).coerceAtMost(3.0)
            candidates += Candidate(i, ms, pauseScore + cueBonus + novelty * 2.0)
        }

        val picked = mutableListOf<Int>()
        for (c in candidates.sortedByDescending { it.score }) {
            if (picked.size >= target - 1) break
            if (picked.all { kotlin.math.abs(clean[it].startMs - c.ms) >= minGap }) {
                picked += c.idx
            }
        }
        picked.sort()

        fun makeTitle(idx: Int, fallback: String): String {
            val raw = buildString {
                append(clean[idx].text)
                if (clean[idx].text.split(' ').size < 4 && idx + 1 < clean.size) {
                    append(' ').append(clean[idx + 1].text)
                }
            }
            val words = raw.replace(Regex("""[.,!?;:"'—–]+"""), " ")
                .trim().split(Regex("\\s+"))
                .dropWhile { it.lowercase() in FILLERS }
                .take(5)
            val joined = words.joinToString(" ").trim()
            if (joined.length < 3) return fallback
            return joined.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

        val out = mutableListOf<Pair<Long, String>>()
        out += 0L to (title.takeIf { false } ?: makeTitle(0, "Intro"))
        for ((n, idx) in picked.withIndex()) {
            out += clean[idx].startMs to makeTitle(idx, "Part ${n + 2}")
        }
        return out.distinctBy { it.first }
    }
}
