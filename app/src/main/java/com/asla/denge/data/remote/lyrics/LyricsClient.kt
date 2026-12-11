package com.asla.denge.data.remote.lyrics

import android.util.LruCache
import com.asla.denge.domain.model.LyricsLine
import com.asla.denge.domain.model.LyricsResult
import com.asla.denge.util.Romanizer
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.abs

@Serializable
private data class LrcLibTrackDto(
    val id: Long = 0,
    val trackName: String? = null,
    val artistName: String? = null,
    val duration: Double? = null,
    val instrumental: Boolean = false,
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null,
)

private data class CachedLyricsEntry(
    val result: LyricsResult?,
)

/**
 * Lightweight LRCLIB lyrics client with cover-title sanitization and in-memory LRU cache.
 */
class LyricsClient(
    private val httpClient: HttpClient,
    private val json: Json,
) {
    private val cache = LruCache<String, CachedLyricsEntry>(60)

    suspend fun getLyrics(
        videoId: String,
        title: String,
        artist: String,
        durationMs: Long,
    ): LyricsResult? = withContext(Dispatchers.IO) {
        synchronized(cache) {
            cache.get(videoId)?.let { return@withContext it.result }
        }

        val (cleanTitle, cleanArtist) = sanitizeTrackQuery(title, artist)
        val durationSec = (durationMs / 1000L).toInt().takeIf { it > 0 }

        var matchedDto: LrcLibTrackDto? = null

        // Stage 1: Exact match via /api/get
        if (cleanTitle.isNotBlank() && cleanArtist.isNotBlank()) {
            matchedDto = fetchExact(cleanTitle, cleanArtist, durationSec)
        }

        // Stage 2: Search with title + artist
        if (matchedDto == null && cleanTitle.isNotBlank()) {
            val query = if (cleanArtist.isNotBlank()) "$cleanTitle $cleanArtist" else cleanTitle
            matchedDto = searchBestMatch(
                query = query,
                cleanTitle = cleanTitle,
                cleanArtist = cleanArtist,
                durationSec = durationSec,
                requireDurationClose = false,
            )
        }

        // Stage 3: Fallback search by clean title only (helps for covers where channel != original artist)
        if (matchedDto == null && cleanTitle.isNotBlank() && cleanArtist.isNotBlank()) {
            matchedDto = searchBestMatch(
                query = cleanTitle,
                cleanTitle = cleanTitle,
                cleanArtist = cleanArtist,
                durationSec = durationSec,
                requireDurationClose = true,
            )
        }

        val result = matchedDto?.toLyricsResult(videoId)

        if (result != null) {
            synchronized(cache) {
                cache.put(videoId, CachedLyricsEntry(result))
            }
        }

        result
    }

    private suspend fun fetchExact(
        trackName: String,
        artistName: String,
        durationSec: Int?,
    ): LrcLibTrackDto? {
        return try {
            val response = httpClient.get("$LRCLIB_BASE_URL/get") {
                header("User-Agent", USER_AGENT)
                parameter("track_name", trackName)
                parameter("artist_name", artistName)
                if (durationSec != null) {
                    parameter("duration", durationSec)
                }
            }
            if (!response.status.isSuccess()) return null
            val dto = json.decodeFromString<LrcLibTrackDto>(response.bodyAsText())
            if (dto.hasUsableLyrics()) dto else null
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun searchBestMatch(
        query: String,
        cleanTitle: String,
        cleanArtist: String,
        durationSec: Int?,
        requireDurationClose: Boolean,
    ): LrcLibTrackDto? {
        return try {
            val response = httpClient.get("$LRCLIB_BASE_URL/search") {
                header("User-Agent", USER_AGENT)
                parameter("q", query)
            }
            if (!response.status.isSuccess()) return null
            val items = json.decodeFromString<List<LrcLibTrackDto>>(response.bodyAsText())
                .filter { it.hasUsableLyrics() }
            if (items.isEmpty()) return null

            val normalizedTargetTitle = cleanTitle.lowercase().trim()
            val normalizedTargetArtist = cleanArtist.lowercase().trim()

            val scored = items.mapNotNull { item ->
                val itemTitle = item.trackName.orEmpty().lowercase().trim()
                val itemArtist = item.artistName.orEmpty().lowercase().trim()

                // Title must reasonably match
                val titleScore = when {
                    itemTitle == normalizedTargetTitle -> 50
                    itemTitle.contains(normalizedTargetTitle) || normalizedTargetTitle.contains(itemTitle) -> 25
                    else -> 0
                }
                if (titleScore == 0) return@mapNotNull null

                var artistScore = 0
                if (normalizedTargetArtist.isNotBlank() && itemArtist.isNotBlank()) {
                    artistScore = when {
                        itemArtist == normalizedTargetArtist -> 45
                        itemArtist.contains(normalizedTargetArtist) || normalizedTargetArtist.contains(itemArtist) -> 30
                        else -> -15
                    }
                }

                var durationScore = 0
                if (durationSec != null && item.duration != null) {
                    val diff = abs(durationSec - item.duration)
                    if (requireDurationClose && artistScore <= 0 && diff > 18.0) {
                        return@mapNotNull null
                    }
                    durationScore = when {
                        diff <= 3.0 -> 35
                        diff <= 10.0 -> 20
                        diff <= 20.0 -> 5
                        else -> -30
                    }
                } else if (requireDurationClose && artistScore <= 0) {
                    return@mapNotNull null
                }

                val syncBonus = if (!item.syncedLyrics.isNullOrBlank()) 20 else 0
                val totalScore = titleScore + artistScore + durationScore + syncBonus
                item to totalScore
            }

            scored.filter { it.second >= 45 }
                .maxByOrNull { it.second }
                ?.first
        } catch (_: Exception) {
            null
        }
    }

    private fun LrcLibTrackDto.hasUsableLyrics(): Boolean {
        return !instrumental && (!syncedLyrics.isNullOrBlank() || !plainLyrics.isNullOrBlank())
    }

    private fun LrcLibTrackDto.toLyricsResult(videoId: String): LyricsResult? {
        val synced = syncedLyrics?.takeIf { it.isNotBlank() }
        val rawText = synced ?: plainLyrics.orEmpty()
        val preferJapanese = rawText.any { it in '\u3040'..'\u30FF' }

        val lines = if (synced != null) {
            parseSyncedLrc(synced, preferJapanese)
        } else {
            parsePlainLyrics(plainLyrics.orEmpty(), preferJapanese)
        }

        if (lines.isEmpty()) return null

        val hasNonLatin = lines.any { !it.romanized.isNullOrBlank() }
        return LyricsResult(
            videoId = videoId,
            lines = lines,
            isSynced = synced != null && lines.any { it.timeMs != null },
            hasNonLatin = hasNonLatin,
            source = "LRCLIB",
        )
    }

    private fun parseSyncedLrc(lrc: String, preferJapanese: Boolean): List<LyricsLine> {
        val timestampRegex = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
        val rawEntries = mutableListOf<Pair<Long, String>>()

        for (rawLine in lrc.lines()) {
            val matches = timestampRegex.findAll(rawLine).toList()
            if (matches.isEmpty()) continue
            val text = rawLine.replace(timestampRegex, "").trim()
            if (text.isBlank()) continue

            for (m in matches) {
                val min = m.groupValues[1].toLongOrNull() ?: continue
                val sec = m.groupValues[2].toLongOrNull() ?: continue
                val fracRaw = m.groupValues[3]
                val msPart = when (fracRaw.length) {
                    0 -> 0L
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    else -> (fracRaw.take(3).toLongOrNull() ?: 0L)
                }
                val timeMs = (min * 60_000L) + (sec * 1_000L) + msPart
                rawEntries.add(timeMs to text)
            }
        }

        val sorted = rawEntries.sortedBy { it.first }
        val romanizedLines = Romanizer.romanizeBatch(sorted.map { it.second }, preferJapanese = preferJapanese)
        return sorted.mapIndexed { index, (timeMs, text) ->
            LyricsLine(
                timeMs = timeMs,
                text = text,
                romanized = romanizedLines.getOrNull(index),
            )
        }
    }

    private fun parsePlainLyrics(plain: String, preferJapanese: Boolean): List<LyricsLine> {
        val rawLines = plain.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val romanizedLines = Romanizer.romanizeBatch(rawLines, preferJapanese = preferJapanese)
        return rawLines.mapIndexed { index, line ->
            LyricsLine(
                timeMs = null,
                text = line,
                romanized = romanizedLines.getOrNull(index),
            )
        }
    }

    /**
     * Strips YouTube video/cover noise (e.g. "(Cover by X)", "[Official Video]", "(Acoustic)")
     * so LRCLIB can match the original song lyrics even for covers.
     */
    internal fun sanitizeTrackQuery(rawTitle: String, rawArtist: String): Pair<String, String> {
        var title = rawTitle.trim()
        var artist = rawArtist
            .replace(Regex("""\s*-\s*Topic$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\bVEVO$""", RegexOption.IGNORE_CASE), "")
            .trim()

        // Remove common YouTube suffixes in brackets/parentheses
        val noiseBracketRegex = Regex(
            """[\(\[]\s*(?:official\s*(?:music\s*)?(?:video|audio|mv|lyric\s*video)|lyric(?:s)?|audio|mv|hd|4k|hq|live(?:\s+at[^)\]]*)?|acoustic(?:\s+version)?|cover(?:\s+by[^)\]]*)?|sped\s*up|slowed(?:\s*\+\s*reverb)?|remix|instrumental|karaoke|ver\.?[^)\]]*)\s*[\)\]]""",
            RegexOption.IGNORE_CASE
        )
        title = title.replace(noiseBracketRegex, " ")

        // Remove trailing "| ..." or "feat. ..."
        title = title.replace(Regex("""\|.*$"""), " ")
        title = title.replace(Regex("""\b(?:feat\.?|ft\.?)\s+.*$""", RegexOption.IGNORE_CASE), " ")
        artist = artist.replace(Regex("""\b(?:feat\.?|ft\.?)\s+.*$""", RegexOption.IGNORE_CASE), " ")

        // If title contains "Artist - Song", split if artist is blank or looks like a cover channel
        if (title.contains(" - ")) {
            val parts = title.split(" - ", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                val left = parts[0].trim()
                val right = parts[1].trim()
                if (artist.isBlank() || (!left.equals(artist, ignoreCase = true) && !right.equals(artist, ignoreCase = true))) {
                    artist = left
                    title = right
                } else if (left.equals(artist, ignoreCase = true)) {
                    title = right
                }
            }
        }

        title = title
            .replace(Regex("""\s*cover\s+by\s+.*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '-', '|', '"')

        artist = artist
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '-', '|', '"')

        return title to artist
    }

    companion object {
        private const val LRCLIB_BASE_URL = "https://lrclib.net/api"
        private const val USER_AGENT = "DengeMusicApp/2.3.1 (https://github.com/masrigaa/Denge-MusicApp)"
    }
}

