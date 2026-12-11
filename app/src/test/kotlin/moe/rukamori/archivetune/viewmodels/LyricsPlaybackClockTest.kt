/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.viewmodels

import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsPlaybackClockTest {
    @Test
    fun interpolatesBetweenPlayerSamples() {
        val clock = LyricsPlaybackClock()
        val firstSample = 1_000_000_000L

        assertEquals(1_000L, clock.update(1_000L, firstSample, 1f, true, 8_000L))
        assertEquals(1_250L, clock.update(1_000L, firstSample + 250_000_000L, 1f, true, 8_000L))
        assertEquals(1_500L, clock.update(1_000L, firstSample + 500_000_000L, 1f, true, 8_000L))
    }

    @Test
    fun pausesAndResumesFromTheActualPlayerPosition() {
        val clock = LyricsPlaybackClock()
        val firstSample = 2_000_000_000L

        clock.update(1_000L, firstSample, 1f, true, 8_000L)
        assertEquals(1_250L, clock.update(1_250L, firstSample + 250_000_000L, 1f, false, 8_000L))
        assertEquals(1_250L, clock.update(1_250L, firstSample + 500_000_000L, 1f, true, 8_000L))
        assertEquals(1_500L, clock.update(1_250L, firstSample + 750_000_000L, 1f, true, 8_000L))
    }

    @Test
    fun resetsAfterBackwardSeekAndAppliesPlaybackSpeed() {
        val clock = LyricsPlaybackClock()
        val firstSample = 3_000_000_000L

        clock.update(1_000L, firstSample, 1f, true, 8_000L)
        clock.update(1_000L, firstSample + 500_000_000L, 1f, true, 8_000L)
        assertEquals(200L, clock.update(200L, firstSample + 600_000_000L, 1f, true, 8_000L))
        assertEquals(200L, clock.update(200L, firstSample + 700_000_000L, 2f, true, 8_000L))
        assertEquals(400L, clock.update(200L, firstSample + 800_000_000L, 2f, true, 8_000L))
    }

    @Test
    fun neverMovesBeyondKnownTrackDuration() {
        val clock = LyricsPlaybackClock()
        val firstSample = 4_000_000_000L

        clock.update(950L, firstSample, 1f, true, 1_000L)
        assertEquals(1_000L, clock.update(950L, firstSample + 250_000_000L, 1f, true, 1_000L))
    }
}
