/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.lyrics

import java.text.Normalizer
import java.util.Locale

/**
 * Conservative metadata match scoring for provider lyrics.
 *
 * Only explicit LRC metadata is scored. Providers that return no track metadata are
 * left neutral instead of being guessed or rejected. A strong title + artist match
 * can outrank a higher-sync result belonging to a different recording.
 */
internal object LyricsMatchScorer {
    const val STRONG_MATCH_SCORE = 12

    private val metadataRegex = Regex("""\[(ti|ar|al|length)\s*:\s*([^\]]*)\]""", RegexOption.IGNORE_CASE)
    private val whitespaceRegex = Regex("""\s+""")
    private val nonWordRegex = Regex("""[^\p{L}\p{N}]+""")
    private val combiningMarksRegex = Regex("""\p{Mn}+""")
    private val artistSeparatorRegex = Regex("""(?i)\s*(?:,|;|&|\bfeat\.?\b|\bft\.?\b)\s*""")
    private val presentationSuffixRegex = Regex(
        """(?i)\s*[\[(](?:official\s+)?(?:audio|video|lyrics|visualizer)[^\])]*[\])]\s*""",
    )
    private val versionMarkers = listOf(
        "live", "remix", "acoustic", "instrumental", "karaoke",
        "sped up", "slowed", "nightcore", "demo", "radio edit", "extended", "reverb",
    )

    fun score(
        requestedTitle: String,
        requestedArtists: String,
        requestedAlbum: String?,
        requestedDurationSeconds: Int,
        lyrics: String,
    ): Int {
        val tags = metadataRegex.findAll(lyrics).associate { match ->
            match.groupValues[1].lowercase(Locale.ROOT) to match.groupValues[2].trim()
        }
        if (tags.isEmpty()) return 0

        var score = 0
        tags["ti"]?.takeIf { it.isNotBlank() && requestedTitle.isNotBlank() }?.let { candidateTitle ->
            score += titleScore(requestedTitle, candidateTitle)
            if (versionMarkers(requestedTitle) != versionMarkers(candidateTitle)) score -= 5
        }
        tags["ar"]?.takeIf { it.isNotBlank() && requestedArtists.isNotBlank() }?.let { candidateArtists ->
            score += if (artistsMatch(requestedArtists, candidateArtists)) 5 else -6
        }
        requestedAlbum?.takeIf(String::isNotBlank)?.let { expectedAlbum ->
            tags["al"]?.takeIf(String::isNotBlank)?.let { candidateAlbum ->
                score += if (normalize(expectedAlbum) == normalize(candidateAlbum)) 2 else -2
            }
        }
        tags["length"]?.let(::parseDurationSeconds)?.let { candidateDuration ->
            if (requestedDurationSeconds > 0) {
                val difference = kotlin.math.abs(candidateDuration - requestedDurationSeconds)
                val closeEnough = maxOf(6, (requestedDurationSeconds * 0.05).toInt())
                val clearlyDifferent = maxOf(20, (requestedDurationSeconds * 0.20).toInt())
                score += when {
                    difference <= closeEnough -> 2
                    difference >= clearlyDifferent -> -3
                    else -> 0
                }
            }
        }
        return score
    }

    private fun titleScore(requested: String, candidate: String): Int {
        val expected = normalize(requested.replace(presentationSuffixRegex, " "))
        val actual = normalize(candidate.replace(presentationSuffixRegex, " "))
        if (expected.isEmpty() || actual.isEmpty()) return 0
        if (expected == actual) return 9

        val expectedTokens = expected.split(' ').toSet()
        val actualTokens = actual.split(' ').toSet()
        val overlap = expectedTokens.intersect(actualTokens).size.toDouble()
        val union = expectedTokens.union(actualTokens).size.toDouble()
        return if (union > 0 && overlap / union >= 0.8) 3 else -8
    }

    private fun artistsMatch(requested: String, candidate: String): Boolean {
        val requestedArtists = requested.split(artistSeparatorRegex).map(::normalize).filter(String::isNotBlank)
        val candidateArtists = candidate.split(artistSeparatorRegex).map(::normalize).filter(String::isNotBlank)
        if (requestedArtists.isEmpty() || candidateArtists.isEmpty()) return false
        return requestedArtists.any { expected ->
            candidateArtists.any { actual ->
                expected == actual ||
                    (minOf(expected.length, actual.length) >= 4 &&
                        (expected.contains(actual) || actual.contains(expected)))
            }
        }
    }

    private fun versionMarkers(title: String): Set<String> {
        val normalized = normalize(title)
        return versionMarkers.filterTo(mutableSetOf()) { marker ->
            Regex("""(?:^| )${Regex.escape(marker)}(?:$| )""").containsMatchIn(normalized)
        }
    }

    private fun parseDurationSeconds(value: String): Int? {
        val trimmed = value.trim()
        val parts = trimmed.split(':')
        return when (parts.size) {
            2 -> {
                val minutes = parts[0].toIntOrNull() ?: return null
                val seconds = parts[1].substringBefore('.').toIntOrNull() ?: return null
                if (minutes < 0 || seconds !in 0..59) null else minutes * 60 + seconds
            }
            3 -> {
                val hours = parts[0].toIntOrNull() ?: return null
                val minutes = parts[1].toIntOrNull() ?: return null
                val seconds = parts[2].substringBefore('.').toIntOrNull() ?: return null
                if (hours < 0 || minutes !in 0..59 || seconds !in 0..59) null
                else hours * 3600 + minutes * 60 + seconds
            }
            else -> trimmed.toIntOrNull()?.takeIf { it > 0 }
        }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(combiningMarksRegex, "")
            .replace(nonWordRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()
}
