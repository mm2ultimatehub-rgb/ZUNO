/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.player

import android.Manifest
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

private const val ZunoPulseBars = 44

/**
 * Draws a subtle ring around the player artwork.
 *
 * Android's playback-session Visualizer is used only when RECORD_AUDIO is already granted.
 * No permission prompt is shown here; a light animated fallback keeps the player polished
 * on devices or routes where system audio capture is unavailable.
 */
@Composable
internal fun ZunoPulseVisualizer(
    audioSessionId: Int,
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var capturedLevels by remember(audioSessionId) { mutableStateOf(emptyList<Float>()) }

    DisposableEffect(audioSessionId, isPlaying) {
        capturedLevels = emptyList()
        if (!isPlaying ||
            audioSessionId <= 0 ||
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            onDispose { }
        } else {
            val mainHandler = Handler(Looper.getMainLooper())
            var disposed = false
            var visualizer: Visualizer? = null

            try {
                visualizer =
                    Visualizer(audioSessionId).apply {
                        val range = Visualizer.getCaptureSizeRange()
                        captureSize = range.last().coerceAtLeast(range.first())
                        setDataCaptureListener(
                            object : Visualizer.OnDataCaptureListener {
                                override fun onWaveFormDataCapture(
                                    visualizer: Visualizer?,
                                    waveform: ByteArray?,
                                    samplingRate: Int,
                                ) = Unit

                                override fun onFftDataCapture(
                                    visualizer: Visualizer?,
                                    fft: ByteArray?,
                                    samplingRate: Int,
                                    captureSize: Int,
                                ) {
                                    if (fft == null || fft.size < 8) return
                                    val binCount = fft.size / 2
                                    val next = List(ZunoPulseBars) { band ->
                                        val start = (1.0 * (binCount - 2).coerceAtLeast(1))
                                            .let { max(1, (it * (band.toDouble() / ZunoPulseBars)).toInt()) }
                                        val end = max(start + 1, (1.0 * (binCount - 1))
                                            .let { (it * ((band + 1.0) / ZunoPulseBars)).toInt() })
                                            .coerceAtMost(binCount - 1)
                                        var peak = 0f
                                        for (bin in start until end) {
                                            val real = fft[bin * 2].toInt()
                                            val imaginary = fft[bin * 2 + 1].toInt()
                                            val magnitude = sqrt((real * real + imaginary * imaginary).toFloat())
                                            peak = max(peak, magnitude)
                                        }
                                        (sqrt(peak / 180f) * 0.92f).coerceIn(0.025f, 1f)
                                    }
                                    mainHandler.post {
                                        if (!disposed) capturedLevels = next
                                    }
                                }
                            },
                            (Visualizer.getMaxCaptureRate() / 2).coerceAtLeast(1),
                            false,
                            true,
                        )
                        enabled = true
                    }
            } catch (_: SecurityException) {
                visualizer?.release()
                visualizer = null
            } catch (_: RuntimeException) {
                visualizer?.release()
                visualizer = null
            }

            onDispose {
                disposed = true
                mainHandler.removeCallbacksAndMessages(null)
                visualizer?.let { effect ->
                    runCatching { effect.enabled = false }
                    runCatching { effect.setDataCaptureListener(null, 0, false, false) }
                    runCatching { effect.release() }
                }
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "zunoPulseFallback")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_850, easing = LinearEasing),
        ),
        label = "zunoPulsePhase",
    )

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val baseRadius = diameter * 0.435f
        val strokeWidth = (diameter * 0.007f).coerceAtLeast(1f)
        for (index in 0 until ZunoPulseBars) {
            val wave = (sin(phase * 1.15f + index * 0.47f).toFloat() + 1f) * 0.5f
            val level =
                when {
                    !isPlaying -> 0.035f
                    capturedLevels.size == ZunoPulseBars -> capturedLevels[index]
                    else -> 0.07f + wave * 0.22f
                }
            val angle = (2.0 * PI * index / ZunoPulseBars) - PI / 2.0
            val directionX = cos(angle).toFloat()
            val directionY = sin(angle).toFloat()
            val start = androidx.compose.ui.geometry.Offset(
                center.x + directionX * baseRadius,
                center.y + directionY * baseRadius,
            )
            val endRadius = baseRadius + diameter * 0.09f * level
            val end = androidx.compose.ui.geometry.Offset(
                center.x + directionX * endRadius,
                center.y + directionY * endRadius,
            )
            drawLine(
                color = color.copy(alpha = if (isPlaying) 0.66f else 0.18f),
                start = start,
                end = end,
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}
