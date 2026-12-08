/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import moe.rukamori.archivetune.viewmodels.MoodAndGenresArtworkState

@Composable
internal fun SearchGenreTile(
    title: String,
    stripeColor: Long,
    artwork: MoodAndGenresArtworkState?,
    tileIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val accent = lerp(Color(stripeColor), colors.primary, 0.12f)
    val artworkShape =
        when (tileIndex % 4) {
            0 -> MaterialShapes.Sunny.toShape()
            1 -> MaterialShapes.Square.toShape()
            2 -> MaterialShapes.Circle.toShape()
            else -> MaterialShapes.Cookie9Sided.toShape()
        }
    val tileShape = RoundedCornerShape(20.dp)

    Card(
        onClick = onClick,
        shape = tileShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.72f)),
        modifier = modifier.fillMaxWidth().aspectRatio(1.12f),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            // The artwork owns one predictable frame. Previously the custom Layout
            // shrank the image twice (82% in the parent and 82% again here), leaving
            // the genre cards looking cropped and uneven on narrow phone grids.
            Box(
                modifier =
                    Modifier
                        .fillMaxSize(0.82f)
                        .align(Alignment.BottomEnd)
                        .padding(end = 5.dp, bottom = 5.dp),
            ) {
                GenreTileArtwork(
                    artwork = artwork,
                    accent = accent,
                    shape = artworkShape,
                )
            }

            // Keep the title above the artwork so long translated labels never
            // collide with the decorative shape on compact two-column layouts.
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart)
                        .background(
                            Brush.verticalGradient(
                                0f to colors.surfaceContainerLow.copy(alpha = 0.98f),
                                0.72f to colors.surfaceContainerLow.copy(alpha = 0.86f),
                                1f to Color.Transparent,
                            ),
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun GenreTileArtwork(
    artwork: MoodAndGenresArtworkState?,
    accent: Color,
    shape: Shape,
) {
    val outline = MaterialTheme.colorScheme.onSurface
    val dark = MaterialTheme.colorScheme.scrim
    val tint = remember(accent, dark) {
        val red = accent.red - dark.red
        val green = accent.green - dark.green
        val blue = accent.blue - dark.blue
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.2126f * red, 0.7152f * red, 0.0722f * red, 0f, dark.red * 255f,
                    0.2126f * green, 0.7152f * green, 0.0722f * green, 0f, dark.green * 255f,
                    0.2126f * blue, 0.7152f * blue, 0.0722f * blue, 0f, dark.blue * 255f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    val artworkOutline = shape.createOutline(
                        size = Size(size.width * 0.88f, size.height * 0.88f),
                        layoutDirection = layoutDirection,
                        density = this,
                    )
                    val stroke = Stroke(width = 1.dp.toPx())
                    onDrawBehind {
                        for (layer in 0..2) {
                            val shift = size.width * layer * 0.045f
                            translate(
                                left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) -shift else shift,
                                top = -shift * 0.45f,
                            ) {
                                drawOutline(
                                    artworkOutline,
                                    accent.copy(alpha = 0.16f + (2 - layer) * 0.08f),
                                )
                                drawOutline(artworkOutline, outline.copy(alpha = 0.32f), style = stroke)
                            }
                        }
                    }
                },
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize(0.88f)
                    .align(Alignment.TopEnd)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.28f), dark),
                        ),
                    ),
        )
        if (artwork is MoodAndGenresArtworkState.Available) {
            AsyncImage(
                model = artwork.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = tint,
                modifier =
                    Modifier
                        .fillMaxSize(0.88f)
                        .align(Alignment.TopEnd)
                        .clip(shape),
            )
        }
    }
}
