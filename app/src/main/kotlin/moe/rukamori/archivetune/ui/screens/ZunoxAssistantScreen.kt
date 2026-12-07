/*
 * ZUNO — Zunox assistant surface
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlin.math.cos
import kotlin.math.sin
import moe.rukamori.archivetune.viewmodels.ZunoxAssistantViewModel

@Composable
fun ZunoxAssistantScreen(
    navController: NavController,
    viewModel: ZunoxAssistantViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var draft by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    val suggestions = listOf(
        "Find music for my mood",
        "Build me a late-night playlist",
        "What should I listen to?",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B10))
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("ZUNO AI", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Zunox • your music companion", color = Color(0xFF82DCEB), style = MaterialTheme.typography.labelSmall)
            }
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF83E8F5))
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(250.dp),
            contentAlignment = Alignment.Center,
        ) {
            ZunoxLiquidPet(
                listening = isListening || state.isSending,
                onTap = { isListening = !isListening },
                modifier = Modifier.size(224.dp),
            )
            Text(
                text = if (state.isSending) "ZUNOX IS THINKING" else if (isListening) "PULSE ACTIVE" else "TAP TO WAKE ZUNOX",
                color = Color(0xFF9ADCE8),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            )
        }

        Text(
            "A little help with your next soundtrack.",
            color = Color(0xFFB7C4CE),
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.messages) { message ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        color = if (message.fromUser) Color(0xFF123B49) else Color(0xFF151E27),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(
                            message.text,
                            color = Color(0xFFEAF8FC),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                        )
                    }
                }
            }
            if (state.isSending) {
                item {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFF83E8F5),
                            strokeWidth = 2.dp,
                        )
                        Text("Zunox is thinking…", color = Color(0xFF9ADCE8), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        state.error?.let { error ->
            Text(
                text = error,
                color = Color(0xFFFFB4AB),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp),
            )
        }

        if (state.messages.size == 1 && !state.isSending) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                suggestions.forEach { suggestion ->
                    Surface(
                        color = Color(0xFF101B24),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.sendMessage(suggestion)
                        },
                    ) {
                        Text(
                            suggestion,
                            color = Color(0xFFBDECF3),
                            modifier = Modifier.padding(13.dp),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF14202A))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                decorationBox = { inner ->
                    Box {
                        if (draft.isEmpty()) {
                            Text("Message Zunox…", color = Color(0xFF8195A3), style = MaterialTheme.typography.bodyMedium)
                        }
                        inner()
                    }
                },
            )
            IconButton(
                onClick = {
                    val message = draft.trim()
                    if (message.isNotEmpty() && !state.isSending) {
                        viewModel.sendMessage(message)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank() && !state.isSending,
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Color(0xFF83E8F5))
            }
        }
    }
}

@Composable
private fun ZunoxLiquidPet(
    listening: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "zunox-liquid")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "liquid-phase",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1900), RepeatMode.Reverse),
        label = "liquid-breathe",
    )
    Canvas(modifier = modifier.pointerInput(Unit) { detectTapGestures { onTap() } }) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val base = size.minDimension * 0.34f * breathe
        val pulse = if (listening) 1.12f else 1f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5581EFFF), Color(0x221A9DBD), Color.Transparent),
                center = center,
                radius = base * 2.1f,
            ),
            radius = base * 2.1f,
            center = center,
        )
        val wobbleX = cos(phase.toDouble()).toFloat() * base * 0.13f
        val wobbleY = sin(phase.toDouble() * 1.3).toFloat() * base * 0.12f
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE4FFFF), Color(0xFF62D9EE), Color(0xFF187BBA), Color(0xFF102C58)),
                start = Offset(center.x - base, center.y - base),
                end = Offset(center.x + base, center.y + base),
            ),
            radius = base * pulse,
            center = Offset(center.x + wobbleX, center.y + wobbleY),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xCCFFFFFF), Color(0x5589F1FF), Color.Transparent),
                center = Offset(center.x - base * 0.34f, center.y - base * 0.43f),
                radius = base * 0.9f,
            ),
            radius = base * 0.82f,
            center = Offset(center.x - base * 0.12f, center.y - base * 0.18f),
        )
        drawCircle(
            color = Color(0x998CF2FF),
            radius = base * 1.16f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        if (listening) {
            drawCircle(
                color = Color(0x5589EFFF),
                radius = base * (1.35f + (sin(phase.toDouble()).toFloat() + 1f) * 0.12f),
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}
