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

/** Core visual tokens for ZUNO's quiet, dark-aqua identity. */
object ZunoBrandColors {
    val Canvas = Color(0xFF0B1214)
    val CanvasRaised = Color(0xFF101A1C)
    val Surface = Color(0xFF142124)
    val SurfaceRaised = Color(0xFF1B2C2E)
    val Aqua = Color(0xFFA3F0F0)
    val AquaBright = Color(0xFFC4FAFA)
    val AquaDeep = Color(0xFF5C9F9F)
    val AquaSoft = Color(0xFF7BC8C6)
    val AquaGlow = Color(0x33A3F0F0)
    val TextPrimary = Color(0xFFE6F2F2)
    val TextSecondary = Color(0xFF84A0A0)
    val Hairline = Color(0xFF1B2C2E)
    val GlassHighlight = Color(0x22FFFFFF)
}

/**
 * A restrained, flat surface for ZUNO cards and controls.
 * No blur, gradient or shadow: contrast comes from solid color and a hairline border.
 */
fun Modifier.zunoGlassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
): Modifier =
    this
        .clip(shape)
        .background(ZunoBrandColors.SurfaceRaised)
        .border(
            width = 1.dp,
            color = ZunoBrandColors.Hairline,
            shape = shape,
        )
