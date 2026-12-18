/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricsMatchScorerTest {
    @Test
    fun exactTitleArtistAlbumAndDurationReceiveStrongMatch() {
        val score = LyricsMatchScorer.score(
            requestedTitle = "Northern Lights",
            requestedArtists = "Aster, Mira",
            requestedAlbum = "Blue Hours",
            requestedDurationSeconds = 240,
            lyrics = """
                [ti:Northern Lights]
                [ar:Aster]
                [al:Blue Hours]
                [length:04:00]
                [00:00.00]First line
            """.trimIndent(),
        )

        assertTrue(score >= LyricsMatchScorer.STRONG_MATCH_SCORE)
    }

    @Test
    fun differentRecordingAndArtistArePenalized() {
        val matching = LyricsMatchScorer.score(
            requestedTitle = "Northern Lights",
            requestedArtists = "Aster",
            requestedAlbum = "Blue Hours",
            requestedDurationSeconds = 240,
            lyrics = "[ti:Northern Lights]\n[ar:Aster]\n[al:Blue Hours]\n[length:04:00]",
        )
        val mismatched = LyricsMatchScorer.score(
            requestedTitle = "Northern Lights",
            requestedArtists = "Aster",
            requestedAlbum = "Blue Hours",
            requestedDurationSeconds = 240,
            lyrics = "[ti:Northern Lights (Live)]\n[ar:Another Artist]\n[al:Live Session]\n[length:06:30]",
        )

        assertTrue(matching > mismatched)
        assertTrue(mismatched < 0)
    }

    @Test
    fun missingMetadataRemainsNeutral() {
        val score = LyricsMatchScorer.score(
            requestedTitle = "Northern Lights",
            requestedArtists = "Aster",
            requestedAlbum = null,
            requestedDurationSeconds = 240,
            lyrics = "[00:00.00]First line\n[00:05.00]Second line",
        )

        assertEquals(0, score)
    }

    @Test
    fun absentRequestedFieldsDoNotCountAsMismatches() {
        val score = LyricsMatchScorer.score(
            requestedTitle = "Northern Lights",
            requestedArtists = "",
            requestedAlbum = null,
            requestedDurationSeconds = 0,
            lyrics = """
                [ti:Northern Lights]
                [ar:Aster]
                [al:Blue Hours]
                [length:04:00]
            """.trimIndent(),
        )

        assertEquals(9, score)
    }

    @Test
    fun diacriticsAndPresentationSuffixDoNotBreakMatching() {
        val score = LyricsMatchScorer.score(
            requestedTitle = "Cafe del Mar",
            requestedArtists = "Música",
            requestedAlbum = null,
            requestedDurationSeconds = 180,
            lyrics = "[ti:Café del Mar (Official Audio)]\n[ar:Musica]",
        )

        assertTrue(score >= LyricsMatchScorer.STRONG_MATCH_SCORE - 2)
    }
}
