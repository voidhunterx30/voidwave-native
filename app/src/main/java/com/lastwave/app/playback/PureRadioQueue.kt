package com.lastwave.app.playback

import com.lastwave.app.data.generate.normalizeTrackText
import com.lastwave.app.playback.resolve.playbackIdentity

/**
 * Pure, unit-testable helpers for maintaining a strict YouTube Music radio queue.
 *
 * Enforces the invariant:
 * The queue after the playing song must equal the exact concatenation of YTM responses
 * in order, minus duplicates, recent history and explicit recommendation exclusions.
 * No foreign songs, no local re-ranking, no text searches, and no Last.fm mixing.
 */
object PureRadioQueue {

    /**
     * Normalized song key for deduplicating audio/video counterparts of the same track.
     */
    fun normalizedSongKey(title: String, artist: String): String {
        val cleanTitle = title.normalizeTrackText().lowercase()
        val cleanArtist = artist.normalizeTrackText().lowercase()
        return "$cleanTitle|$cleanArtist"
    }

    // YouTube radio answers with the seed again under a different upload:
    // "Song", "Song (Official Video)", "Song - Lyric Video", and an artist
    // string that appends the whole credit list ("A, B, C"). Exact matching
    // missed every one of those, so the first "next" track was the song that
    // had just finished. These helpers compare the parts that identify a song
    // while ignoring marketing qualifiers and extra credits.
    private val titleQualifiers = listOf(
        "official", "video", "audio", "lyric", "visualizer", "visualiser",
        "remaster", "full song", "full video", "from", "feat", "ft.", "hd", "4k", "8k",
    )
    private val bracketedQualifier = Regex("\\(([^)]*)\\)|\\[([^\\]]*)\\]")
    private val nonWord = Regex("[^\\p{L}\\p{N}]+")

    /** Title without qualifier brackets or a "- Official Video"-style suffix. */
    fun coreTitle(raw: String): String {
        var title = raw.normalizeTrackText().lowercase()
        title = bracketedQualifier.replace(title) { match ->
            val inner = match.groupValues[1].ifBlank { match.groupValues[2] }.lowercase()
            if (titleQualifiers.any { inner.contains(it) }) " " else match.value
        }
        val dash = title.lastIndexOf(" - ")
        if (dash > 0 && titleQualifiers.any { title.substring(dash + 3).contains(it) }) {
            title = title.substring(0, dash)
        }
        return title.replace(nonWord, " ").normalizeTrackText()
    }

    private fun artistTokens(raw: String): Set<String> =
        raw.normalizeTrackText().lowercase()
            .replace(Regex("\\s+(&|x)\\s+"), ",")
            .split(',')
            .map { it.substringBefore(" feat").substringBefore(" ft.").trim() }
            .map { it.removeSuffix(" - topic").trim() }
            .filterTo(mutableSetOf()) { it.isNotBlank() && it != "various artists" }

    /**
     * True when two tracks are the same recording for radio purposes: the core
     * titles match and at least one credited artist is shared. Used to keep the
     * seed out of its own recommendations.
     */
    fun isSameSong(titleA: String, artistA: String, titleB: String, artistB: String): Boolean {
        val coreA = coreTitle(titleA)
        if (coreA.isBlank() || coreA != coreTitle(titleB)) return false
        val artistsA = artistTokens(artistA)
        val artistsB = artistTokens(artistB)
        return artistsA.isEmpty() || artistsB.isEmpty() || artistsA.any(artistsB::contains)
    }

    fun isSameSong(a: PlayableTrack, b: PlayableTrack): Boolean =
        isSameSong(a.title, a.artist, b.title, b.artist)

    /**
     * Stable queue key for identity and playback cache.
     */
    fun queueKey(track: PlayableTrack): String =
        track.playbackIdentity()?.cacheKey ?: when {
            !track.playbackUrl.isNullOrBlank() -> "local:${track.playbackUrl}"
            !track.videoId.isNullOrBlank() -> track.videoId
            else -> "query:${track.artist.lowercase()}|${track.title.lowercase()}"
        }

    /**
     * Filters an incoming batch of YTM tracks in exact YTM order, removing only:
     * - The current seed track itself (by videoId or normalized song key)
     * - Tracks already present in the active queue (by videoId, queueKey, or normalized song key)
     * - Tracks played recently (last ~50) (by videoId, queueKey, or normalized song key)
     * - Songs explicitly excluded from recommendations
     * - Duplicates within the incoming batch itself
     */
    fun filterStrictYtmRadioBatch(
        incomingTracks: List<PlayableTrack>,
        existingVideoIds: Set<String>,
        existingKeys: Set<String>,
        existingSongKeys: Set<String> = emptySet(),
        recentVideoIds: Set<String> = emptySet(),
        recentKeys: Set<String> = emptySet(),
        recentSongKeys: Set<String> = emptySet(),
        seedVideoId: String? = null,
        seedSongKey: String? = null,
        excludedSongKeys: Set<String> = emptySet(),
    ): List<PlayableTrack> {
        val seenVideoIdsInBatch = mutableSetOf<String>()
        val seenKeysInBatch = mutableSetOf<String>()
        val seenSongKeysInBatch = mutableSetOf<String>()
        val seedTitle = seedSongKey?.substringBefore('|')
        val seedArtist = seedSongKey?.substringAfter('|', "") ?: ""
        // Queue songs come back from radio under different uploads just like
        // the seed does. Compare variants against every queued song, not only
        // the seed, or a previously played track reappears a few songs later.
        val existingSongs = existingSongKeys.mapNotNull { key ->
            val separator = key.indexOf('|')
            if (separator <= 0) null
            else key.substring(0, separator) to key.substring(separator + 1)
        }

        return incomingTracks.filter { track ->
            val vid = track.videoId?.takeIf(String::isNotBlank) ?: return@filter false
            if (vid == seedVideoId) return@filter false

            val key = queueKey(track)
            val songKey = normalizedSongKey(track.title, track.artist)
            if (songKey in excludedSongKeys || songKey == seedSongKey) return@filter false
            if (seedTitle != null && isSameSong(track.title, track.artist, seedTitle, seedArtist)) return@filter false
            if (existingSongs.any { (title, artist) -> isSameSong(track.title, track.artist, title, artist) }) return@filter false

            val isDuplicate = vid in existingVideoIds ||
                vid in recentVideoIds ||
                key in existingKeys ||
                key in recentKeys ||
                songKey in existingSongKeys ||
                songKey in recentSongKeys ||
                !seenVideoIdsInBatch.add(vid) ||
                !seenKeysInBatch.add(key) ||
                !seenSongKeysInBatch.add(songKey)

            !isDuplicate
        }
    }

    /**
     * Validates the queue invariant:
     * The upcoming queue's video IDs must strictly match the ordered deduplicated items
     * from all concatenated YTM responses.
     */
    fun verifyQueueInvariant(
        upcomingQueue: List<PlayableTrack>,
        ytmResponsesInOrder: List<PlayableTrack>,
        excludedVideoIds: Set<String>,
    ): Boolean {
        val seen = excludedVideoIds.toMutableSet()
        val expected = mutableListOf<String>()

        for (track in ytmResponsesInOrder) {
            val vid = track.videoId?.takeIf(String::isNotBlank) ?: continue
            if (seen.add(vid)) {
                expected.add(vid)
            }
        }

        val actual = upcomingQueue.mapNotNull { it.videoId?.takeIf(String::isNotBlank) }
        return actual == expected
    }
}
