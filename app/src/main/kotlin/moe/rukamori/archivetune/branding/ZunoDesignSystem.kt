/*
 * ZUNO (2026)
 * Based on ArchiveTune — GPL-3.0 License.
 * Preserve upstream notices and project license.
 */

package moe.rukamori.archivetune.branding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Shared motion timings for ZUNO's soft, deliberate transitions. */
object ZunoMotion {
    const val RouteEnterMillis = 320
    const val RouteExitMillis = 260
    const val ContentChangeMillis = 240
    const val EmphasisMillis = 520
}

/**
 * Core visual tokens for ZUNO's own dark, aquatic identity.
 * Keep brand accents stable; album art may influence ambience, never the brand color.
 */
object ZunoBrandColors {
    val Canvas = Color(0xFF050B0D)
    val CanvasRaised = Color(0xFF0A1417)
    val Surface = Color(0xFF101D20)
    val SurfaceRaised = Color(0xFF16272A)
    val Aqua = Color(0xFF4EDBD2)
    val AquaBright = Color(0xFF9AFFF5)
    val AquaDeep = Color(0xFF147F80)
    val AquaSoft = Color(0xFF2FAEAA)
    val AquaGlow = Color(0x664EDBD2)
    val TextPrimary = Color(0xFFEAF8F6)
    val TextSecondary = Color(0xFF9CB7B5)
    val Hairline = Color(0xFF3B6768)
    val GlassHighlight = Color(0x38FFFFFF)
}

/**
 * A restrained glass treatment used by ZUNO surfaces.
 * The tint and outline remain subtle so artwork and text stay in focus.
 */
fun Modifier.zunoGlassSurface(
    shape: Shape = RoundedCornerShape(28.dp),
): Modifier =
    this
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xF0182D30),
                    Color(0xED0B171A),
                    Color(0xF014272A),
                ),
            ),
        )
        .drawWithCache {
            val topSheen = Brush.linearGradient(
                colors = listOf(
                    ZunoBrandColors.GlassHighlight,
                    Color.Transparent,
                    ZunoBrandColors.Aqua.copy(alpha = 0.035f),
                ),
                start = androidx.compose.ui.geometry.Offset.Zero,
                end = androidx.compose.ui.geometry.Offset(size.width, size.height),
            )
            val lowerGlow = Brush.radialGradient(
                colors = listOf(ZunoBrandColors.AquaGlow, Color.Transparent),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 1.08f),
                radius = size.maxDimension * 0.82f,
            )
            onDrawBehind {
                drawRect(topSheen)
                drawRect(lowerGlow)
            }
        }
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    ZunoBrandColors.Aqua.copy(alpha = 0.17f),
                    Color.White.copy(alpha = 0.045f),
                ),
            ),
            shape = shape,
        )
