/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - GPL-3.0 Section 4 & Section 5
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

private const val ZunoPulseBands = 44
private const val ZunoContourSamples = 192

/**
 * Draws two fine, album-shaped contour trails around the cover.
 *
 * The contour follows the same sun -> circle -> square -> star morph as the
 * artwork mask. Playback FFT data gently moves the outer line; a restrained
 * animated fallback keeps it alive when audio capture permission is absent.
 * No RECORD_AUDIO permission prompt is requested by this component.
 */
@Composable
internal fun ZunoPulseVisualizer(
    audioSessionId: Int,
    isPlaying: Boolean,
    shapeProgress: Float,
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
                val effect = Visualizer(audioSessionId)
                visualizer = effect
                val range = Visualizer.getCaptureSizeRange()
                effect.captureSize = range.last().coerceAtLeast(range.first())
                effect.setDataCaptureListener(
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
                        ) {
                            if (fft == null || fft.size < 8) return
                            val binCount = fft.size / 2
                            val next =
                                List(ZunoPulseBands) { band ->
                                    val startBin =
                                        maxOf(
                                            1,
                                            ((binCount - 2).coerceAtLeast(1) * (band.toDouble() / ZunoPulseBands)).toInt(),
                                        )
                                    val endBin =
                                        maxOf(
                                            startBin + 1,
                                            ((binCount - 1) * ((band + 1.0) / ZunoPulseBands)).toInt(),
                                        ).coerceAtMost(binCount - 1)
                                    var peak = 0f
                                    for (bin in startBin until endBin) {
                                        val real = fft[bin * 2].toInt()
                                        val imaginary = fft[bin * 2 + 1].toInt()
                                        val magnitude = sqrt((real * real + imaginary * imaginary).toFloat())
                                        peak = maxOf(peak, magnitude)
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
                effect.enabled = true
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
            animation = tween(durationMillis = 2_300, easing = LinearEasing),
        ),
        label = "zunoPulsePhase",
    )

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val safeProgress = if (shapeProgress >= 4f) 0f else shapeProgress.coerceAtLeast(0f)
        val fromShape = floor(safeProgress).toInt().coerceIn(0, 3)
        val toShape = (fromShape + 1) % 4
        val rawBlend = safeProgress - floor(safeProgress)
        val blend = rawBlend * rawBlend * (3f - 2f * rawBlend)

        fun polygonRadius(sides: Int, angle: Float, offset: Float): Float {
            val segment = (2f * PI.toFloat()) / sides
            val shifted = angle + PI.toFloat() / 2f + offset
            val wrapped = ((shifted % segment) + segment) % segment
            val phi = wrapped - segment / 2f
            return cos(PI.toFloat() / sides) / cos(phi).coerceAtLeast(0.001f)
        }

        fun shapeRadius(shape: Int, angle: Float): Float {
            val raw = when (shape) {
                0 -> 1f + 0.035f * cos(8f * angle)
                1 -> 1f
                2 -> 1f + (polygonRadius(4, angle, PI.toFloat() / 4f) - 1f) * 0.58f
                else -> 0.94f + 0.06f * cos(5f * angle)
            }
            return raw * 0.94f
        }

        fun morphRadius(angle: Float): Float {
            val before = shapeRadius(fromShape, angle)
            val after = shapeRadius(toShape, angle)
            return before + (after - before) * blend
        }

        fun makeContour(outer: Boolean): Path {
            val path = Path()
            for (index in 0..ZunoContourSamples) {
                val angle = (index.toFloat() / ZunoContourSamples) * (2f * PI.toFloat())
                val bandIndex = ((index % ZunoContourSamples).toFloat() / ZunoContourSamples * ZunoPulseBands)
                    .toInt().coerceIn(0, ZunoPulseBands - 1)
                val captured = capturedLevels.getOrNull(bandIndex)
                val fallback = 0.22f + (sin(phase * 1.15f + bandIndex * 0.47f) + 1f) * 0.16f
                val level = (captured ?: fallback).coerceIn(0f, 1f)
                val audioMotion =
                    if (isPlaying && outer) {
                        (level * 0.008f + sin(angle * 7f + phase * 1.7f) * 0.0015f)
                    } else {
                        0f
                    }
                val radius = diameter * (0.394f * morphRadius(angle) + audioMotion)
                val point = Offset(
                    center.x + cos(angle) * radius,
                    center.y + sin(angle) * radius,
                )
                if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            path.close()
            return path
        }

        val outerContour = makeContour(outer = true)
        val innerContour = makeContour(outer = false)
        val stroke = (diameter * 0.0042f).coerceAtLeast(1.dp.toPx())

        drawPath(
            path = outerContour,
            color = color.copy(alpha = if (isPlaying) 0.12f else 0.06f),
            style = Stroke(width = stroke * 3.2f, cap = StrokeCap.Round),
        )
        drawPath(
            path = outerContour,
            color = color.copy(alpha = if (isPlaying) 0.84f else 0.38f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawPath(
            path = innerContour,
            color = Color.White.copy(alpha = if (isPlaying) 0.54f else 0.30f),
            style = Stroke(width = stroke * 0.72f, cap = StrokeCap.Round),
        )
    }
}
