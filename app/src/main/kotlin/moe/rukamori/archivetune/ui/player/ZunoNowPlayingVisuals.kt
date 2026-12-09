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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp

private const val OrganicCoverSamples = 180
private val OrganicCoverTau = 2f * PI.toFloat()

/**
 * Seven animated silhouettes ported from the supplied ZUNO Now Playing.html.
 * The same smooth, mean-normalized radial profiles are interpolated while the
 * cover is playing; the mask remains attached to the album image and its rim.
 */
private object OrganicCoverProfiles {
    val profiles: List<FloatArray> by lazy {
        listOf(
            profile({ angle -> 1f + 0.1f * cos(10f * angle) }, 0f, 0.94f),
            profile({ angle -> polygonRadius(5, angle, 0f) }, 5.5f, 0.94f),
            profile(
                { angle ->
                    val a = 0.75f
                    val b = 1f
                    val power = 3.2f
                    val c = abs(cos(angle)) / a
                    val s = abs(sin(angle)) / b
                    (c.pow(power) + s.pow(power)).pow(-1f / power)
                },
                0f,
                0.90f,
            ),
            profile({ angle -> 1f + 0.14f * cos(8f * angle) }, 0f, 0.94f),
            profile({ angle -> polygonRadius(6, angle, 0f) }, 4.5f, 0.94f),
            profile({ angle -> polygonRadius(4, angle, PI.toFloat() / 4f) }, 5.5f, 0.94f),
            profile({ angle -> polygonRadius(3, angle, 0f) }, 7f, 0.90f),
        )
    }

    private fun profile(
        shape: (Float) -> Float,
        sigma: Float,
        mean: Float,
    ): FloatArray {
        val raw = FloatArray(OrganicCoverSamples) { index ->
            shape(index.toFloat() / OrganicCoverSamples * OrganicCoverTau)
        }
        val filtered =
            if (sigma < 0.1f) {
                raw
            } else {
                val radius = ceil(3f * sigma).toInt()
                val weights = FloatArray(radius * 2 + 1) { index ->
                    val distance = index - radius
                    exp(-(distance * distance) / (2f * sigma * sigma))
                }
                val totalWeight = weights.sum()
                FloatArray(OrganicCoverSamples) { index ->
                    var total = 0f
                    for (offset in -radius..radius) {
                        val sampleIndex = (index + offset + OrganicCoverSamples) % OrganicCoverSamples
                        total += raw[sampleIndex] * weights[offset + radius]
                    }
                    total / totalWeight
                }
            }
        val average = filtered.average().toFloat()
        val normalization = mean / average.coerceAtLeast(0.0001f)
        return FloatArray(OrganicCoverSamples) { filtered[it] * normalization }
    }

    private fun polygonRadius(sides: Int, angle: Float, offset: Float): Float {
        val segment = OrganicCoverTau / sides
        val shifted = angle + PI.toFloat() / 2f + offset
        val wrapped = ((shifted % segment) + segment) % segment
        val phi = wrapped - segment / 2f
        return cos(PI.toFloat() / sides) / cos(phi).coerceAtLeast(0.001f)
    }
}

internal data class MorphingCoverShape(
    private val progress: Float,
    private val rotation: Float = 0f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val profiles = OrganicCoverProfiles.profiles
        val safeProgress = if (progress >= profiles.size) 0f else progress.coerceAtLeast(0f)
        val fromIndex = floor(safeProgress).toInt().coerceIn(0, profiles.lastIndex)
        val toIndex = (fromIndex + 1) % profiles.size
        val rawBlend = (safeProgress - floor(safeProgress)).coerceIn(0f, 1f)
        // Same cubic easing curve used by the HTML canvas version.
        val delta = rawBlend - 1f
        val easedBlend = 1f + 2.1f * delta.pow(3f) + 1.1f * delta.pow(2f)
        val from = profiles[fromIndex]
        val to = profiles[toIndex]
        val radius = minOf(size.width, size.height) * 0.46f
        val centerX = size.width * 0.48f
        val centerY = size.height * 0.48f
        val path = Path()

        for (index in 0 until OrganicCoverSamples) {
            val angle = index.toFloat() / OrganicCoverSamples * OrganicCoverTau + rotation
            val distance = (from[index] + (to[index] - from[index]) * easedBlend) * radius
            val point = Offset(
                x = centerX + cos(angle) * distance,
                y = centerY + sin(angle) * distance,
            )
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        return Outline.Generic(path)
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
    val currentSize = with(density) { 14.5.sp.toPx() }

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
        if (entries.isEmpty()) {
            Text(
                text = emptyLabel,
                modifier = Modifier.fillMaxSize(),
                color = mutedColor.copy(alpha = 0.62f),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        } else {
            val previous = entries.getOrNull(displayedIndex - 1)?.text.orEmpty().ifBlank { "• • •" }
            val current = entries.getOrNull(displayedIndex)?.text.orEmpty()
            val next = entries.getOrNull(displayedIndex + 1)?.text.orEmpty()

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
                    centerOffset: Float,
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
                        // drawTextOnPath treats hOffset as the text start; explicitly
                        // calculate it so every line is centred on its SVG textPath anchor.
                        textAlign = AndroidPaint.Align.LEFT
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
                    val textWidth = paint.measureText(text)
                    val anchor = pathLength * centerOffset
                    val startOffset =
                        (anchor - textWidth / 2f)
                            .coerceIn(0f, (pathLength - textWidth).coerceAtLeast(0f))
                    canvas.drawTextOnPath(text, path, startOffset, 0f, paint)
                }

                drawLine(
                    previous,
                    mutedColor.copy(alpha = 0.48f),
                    previousSize,
                    500,
                    32f, 35f, 192f, 70f, 362f, 8f,
                    1.035f,
                    0.53f,
                )
                drawLine(
                    current,
                    primaryColor,
                    currentSize,
                    700,
                    18f, 68f, 190f, 106f, 370f, 33f,
                    1.045f,
                    0.54f,
                )
                drawLine(
                    next,
                    mutedColor.copy(alpha = 0.50f),
                    previousSize,
                    500,
                    38f, 96f, 198f, 128f, 366f, 62f,
                    1.035f,
                    0.55f,
                )
            }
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
                    animationSpec = tween(durationMillis = 2_244, easing = LinearEasing),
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
            .height(82.dp)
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
        val scaleX = width / 390f
        val scaleY = height / 86f
        val amplitude = if (isPlaying) 3.4f else 2f
        val phase = if (isPlaying) wavePhase.value else 0f

        fun basePoint(u: Float): Offset {
            val t = u.coerceIn(0f, 1f)
            val point =
                if (t <= 0.815f) {
                    val local = t / 0.815f
                    Offset(
                        x = 24f + local * 286f,
                        y = 63f - local * 21f - sin(local * PI.toFloat()) * 2f,
                    )
                } else {
                    val local = (t - 0.815f) / 0.185f
                    val inverse = 1f - local
                    Offset(
                        x = inverse * inverse * 310f + 2f * inverse * local * 342f + local * local * 366f,
                        y = inverse * inverse * 42f + 2f * inverse * local * 39f + local * local * 14f,
                    )
                }
            return Offset(point.x * scaleX, point.y * scaleY)
        }

        fun wavePoint(u: Float): Offset {
            val t = u.coerceIn(0f, 1f)
            val base = basePoint(t)
            val before = basePoint((t - 0.002f).coerceAtLeast(0f))
            val after = basePoint((t + 0.002f).coerceAtMost(1f))
            val dx = after.x - before.x
            val dy = after.y - before.y
            val length = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val normalX = -dy / length
            val normalY = dx / length
            val envelope = sin(PI.toFloat() * t).coerceAtLeast(0f).pow(0.42f)
            val displacement = sin(t * 85f - phase) * amplitude * envelope * scaleY
            return Offset(base.x + normalX * displacement, base.y + normalY * displacement)
        }

        fun buildPath(endFraction: Float): Path {
            val end = endFraction.coerceIn(0f, 1f)
            val count = (110 * end).toInt().coerceAtLeast(1)
            return Path().apply {
                for (index in 0..count) {
                    val point = wavePoint(end * index.toFloat() / count)
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }
        }

        drawPath(
            path = buildPath(1f),
            color = Color.White.copy(alpha = 0.18f),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
        )
        if (safeValue > 0f) {
            drawPath(
                path = buildPath(safeValue),
                brush = Brush.linearGradient(
                    colors = listOf(activeColor, Color(0xFFE6EAEE), Color.White),
                    start = Offset(0f, height),
                    end = Offset(width, 0f),
                ),
                style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        val thumb = wavePoint(safeValue)
        drawCircle(
            color = Color.White.copy(alpha = 0.18f),
            radius = 11.dp.toPx(),
            center = thumb,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.38f),
            radius = 11.dp.toPx(),
            center = thumb,
            style = Stroke(width = 1.dp.toPx()),
        )
        drawCircle(
            color = Color.White,
            radius = 6.dp.toPx(),
            center = thumb,
        )
    }
}
