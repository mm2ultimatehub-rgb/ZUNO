/*
 * ZUNO (2026)
 * Based on the GPL-3.0 licensed ArchiveTune project.
 * Keep the original upstream attribution and license notices intact.
 */

package moe.rukamori.archivetune.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.PathMeasure
import android.graphics.Typeface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.LocalAnimationsDisabled
import moe.rukamori.archivetune.lyrics.LyricsEntry
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

/**
 * Album-art mask sequence: sun -> circle -> square -> star.
 * The paused state is the square (progress = 2f).
 */
internal data class MorphingCoverShape(
    private val progress: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val safeProgress = if (progress >= 4f) 0f else progress.coerceAtLeast(0f)
        val current = floor(safeProgress).toInt().coerceIn(0, 3)
        val next = (current + 1) % 4
        val rawBlend = safeProgress - floor(safeProgress)
        val blend = rawBlend * rawBlend * (3f - 2f * rawBlend)
        val radius = minOf(size.width, size.height) * 0.47f
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val samples = 144
        val path = Path()

        for (index in 0 until samples) {
            val angle = (index.toFloat() / samples) * (2f * PI.toFloat())
            val from = shapeRadius(current, angle)
            val to = shapeRadius(next, angle)
            val distance = (from + (to - from) * blend) * radius
            val point = Offset(
                x = center.x + cos(angle) * distance,
                y = center.y + sin(angle) * distance,
            )
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        return Outline.Generic(path)
    }

    private fun shapeRadius(shape: Int, angle: Float): Float {
        val normalized = when (shape) {
            // A very soft sun edge instead of deep flower-like scallops.
            0 -> 1f + 0.035f * cos(8f * angle)
            1 -> 1f
            // Soften the square corners so the cover never looks jagged.
            2 -> 1f + (polygonRadius(4, angle, PI.toFloat() / 4f) - 1f) * 0.58f
            // Keep a hint of the star silhouette without sharp-looking points.
            else -> 0.94f + 0.06f * cos(5f * angle)
        }
        return normalized * 0.94f
    }

    private fun polygonRadius(sides: Int, angle: Float, offset: Float): Float {
        val segment = (2f * PI.toFloat()) / sides
        val shifted = angle + PI.toFloat() / 2f + offset
        val wrapped = ((shifted % segment) + segment) % segment
        val phi = wrapped - segment / 2f
        return cos(PI.toFloat() / sides) / cos(phi).coerceAtLeast(0.001f)
    }
}

@Composable
internal fun ZunoLyricsPreview(
    entries: List<LyricsEntry>,
    activeIndex: Int,
    primaryColor: Color,
    mutedColor: Color,
    emptyLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val previousSize = with(density) { 10.5.sp.toPx() }
    val currentSize = with(density) { 16.sp.toPx() }

    AnimatedContent(
        targetState = activeIndex,
        transitionSpec = {
            val movingForward = targetState >= initialState
            val enterSpec =
                if (animationsDisabled) {
                    snap<androidx.compose.ui.unit.IntOffset>()
                } else {
                    tween<androidx.compose.ui.unit.IntOffset>(420)
                }
            val exitSpec =
                if (animationsDisabled) {
                    snap<androidx.compose.ui.unit.IntOffset>()
                } else {
                    tween<androidx.compose.ui.unit.IntOffset>(340)
                }
            val fadeEnterSpec = if (animationsDisabled) snap<Float>() else tween<Float>(420)
            val fadeExitSpec = if (animationsDisabled) snap<Float>() else tween<Float>(280)
            (fadeIn(animationSpec = fadeEnterSpec) +
                slideInVertically(
                    animationSpec = enterSpec,
                    initialOffsetY = { height ->
                        if (movingForward) height / 3 else -height / 3
                    },
                )) togetherWith
                (fadeOut(animationSpec = fadeExitSpec) +
                    slideOutVertically(
                        animationSpec = exitSpec,
                        targetOffsetY = { height ->
                            if (movingForward) -height / 4 else height / 4
                        },
                    ))
        },
        label = "zunoLyricsRollingPreview",
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) { displayedIndex ->
        val previous = entries.getOrNull(displayedIndex - 1)?.text.orEmpty().ifBlank { "• • •" }
        val current = entries.getOrNull(displayedIndex)?.text.orEmpty().ifBlank { emptyLabel }
        val next = entries.getOrNull(displayedIndex + 1)?.text.orEmpty().ifBlank { " " }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { composeCanvas ->
                val canvas = composeCanvas.nativeCanvas
                val scaleX = size.width / 390f
                val scaleY = size.height / 112f

                fun drawLine(
                    text: String,
                    color: Color,
                    textSize: Float,
                    weight: Int,
                    startX: Float,
                    startY: Float,
                    controlX: Float,
                    controlY: Float,
                    endX: Float,
                    endY: Float,
                    tracking: Float,
                ) {
                    if (text.isBlank()) return
                    val path = AndroidPath().apply {
                        moveTo(startX * scaleX, startY * scaleY)
                        quadTo(controlX * scaleX, controlY * scaleY, endX * scaleX, endY * scaleY)
                    }
                    val pathLength = PathMeasure(path, false).length
                    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        this.color = color.toArgb()
                        this.textSize = textSize
                        typeface =
                            if (weight >= 700) {
                                Typeface.create("sans-serif", Typeface.BOLD)
                            } else {
                                Typeface.create("sans-serif-medium", Typeface.NORMAL)
                            }
                        textAlign = AndroidPaint.Align.CENTER
                        textScaleX = tracking
                        val measured = measureText(text)
                        if (measured > pathLength * 0.94f && measured > 0f) {
                            textScaleX *= (pathLength * 0.94f / measured)
                        }
                        if (weight >= 700) {
                            setShadowLayer(
                                textSize * 0.24f,
                                0f,
                                0f,
                                color.copy(alpha = 0.34f).toArgb(),
                            )
                        }
                    }
                    canvas.drawTextOnPath(text, path, pathLength / 2f, 0f, paint)
                }

                drawLine(
                    previous,
                    mutedColor.copy(alpha = 0.42f),
                    previousSize,
                    500,
                    24f, 34f, 195f, 20f, 366f, 34f,
                    1.02f,
                )
                drawLine(
                    current,
                    primaryColor,
                    currentSize,
                    700,
                    16f, 66f, 195f, 51f, 374f, 66f,
                    1.025f,
                )
                drawLine(
                    next,
                    mutedColor.copy(alpha = 0.44f),
                    previousSize,
                    500,
                    24f, 98f, 195f, 84f, 366f, 98f,
                    1.02f,
                )
            }
        }
    }
}

@Composable
internal fun ZunoWaveSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    enabled: Boolean,
    isPlaying: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val latestEnabled by rememberUpdatedState(enabled)
    val wavePhase = remember { Animatable(0f) }
    val safeValue = value.coerceIn(0f, 1f)

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            wavePhase.snapTo(0f)
            while (true) {
                wavePhase.animateTo(
                    targetValue = 2f * PI.toFloat(),
                    animationSpec = tween(durationMillis = 2_600, easing = LinearEasing),
                )
                wavePhase.snapTo(0f)
            }
        } else {
            wavePhase.snapTo(0f)
        }
    }

    fun edgePaddingFor(width: Float): Float = width * (24f / 390f)

    fun fractionAt(x: Float, width: Float): Float {
        val edgePadding = edgePaddingFor(width)
        return ((x - edgePadding) / (width - edgePadding * 2f).coerceAtLeast(1f)).coerceIn(0f, 1f)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    latestOnValueChange(fractionAt(offset.x, size.width.toFloat()))
                    latestOnValueChangeFinished()
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { offset ->
                        latestOnValueChange(fractionAt(offset.x, size.width.toFloat()))
                    },
                    onDragEnd = { latestOnValueChangeFinished() },
                    onDragCancel = { latestOnValueChangeFinished() },
                ) { change, _ ->
                    change.consume()
                    latestOnValueChange(fractionAt(change.position.x, size.width.toFloat()))
                }
            }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(safeValue, 0f..1f)
                if (latestEnabled) {
                    setProgress { requested ->
                        latestOnValueChange(requested.coerceIn(0f, 1f))
                        latestOnValueChangeFinished()
                        true
                    }
                }
            },
    ) {
        val width = size.width
        val height = size.height
        val edgePadding = edgePaddingFor(width)
        val amplitude = if (isPlaying) 3.2.dp.toPx() else 1.25.dp.toPx()
        val phase = if (isPlaying) wavePhase.value else 0f

        fun wavePoint(u: Float): Offset {
            val t = u.coerceIn(0f, 1f)
            val x = edgePadding + (width - edgePadding * 2f) * t
            // Keep the seek line level; only a gentle, low-frequency ripple moves with the music.
            val envelope = sin(PI.toFloat() * t).coerceAtLeast(0f).pow(0.82f)
            val primaryWave = sin(t * PI.toFloat() * 10f - phase)
            val secondaryWave = sin(t * PI.toFloat() * 5f + phase * 0.42f) * 0.20f
            val y = height * 0.52f + (primaryWave + secondaryWave) * amplitude * envelope
            return Offset(x, y)
        }

        fun buildPath(endFraction: Float): Path {
            val end = endFraction.coerceIn(0f, 1f)
            val count = (144 * end).toInt().coerceAtLeast(1)
            return Path().apply {
                for (index in 0..count) {
                    val point = wavePoint(end * index.toFloat() / count)
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }
        }

        drawPath(
            path = buildPath(1f),
            color = inactiveColor.copy(alpha = 0.22f),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
        )
        if (safeValue > 0f) {
            drawPath(
                path = buildPath(safeValue),
                brush = Brush.linearGradient(
                    colors = listOf(activeColor.copy(alpha = 0.86f), Color.White),
                    start = Offset(edgePadding, height * (63f / 86f)),
                    end = Offset(width - edgePadding, height * (14f / 86f)),
                ),
                style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        val thumb = wavePoint(safeValue)
        drawCircle(
            color = activeColor.copy(alpha = 0.17f),
            radius = 12.dp.toPx(),
            center = thumb,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.42f),
            radius = 9.5.dp.toPx(),
            center = thumb,
            style = Stroke(width = 1.dp.toPx()),
        )
        drawCircle(
            color = Color.White,
            radius = 5.5.dp.toPx(),
            center = thumb,
        )
    }
}
