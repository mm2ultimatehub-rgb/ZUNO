/*
 * ZUNO (2026)
 * Based on the GPL-3.0 licensed ArchiveTune project.
 * Keep the original upstream attribution and license notices intact.
 */

package moe.rukamori.archivetune.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.V11PlayerLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun V11PlayerLayoutPickerSheet(
    selectedLayout: V11PlayerLayout,
    onSelect: (V11PlayerLayout) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedTitle = when (selectedLayout) {
        V11PlayerLayout.ORIGINAL -> stringResource(R.string.v11_layout_original)
        V11PlayerLayout.COLOR_FLOW -> stringResource(R.string.v11_layout_color_flow)
        V11PlayerLayout.SOFT_NEUMORPHIC -> stringResource(R.string.v11_layout_soft_neumorphic)
        V11PlayerLayout.MONO_ARC -> stringResource(R.string.v11_layout_mono_arc)
        V11PlayerLayout.LIQUID_WAVE -> stringResource(R.string.v11_layout_liquid_wave)
    }
    val selectedDescription = when (selectedLayout) {
        V11PlayerLayout.ORIGINAL -> stringResource(R.string.v11_layout_original_desc)
        V11PlayerLayout.COLOR_FLOW -> stringResource(R.string.v11_layout_color_flow_desc)
        V11PlayerLayout.SOFT_NEUMORPHIC -> stringResource(R.string.v11_layout_soft_neumorphic_desc)
        V11PlayerLayout.MONO_ARC -> stringResource(R.string.v11_layout_mono_arc_desc)
        V11PlayerLayout.LIQUID_WAVE -> stringResource(R.string.v11_layout_liquid_wave_desc)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.70f)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.v11_layout_studio_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.25.sp,
                        )
                        Text(
                            text = stringResource(R.string.v11_layout_picker_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.v11_layout_picker_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    V11LayoutMiniPreview(
                        selectedLayout,
                        Modifier.size(width = 94.dp, height = 104.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = selectedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = stringResource(R.string.v11_layout_selected).uppercase(),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    )
                }
            }
            Text(
                text = selectedDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 3.dp),
            )
            V11PlayerLayout.values().forEach { layout ->
                V11PlayerLayoutOption(
                    layout = layout,
                    selected = layout == selectedLayout,
                    onClick = { onSelect(layout) },
                )
            }
        }
    }
}

@Composable
private fun V11PlayerLayoutOption(
    layout: V11PlayerLayout,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val title = when (layout) {
        V11PlayerLayout.ORIGINAL -> stringResource(R.string.v11_layout_original)
        V11PlayerLayout.COLOR_FLOW -> stringResource(R.string.v11_layout_color_flow)
        V11PlayerLayout.SOFT_NEUMORPHIC -> stringResource(R.string.v11_layout_soft_neumorphic)
        V11PlayerLayout.MONO_ARC -> stringResource(R.string.v11_layout_mono_arc)
        V11PlayerLayout.LIQUID_WAVE -> stringResource(R.string.v11_layout_liquid_wave)
    }
    val description = when (layout) {
        V11PlayerLayout.ORIGINAL -> stringResource(R.string.v11_layout_original_desc)
        V11PlayerLayout.COLOR_FLOW -> stringResource(R.string.v11_layout_color_flow_desc)
        V11PlayerLayout.SOFT_NEUMORPHIC -> stringResource(R.string.v11_layout_soft_neumorphic_desc)
        V11PlayerLayout.MONO_ARC -> stringResource(R.string.v11_layout_mono_arc_desc)
        V11PlayerLayout.LIQUID_WAVE -> stringResource(R.string.v11_layout_liquid_wave_desc)
    }
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.56f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "layoutOptionContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.76f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
        label = "layoutOptionBorder",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            V11LayoutMiniPreview(
                layout,
                Modifier.size(width = 82.dp, height = 92.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Surface(
                    modifier = Modifier.size(27.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun V11LayoutMiniPreview(
    layout: V11PlayerLayout,
    modifier: Modifier = Modifier,
) {
    val background = when (layout) {
        V11PlayerLayout.ORIGINAL -> Color(0xFF182323)
        V11PlayerLayout.COLOR_FLOW -> Color(0xFF153B3B)
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFFF0E7D6)
        V11PlayerLayout.MONO_ARC -> Color(0xFFA8A8A8)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFFF6F4F2)
    }
    val foreground = when (layout) {
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFF66573E)
        V11PlayerLayout.MONO_ARC -> Color(0xFF171717)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFF25272B)
        else -> Color(0xFFF4F7F8)
    }
    val accent = when (layout) {
        V11PlayerLayout.ORIGINAL -> Color(0xFF9CC7B6)
        V11PlayerLayout.COLOR_FLOW -> Color(0xFFFFC78C)
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFFB58D52)
        V11PlayerLayout.MONO_ARC -> Color(0xFF242424)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFFD95B68)
    }
    val secondary = when (layout) {
        V11PlayerLayout.ORIGINAL -> Color(0xFF38564D)
        V11PlayerLayout.COLOR_FLOW -> Color(0xFF267B75)
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFFE4D8BD)
        V11PlayerLayout.MONO_ARC -> Color(0xFFE4E4E4)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFFE9DCDD)
    }
    Canvas(modifier.clip(RoundedCornerShape(18.dp)).background(background)) {
        drawRoundRect(
            brush = Brush.linearGradient(listOf(background, secondary, background)),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = if (layout == V11PlayerLayout.SOFT_NEUMORPHIC) 0.28f else 0.075f),
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.07f, size.height * 0.06f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.86f, size.height * 0.88f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(13.dp.toPx()),
        )
        drawRoundRect(
            color = foreground.copy(alpha = 0.52f),
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.13f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.34f, size.height * 0.035f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
        )
        drawCircle(
            color = accent.copy(alpha = 0.95f),
            radius = size.minDimension * 0.027f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.83f, size.height * 0.15f),
        )
        val center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.405f)
        val artRadius = size.minDimension * 0.22f
        val artTopLeft = androidx.compose.ui.geometry.Offset(center.x - artRadius, center.y - artRadius)
        val artSize = androidx.compose.ui.geometry.Size(artRadius * 2f, artRadius * 2f)
        when (layout) {
            V11PlayerLayout.ORIGINAL -> {
                drawCircle(accent.copy(alpha = 0.16f), artRadius * 1.55f, center)
                val organic = Path().apply {
                    moveTo(center.x, center.y - artRadius)
                    cubicTo(center.x + artRadius * 0.72f, center.y - artRadius * 0.95f, center.x + artRadius * 1.12f, center.y - artRadius * 0.12f, center.x + artRadius * 0.72f, center.y + artRadius * 0.58f)
                    cubicTo(center.x + artRadius * 0.20f, center.y + artRadius * 1.10f, center.x - artRadius * 0.88f, center.y + artRadius * 0.70f, center.x - artRadius * 0.92f, center.y - artRadius * 0.08f)
                    cubicTo(center.x - artRadius * 0.90f, center.y - artRadius * 0.68f, center.x - artRadius * 0.36f, center.y - artRadius * 0.98f, center.x, center.y - artRadius)
                    close()
                }
                drawPath(organic, Brush.linearGradient(listOf(accent, secondary, background)))
                drawPath(organic, foreground.copy(alpha = 0.38f), style = Stroke(1.dp.toPx()))
            }
            V11PlayerLayout.COLOR_FLOW -> {
                drawCircle(accent.copy(alpha = 0.10f), artRadius * 1.72f, center)
                drawCircle(secondary, artRadius * 1.2f, center)
                drawCircle(background, artRadius * 0.92f, center)
                drawCircle(accent.copy(alpha = 0.90f), artRadius * 0.72f, center)
                drawCircle(foreground.copy(alpha = 0.14f), artRadius * 0.46f, center)
                drawArc(
                    color = foreground.copy(alpha = 0.20f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - artRadius * 1.48f, center.y - artRadius * 1.48f),
                    size = androidx.compose.ui.geometry.Size(artRadius * 2.96f, artRadius * 2.96f),
                    style = Stroke(2.dp.toPx()),
                )
                drawArc(
                    color = accent,
                    startAngle = 135f,
                    sweepAngle = 214f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - artRadius * 1.48f, center.y - artRadius * 1.48f),
                    size = androidx.compose.ui.geometry.Size(artRadius * 2.96f, artRadius * 2.96f),
                    style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            V11PlayerLayout.SOFT_NEUMORPHIC -> {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.62f),
                    topLeft = androidx.compose.ui.geometry.Offset(artTopLeft.x - 2.dp.toPx(), artTopLeft.y - 2.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(artSize.width + 4.dp.toPx(), artSize.height + 4.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFD9C49D), Color(0xFFB58D52))),
                    topLeft = artTopLeft,
                    size = artSize,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(9.dp.toPx()),
                )
                drawCircle(Color.White.copy(alpha = 0.25f), artRadius * 0.28f, center + androidx.compose.ui.geometry.Offset(-artRadius * 0.2f, -artRadius * 0.25f))
            }
            V11PlayerLayout.MONO_ARC -> {
                drawCircle(Color.White.copy(alpha = 0.42f), artRadius * 1.55f, center)
                drawCircle(Color(0xFF222222), artRadius * 1.12f, center)
                drawCircle(Color(0xFF111111), artRadius * 0.98f, center)
                drawCircle(Color(0xFF777777), artRadius * 0.12f, center)
                drawArc(
                    color = foreground.copy(alpha = 0.20f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - artRadius * 1.58f, center.y - artRadius * 1.58f),
                    size = androidx.compose.ui.geometry.Size(artRadius * 3.16f, artRadius * 3.16f),
                    style = Stroke(2.dp.toPx()),
                )
                drawArc(
                    color = Color.White,
                    startAngle = 135f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - artRadius * 1.58f, center.y - artRadius * 1.58f),
                    size = androidx.compose.ui.geometry.Size(artRadius * 3.16f, artRadius * 3.16f),
                    style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            V11PlayerLayout.LIQUID_WAVE -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.22f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.62f, size.height * 0.42f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                )
                val vinylCenter = androidx.compose.ui.geometry.Offset(size.width * 0.76f, size.height * 0.43f)
                drawCircle(Color(0xFF181818), artRadius * 0.88f, vinylCenter)
                drawCircle(accent, artRadius * 0.30f, vinylCenter)
                drawCircle(Color.White.copy(alpha = 0.70f), artRadius * 0.06f, vinylCenter)
            }
        }
        drawRoundRect(
            color = foreground.copy(alpha = 0.72f),
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.24f, size.height * 0.655f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.52f, size.height * 0.035f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
        )
        drawRoundRect(
            color = foreground.copy(alpha = 0.31f),
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.705f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.32f, size.height * 0.025f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
        )
        val seek = Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.79f)
            cubicTo(size.width * 0.34f, size.height * 0.755f, size.width * 0.40f, size.height * 0.83f, size.width * 0.56f, size.height * 0.785f)
            cubicTo(size.width * 0.70f, size.height * 0.745f, size.width * 0.78f, size.height * 0.815f, size.width * 0.86f, size.height * 0.77f)
        }
        drawPath(seek, foreground.copy(alpha = 0.18f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        drawPath(seek, accent.copy(alpha = 0.96f), style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(accent, 2.2.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * 0.57f, size.height * 0.783f))
        val controlY = size.height * 0.90f
        drawCircle(foreground.copy(alpha = 0.18f), size.minDimension * 0.07f, androidx.compose.ui.geometry.Offset(size.width * 0.34f, controlY))
        drawCircle(accent, size.minDimension * 0.095f, androidx.compose.ui.geometry.Offset(size.width * 0.50f, controlY))
        drawCircle(foreground.copy(alpha = 0.18f), size.minDimension * 0.07f, androidx.compose.ui.geometry.Offset(size.width * 0.66f, controlY))
        drawRoundRect(
            color = foreground.copy(alpha = 0.76f),
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.482f, controlY - size.minDimension * 0.037f),
            size = androidx.compose.ui.geometry.Size(size.minDimension * 0.018f, size.minDimension * 0.074f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx()),
        )
    }
}
