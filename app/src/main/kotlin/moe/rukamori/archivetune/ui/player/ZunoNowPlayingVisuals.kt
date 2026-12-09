/*
 * ZUNO (2026)
 * Based on the GPL-3.0 licensed ArchiveTune project.
 * Keep the original upstream attribution and license notices intact.
 */

package moe.rukamori.archivetune.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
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
            0 -> 1f + 0.14f * cos(8f * angle)
            1 -> 1f
            2 -> polygonRadius(4, angle, PI.toFloat() / 4f)
            else -> 0.88f + 0.12f * cos(5f * angle)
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
    val previous = entries.getOrNull(activeIndex - 1)?.text.orEmpty().ifBlank { "• • •" }
    val current = entries.getOrNull(activeIndex)?.text.orEmpty().ifBlank { emptyLabel }
    val next = entries.getOrNull(activeIndex + 1)?.text.orEmpty().ifBlank { " " }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = previous,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .offset(x = 8.dp)
                .graphicsLayer { rotationZ = 1.8f }
                .padding(horizontal = 10.dp),
            color = mutedColor.copy(alpha = 0.62f),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 10.5.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Medium,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = current,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            color = primaryColor,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.5.sp,
                letterSpacing = 0.9.sp,
                fontWeight = FontWeight.Bold,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = next,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .offset(x = (-8).dp)
                .graphicsLayer { rotationZ = -1.8f }
                .padding(horizontal = 10.dp),
            color = mutedColor.copy(alpha = 0.55f),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 10.5.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Medium,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
    val density = LocalDensity.current
    val edgePadding = with(density) { 14.dp.toPx() }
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

    fun fractionAt(x: Float, width: Float): Float =
        ((x - edgePadding) / (width - edgePadding * 2f).coerceAtLeast(1f)).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .pointerInput(enabled, edgePadding) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    latestOnValueChange(fractionAt(offset.x, size.width.toFloat()))
                    latestOnValueChangeFinished()
                }
            }
            .pointerInput(enabled, edgePadding) {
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
                role = Role.Slider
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
        val amplitude = if (isPlaying) 2.7.dp.toPx() else 0.8.dp.toPx()
        val phase = if (isPlaying) wavePhase.value else 0f

        fun basePoint(u: Float): Offset {
            val t = u.coerceIn(0f, 1f)
            val start = Offset(edgePadding, height * 0.78f)
            val control1 = Offset(width * 0.42f, height * 0.68f)
            val control2 = Offset(width * 0.74f, height * 0.37f)
            val end = Offset(width - edgePadding, height * 0.18f)
            val inverse = 1f - t
            val x = inverse * inverse * inverse * start.x +
                3f * inverse * inverse * t * control1.x +
                3f * inverse * t * t * control2.x +
                t * t * t * end.x
            val y = inverse * inverse * inverse * start.y +
                3f * inverse * inverse * t * control1.y +
                3f * inverse * t * t * control2.y +
                t * t * t * end.y
            return Offset(x, y)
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
            val displacement = sin(t * 78f - phase) * amplitude * envelope
            return Offset(base.x + normalX * displacement, base.y + normalY * displacement)
        }

        fun buildPath(endFraction: Float): Path {
            val end = endFraction.coerceIn(0f, 1f)
            val count = (100 * end).toInt().coerceAtLeast(1)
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
                    start = Offset(edgePadding, height * 0.78f),
                    end = Offset(width - edgePadding, height * 0.18f),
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
