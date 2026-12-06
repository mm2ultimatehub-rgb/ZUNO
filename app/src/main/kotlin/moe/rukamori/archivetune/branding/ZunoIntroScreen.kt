/*
 * ZUNO (2026)
 * Based on ArchiveTune — GPL-3.0 License.
 * Preserve upstream notices and project license.
 */

package moe.rukamori.archivetune.branding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val ZunoIntroBackground = Color(0xFF02090B)
private val ZunoIntroAqua = Color(0xFF55E4DC)

/**
 * A short, native ZUNO brand reveal inspired by the Zunox animation.
 * It is intentionally brief and can be skipped at any time.
 */
@Composable
fun ZunoIntroScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var introVisible by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    val finishIntro = {
        if (!finished) {
            finished = true
            currentOnFinished()
        }
    }

    LaunchedEffect(Unit) {
        introVisible = true
        delay(2_250L)
        finishIntro()
    }

    val motion = rememberInfiniteTransition(label = "zunoIntroMotion")
    val bubbleProgress by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_000, easing = LinearEasing),
        ),
        label = "zunoBubbleDrift",
    )
    val mascotFloat by motion.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zunoMascotFloat",
    )
    val blinkScale by motion.animateFloat(
        initialValue = 1f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 110, delayMillis = 2_600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zunoxBlink",
    )
    val revealAlpha by animateFloatAsState(
        targetValue = if (introVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "zunoIntroAlpha",
    )
    val revealScale by animateFloatAsState(
        targetValue = if (introVisible) 1f else 0.82f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "zunoIntroScale",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZunoIntroBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0D5558).copy(alpha = 0.58f),
                        Color(0xFF073034).copy(alpha = 0.55f),
                        ZunoIntroBackground,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.43f),
                    radius = size.maxDimension * 0.78f,
                ),
            )

            for (index in 0 until 28) {
                val progress = (index / 28f + bubbleProgress) % 1f
                val x = size.width * ((index * 37 % 101) / 100f)
                val y = size.height * (0.12f + progress * 0.76f)
                val radius = size.minDimension * (0.004f + (index % 4) * 0.002f)
                drawCircle(
                    color = ZunoIntroAqua.copy(alpha = 0.08f + (index % 3) * 0.025f),
                    radius = radius,
                    center = Offset(x, y),
                    style = Stroke(width = (radius * 0.24f).coerceAtLeast(1f)),
                )
            }

            drawCircle(
                color = ZunoIntroAqua.copy(alpha = 0.045f),
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.5f, size.height * 0.43f),
                style = Stroke(width = size.minDimension * 0.0018f),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .graphicsLayerCompat(
                    alpha = revealAlpha,
                    scale = revealScale,
                    translationY = mascotFloat,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ZunoxMark(
                modifier = Modifier.size(164.dp),
                blinkScale = blinkScale,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ZUNO",
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFE7FFFF),
                            Color(0xFF8BF2E9),
                            Color(0xFF49BFC0),
                        ),
                    ),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 5.sp,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "MUSIC PLAYER",
                color = ZunoIntroAqua.copy(alpha = 0.72f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
            )
        }

        Text(
            text = "SKIP",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .clickable(onClick = finishIntro)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp,
        )
    }
}

@Composable
private fun ZunoxMark(
    modifier: Modifier = Modifier,
    blinkScale: Float,
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val cat = Path().apply {
            moveTo(width * 0.17f, height * 0.48f)
            cubicTo(
                width * 0.15f, height * 0.31f,
                width * 0.18f, height * 0.14f,
                width * 0.29f, height * 0.11f,
            )
            cubicTo(
                width * 0.37f, height * 0.08f,
                width * 0.42f, height * 0.24f,
                width * 0.48f, height * 0.33f,
            )
            cubicTo(
                width * 0.55f, height * 0.24f,
                width * 0.62f, height * 0.09f,
                width * 0.71f, height * 0.12f,
            )
            cubicTo(
                width * 0.83f, height * 0.15f,
                width * 0.85f, height * 0.32f,
                width * 0.83f, height * 0.49f,
            )
            cubicTo(
                width * 0.81f, height * 0.73f,
                width * 0.67f, height * 0.88f,
                width * 0.50f, height * 0.88f,
            )
            cubicTo(
                width * 0.31f, height * 0.88f,
                width * 0.18f, height * 0.72f,
                width * 0.17f, height * 0.48f,
            )
            close()
        }

        drawPath(
            path = cat,
            color = Color(0xFF4BE2D6).copy(alpha = 0.18f),
            style = Stroke(width = width * 0.12f),
        )
        drawPath(
            path = cat,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF42D7D2),
                    Color(0xFF168A91),
                    Color(0xFF0C5966),
                ),
                start = Offset(width * 0.22f, height * 0.1f),
                end = Offset(width * 0.78f, height * 0.92f),
            ),
            style = Fill,
        )
        drawPath(
            path = cat,
            color = Color(0xFF8EFFF3).copy(alpha = 0.42f),
            style = Stroke(width = width * 0.012f),
        )

        val eyeHeight = height * 0.18f * blinkScale.coerceIn(0.12f, 1f)
        val eyeWidth = width * 0.135f
        val eyeTop = height * 0.39f + (height * 0.18f - eyeHeight) / 2f
        drawOval(
            color = Color(0xFFF2FFFF),
            topLeft = Offset(width * 0.30f, eyeTop),
            size = Size(eyeWidth, eyeHeight),
        )
        drawOval(
            color = Color(0xFFF2FFFF),
            topLeft = Offset(width * 0.565f, eyeTop),
            size = Size(eyeWidth, eyeHeight),
        )

        if (blinkScale > 0.42f) {
            drawCircle(
                color = Color(0xFF06373E),
                radius = width * 0.034f,
                center = Offset(width * 0.371f, height * 0.48f),
            )
            drawCircle(
                color = Color(0xFF06373E),
                radius = width * 0.034f,
                center = Offset(width * 0.635f, height * 0.48f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = width * 0.009f,
                center = Offset(width * 0.384f, height * 0.465f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = width * 0.009f,
                center = Offset(width * 0.648f, height * 0.465f),
            )
        }

        val whisker = Color(0xFF8BF5E9).copy(alpha = 0.72f)
        val whiskerWidth = width * 0.012f
        drawLine(
            color = whisker,
            start = Offset(width * 0.16f, height * 0.57f),
            end = Offset(width * 0.035f, height * 0.52f),
            strokeWidth = whiskerWidth,
        )
        drawLine(
            color = whisker,
            start = Offset(width * 0.16f, height * 0.64f),
            end = Offset(width * 0.045f, height * 0.66f),
            strokeWidth = whiskerWidth,
        )
        drawLine(
            color = whisker,
            start = Offset(width * 0.84f, height * 0.57f),
            end = Offset(width * 0.965f, height * 0.52f),
            strokeWidth = whiskerWidth,
        )
        drawLine(
            color = whisker,
            start = Offset(width * 0.84f, height * 0.64f),
            end = Offset(width * 0.955f, height * 0.66f),
            strokeWidth = whiskerWidth,
        )
    }
}
