/*
 * ZUNO (2026)
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.playback.stream

import moe.rukamori.archivetune.morideobfuscator.youtubei.YoutubeiException
import moe.rukamori.archivetune.morideobfuscator.youtubei.YoutubeiFailureKind
import moe.rukamori.archivetune.utils.YTPlayerUtils
import moe.rukamori.archivetune.utils.potoken.BrokenWebViewException
import moe.rukamori.archivetune.utils.potoken.PoTokenException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PoTokenFallbackClassifierTest {
    @Test
    fun detectsDirectBotGuardTokenFailure() {
        assertTrue(PoTokenException("BotGuard redirect chain failed").containsPoTokenFailure())
    }

    @Test
    fun detectsWrappedYoutubeiPoTokenFailure() {
        val cause = YoutubeiException(
            kind = YoutubeiFailureKind.PO_TOKEN,
            message = "YouTube rejected playback token",
        )

        assertTrue(IllegalStateException("Playback resolution failed", cause).containsPoTokenFailure())
    }

    @Test
    fun detectsUnavailableBotGuardWebView() {
        assertTrue(BrokenWebViewException("WebView JavaScript engine is unavailable").containsPoTokenFailure())
    }

    @Test
    fun detectsClassifiedYoutubeBotDetectionEvenWhenTokenFailureWasBestEffort() {
        val failure = YTPlayerUtils.BotDetectionPlaybackException(
            videoId = "test-video",
            clients = setOf("MWEB"),
            cause = YoutubeiException(
                kind = YoutubeiFailureKind.LOGIN_REQUIRED,
                message = "Sign in to confirm you are not a bot",
            ),
        )

        assertTrue(failure.containsPoTokenFailure())
    }

    @Test
    fun ignoresUnrelatedNetworkFailure() {
        assertFalse(IOException("Connection reset").containsPoTokenFailure())
    }

    @Test
    fun ignoresUnrelatedYoutubeiFailure() {
        val failure = YoutubeiException(
            kind = YoutubeiFailureKind.NETWORK,
            message = "YouTube request failed",
        )

        assertFalse(failure.containsPoTokenFailure())
    }
}
