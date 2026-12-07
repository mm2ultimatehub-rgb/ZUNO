/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdaterVersionComparisonTest {
    @Test
    fun installedVersionNewerThanPublishedRelease_isReportedSeparately() {
        assertTrue(Updater.isCurrentVersionNewerThanLatest("16.0.21", "16.0.20"))
    }

    @Test
    fun sameVersion_isNotReportedAsNewerBuild() {
        assertFalse(Updater.isCurrentVersionNewerThanLatest("16.0.21", "16.0.21"))
    }

    @Test
    fun newerPublishedRelease_isNotReportedAsNewerBuild() {
        assertFalse(Updater.isCurrentVersionNewerThanLatest("16.0.20", "16.0.21"))
    }

    @Test
    fun comparisonUsesSemanticVersionNumbers_notLexicographicText() {
        assertTrue(Updater.isCurrentVersionNewerThanLatest("16.0.21", "16.0.9"))
        assertFalse(Updater.isCurrentVersionNewerThanLatest("16.0.9", "16.0.21"))
    }

    @Test
    fun stableBuildIsNewerThanItsPrerelease() {
        assertTrue(Updater.isCurrentVersionNewerThanLatest("16.0.21", "16.0.21-rc.1"))
    }

    @Test
    fun invalidVersionStringsDoNotProduceANewerBuildState() {
        assertFalse(Updater.isCurrentVersionNewerThanLatest("dev-build", "16.0.20"))
        assertFalse(Updater.isCurrentVersionNewerThanLatest("16.0.21", "unknown"))
    }
}
