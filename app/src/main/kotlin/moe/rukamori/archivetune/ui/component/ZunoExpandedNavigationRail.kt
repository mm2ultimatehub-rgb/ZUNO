/*
 * ZUNO (2026)
 * Based on ArchiveTune — GPL-3.0 License.
 * Preserve upstream notices and project license.
 */

package moe.rukamori.archivetune.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.branding.ZunoLogoImage
import moe.rukamori.archivetune.ui.screens.Screens

/**
 * Expanded navigation for wide Android windows.
 *
 * This is intentionally separate from the compact phone navigation and TV focus rail.
 * It only changes navigation presentation; destinations and playback state stay owned
 * by the existing MainActivity/NavController.
 */
@Composable
fun ZunoExpandedNavigationRail(
    items: List<Screens>,
    selectedItemRoute: String?,
    onItemClick: (Screens) -> Unit,
    modifier: Modifier = Modifier,
) {
    val canvas = Color(0xFF0B1214)
    val selectedSurface = Color(0xFF1B2C2E)
    val primaryText = Color(0xFFE6F2F2)
    val secondaryText = Color(0xFF84A0A0)
    val accent = Color(0xFFA3F0F0)

    Surface(
        modifier = modifier
            .width(232.dp)
            .fillMaxHeight(),
        color = canvas,
        contentColor = primaryText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, bottom = 20.dp),
            ) {
                ZunoLogoImage(
                    modifier = Modifier.size(42.dp),
                    contentDescription = "ZUNO",
                )
                Column(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "ZUNO",
                        color = primaryText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    )
                    Text(
                        text = "MÜZİK HER YERDE",
                        color = secondaryText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                    )
                }
            }

            items.forEach { screen ->
                val selected = selectedItemRoute == screen.route
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) selectedSurface else Color.Transparent)
                        .clickable { onItemClick(screen) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (selected) screen.iconIdActive else screen.iconIdInactive,
                        ),
                        contentDescription = null,
                        tint = if (selected) accent else secondaryText,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = stringResource(screen.titleId),
                        color = if (selected) primaryText else secondaryText,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 14.dp),
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Text(
                text = "ZUNO",
                color = secondaryText.copy(alpha = 0.55f),
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
            )
        }
    }
}
