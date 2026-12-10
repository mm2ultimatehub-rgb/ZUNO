/*
 * ZUNO (2026)
 * Based on the GPL-3.0 licensed ArchiveTune project.
 * Keep the original upstream attribution and license notices intact.
 */

package moe.rukamori.archivetune.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.v11_layout_picker_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.v11_layout_picker_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            V11LayoutMiniPreview(layout, Modifier.size(width = 72.dp, height = 78.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.check_circle),
                    contentDescription = stringResource(R.string.selected),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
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
        V11PlayerLayout.ORIGINAL -> Color(0xFF494019)
        V11PlayerLayout.COLOR_FLOW -> Color(0xFF315A55)
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFFE6D3A8)
        V11PlayerLayout.MONO_ARC -> Color(0xFFB7B7B7)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFFF6F6F6)
    }
    val foreground = when (layout) {
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFF7D693E)
        V11PlayerLayout.MONO_ARC -> Color(0xFF292929)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFF303238)
        else -> Color.White
    }
    val accent = when (layout) {
        V11PlayerLayout.COLOR_FLOW -> Color(0xFFE7B77B)
        V11PlayerLayout.SOFT_NEUMORPHIC -> Color(0xFFB99A61)
        V11PlayerLayout.MONO_ARC -> Color(0xFF333333)
        V11PlayerLayout.LIQUID_WAVE -> Color(0xFFE85B65)
        V11PlayerLayout.ORIGINAL -> Color(0xFFD9D2A7)
    }
    Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(background)) {
        drawRoundRect(background)
        val cx = size.width * 0.5f
        when (layout) {
            V11PlayerLayout.ORIGINAL -> {
                drawCircle(accent.copy(alpha = 0.20f), size.minDimension * 0.36f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.34f))
                val path = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.72f)
                    cubicTo(size.width * 0.28f, size.height * 0.66f, size.width * 0.42f, size.height * 0.78f, size.width * 0.58f, size.height * 0.70f)
                    cubicTo(size.width * 0.74f, size.height * 0.62f, size.width * 0.84f, size.height * 0.72f, size.width * 0.92f, size.height * 0.64f)
                }
                drawPath(path, foreground.copy(alpha = 0.90f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                drawLine(foreground.copy(alpha = 0.35f), androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.86f), androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.86f), 2.dp.toPx(), cap = StrokeCap.Round)
            }
            V11PlayerLayout.COLOR_FLOW -> {
                drawCircle(accent.copy(alpha = 0.22f), size.minDimension * 0.42f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.38f))
                drawCircle(foreground.copy(alpha = 0.18f), size.minDimension * 0.31f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.38f), style = Stroke(2.dp.toPx()))
                drawCircle(foreground, size.minDimension * 0.25f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.38f))
                drawArc(accent, 135f, 265f, false, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.07f), size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.62f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(accent, 2.5.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * 0.20f, size.height * 0.56f))
                drawLine(foreground.copy(alpha = 0.9f), androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.78f), androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.78f), 2.dp.toPx(), cap = StrokeCap.Round)
            }
            V11PlayerLayout.SOFT_NEUMORPHIC -> {
                drawRoundRect(Color(0xFFF0E3C2), topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.10f), size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.80f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()))
                drawCircle(accent.copy(alpha = 0.20f), size.minDimension * 0.31f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.37f))
                drawCircle(foreground, size.minDimension * 0.25f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.37f))
                drawRoundRect(accent, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.25f, size.height * 0.69f), size = androidx.compose.ui.geometry.Size(size.width * 0.50f, 3.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                drawCircle(foreground, 5.dp.toPx(), androidx.compose.ui.geometry.Offset(cx, size.height * 0.82f))
            }
            V11PlayerLayout.MONO_ARC -> {
                drawCircle(foreground.copy(alpha = 0.08f), size.minDimension * 0.33f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.38f))
                drawCircle(foreground, size.minDimension * 0.25f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.38f))
                drawArc(foreground.copy(alpha = 0.20f), 135f, 270f, false, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.05f), size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.66f), style = Stroke(2.dp.toPx()))
                drawArc(accent, 135f, 155f, false, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.05f), size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.66f), style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(accent, 2.5.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * 0.19f, size.height * 0.61f))
            }
            V11PlayerLayout.LIQUID_WAVE -> {
                drawCircle(foreground.copy(alpha = 0.10f), size.minDimension * 0.25f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.30f))
                drawCircle(foreground, size.minDimension * 0.19f, androidx.compose.ui.geometry.Offset(cx, size.height * 0.30f))
                val wave = Path().apply {
                    moveTo(size.width * 0.08f, size.height * 0.69f)
                    cubicTo(size.width * 0.24f, size.height * 0.59f, size.width * 0.31f, size.height * 0.78f, size.width * 0.46f, size.height * 0.68f)
                    cubicTo(size.width * 0.61f, size.height * 0.58f, size.width * 0.73f, size.height * 0.77f, size.width * 0.92f, size.height * 0.62f)
                }
                drawPath(wave, accent, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(accent, 3.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.69f))
            }
        }
    }
}
