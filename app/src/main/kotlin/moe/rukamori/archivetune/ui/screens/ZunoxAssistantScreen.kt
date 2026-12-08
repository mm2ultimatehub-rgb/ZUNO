/*
 * ZUNO — Zunox assistant surface
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import moe.rukamori.archivetune.LocalPlayerConnection
import moe.rukamori.archivetune.models.MediaMetadata
import moe.rukamori.archivetune.extensions.togglePlayPause
import moe.rukamori.archivetune.viewmodels.ZunoxAssistantViewModel
import moe.rukamori.archivetune.viewmodels.ZunoxMusicContext

private val ZunoxBackground = Color(0xFF070D12)
private val ZunoxSurface = Color(0xFF111D25)
private val ZunoxSurfaceRaised = Color(0xFF172630)
private val ZunoxAqua = Color(0xFF55D8D0)
private val ZunoxAquaLight = Color(0xFFB8F7F5)
private val ZunoxText = Color(0xFFF0FAFC)
private val ZunoxMuted = Color(0xFF9BB0B9)

private data class ZunoxCopy(
    val subtitle: String,
    val welcome: String,
    val tagline: String,
    val wake: String,
    val awake: String,
    val playing: String,
    val nowPlaying: String,
    val paused: String,
    val thinking: String,
    val connectionIssue: String,
    val retryLabel: String,
    val placeholder: String,
    val suggestions: List<String>,
)

private fun zunoxCopy(language: String): ZunoxCopy =
    when (language.lowercase()) {
        "tr" ->
            ZunoxCopy(
                subtitle = "Zunox • müzik arkadaşın",
                welcome = "Selam! Ben Zunox. Nasıl bir müzik havasındasın? Birlikte sana uygun şarkıları bulalım.",
                tagline = "Bir sonraki şarkının havasını birlikte bulalım.",
                wake = "DOKUN VE ZUNOX'U UYANDIR",
                awake = "ZUNOX HAZIR",
                playing = "MÜZİĞİN RİTMİNİ HİSSEDİYOR",
                nowPlaying = "ŞU ANDA ÇALIYOR",
                paused = "DURAKLATILDI",
                thinking = "ZUNOX DÜŞÜNÜYOR",
                connectionIssue = "BİRAZ MORALİ BOZULDU",
                retryLabel = "TEKRAR DENE",
                placeholder = "Zunox'a bir şey yaz…",
                suggestions = listOf("Ruh halime göre müzik bul", "Gece için bir liste hazırla", "Ne dinlemeliyim?"),
            )
        "az" ->
            ZunoxCopy(
                subtitle = "Zunox • musiqi yoldaşın",
                welcome = "Salam! Mən Zunox-am. Hansı əhvalda musiqi dinləmək istəyirsən? Gəlin birlikdə tapaq.",
                tagline = "Növbəti mahnının əhvalını birlikdə tapaq.",
                wake = "TOXUN VƏ ZUNOX-U OYAT",
                awake = "ZUNOX HAZIRDIR",
                playing = "MUSİQİNİN RİTMİNİ HİSS EDİR",
                nowPlaying = "İNDİ ÇALIR",
                paused = "DAYANDIRILIB",
                thinking = "ZUNOX DÜŞÜNÜR",
                connectionIssue = "BİRAZ KƏDƏRLƏNDİ",
                retryLabel = "YENİDƏN SINA",
                placeholder = "Zunox-a yaz…",
                suggestions = listOf("Əhvalıma uyğun musiqi tap", "Gecə üçün playlist hazırla", "Nə dinləyim?"),
            )
        "ru" ->
            ZunoxCopy(
                subtitle = "Zunox • твой музыкальный спутник",
                welcome = "Привет! Я Zunox. Какую музыку тебе хочется послушать? Давай найдём её вместе.",
                tagline = "Давай вместе найдём музыку под твоё настроение.",
                wake = "КОСНИСЬ, ЧТОБЫ РАЗБУДИТЬ ZUNOX",
                awake = "ZUNOX ГОТОВ",
                playing = "ЧУВСТВУЕТ РИТМ МУЗЫКИ",
                nowPlaying = "СЕЙЧАС ИГРАЕТ",
                paused = "ПАУЗА",
                thinking = "ZUNOX ДУМАЕТ",
                connectionIssue = "НЕМНОГО ГРУСТИТ",
                retryLabel = "ПОВТОРИТЬ",
                placeholder = "Напиши Zunox…",
                suggestions = listOf("Подбери музыку под настроение", "Собери ночной плейлист", "Что послушать?"),
            )
        else ->
            ZunoxCopy(
                subtitle = "Zunox • your music companion",
                welcome = "Hey! I am Zunox. Tell me what you feel like listening to, and let us find your next soundtrack.",
                tagline = "Let's find the right soundtrack for your next moment.",
                wake = "TAP TO WAKE ZUNOX",
                awake = "ZUNOX IS READY",
                playing = "FEELING THE MUSIC",
                nowPlaying = "NOW PLAYING",
                paused = "PAUSED",
                thinking = "ZUNOX IS THINKING",
                connectionIssue = "FEELING A LITTLE BLUE",
                retryLabel = "RETRY",
                placeholder = "Message Zunox…",
                suggestions = listOf("Find music for my mood", "Build me a late-night playlist", "What should I listen to?"),
            )
    }

private enum class ZunoxMood {
    IDLE,
    HAPPY,
    LOVE,
    WINK,
    SURPRISE,
    PLAYING,
    THINKING,
    SAD,
    ANGRY,
    DIZZY,
    SLEEP,
}

@Composable
fun ZunoxAssistantScreen(
    navController: NavController,
    viewModel: ZunoxAssistantViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val playerConnection = LocalPlayerConnection.current
    val isPlayingFlow = remember(playerConnection) {
        playerConnection?.isPlaying ?: flowOf(false)
    }
    val isPlaying by isPlayingFlow.collectAsStateWithLifecycle(initialValue = false)
    val metadataFlow = remember(playerConnection) {
        playerConnection?.mediaMetadata ?: flowOf<MediaMetadata?>(null)
    }
    val currentMetadata by metadataFlow.collectAsStateWithLifecycle(initialValue = null)
    val musicContext = remember(currentMetadata, isPlaying) {
        currentMetadata?.let { metadata ->
            ZunoxMusicContext(
                title = metadata.title,
                artist = metadata.artists.joinToString(", ") { it.name }.ifBlank { "Unknown artist" },
                album = metadata.album?.title,
                isPlaying = isPlaying,
                durationSeconds = metadata.duration.takeIf { it > 0 },
                isPodcast = metadata.isPodcast,
            )
        }
    }
    val language = LocalConfiguration.current.locales[0]?.language.orEmpty()
    val copy = remember(language) { zunoxCopy(language) }

    val chatListState = rememberLazyListState()
    var draft by remember { mutableStateOf("") }
    var gestureMood by remember { mutableStateOf(ZunoxMood.IDLE) }
    var gestureToken by remember { mutableStateOf(0) }

    LaunchedEffect(gestureToken) {
        if (gestureToken > 0) {
            delay(2_400)
            gestureMood = ZunoxMood.IDLE
        }
    }

    LaunchedEffect(state.messages.size, state.isSending, state.error) {
        val itemCount = state.messages.size +
            (if (state.isSending) 1 else 0) +
            (if (state.error != null) 1 else 0)
        if (itemCount > 0) chatListState.animateScrollToItem(itemCount - 1)
    }

    val mood =
        when {
            state.isSending -> ZunoxMood.THINKING
            state.error != null -> ZunoxMood.SAD
            isPlaying -> ZunoxMood.PLAYING
            gestureMood != ZunoxMood.IDLE -> gestureMood
            else -> ZunoxMood.IDLE
        }

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .background(ZunoxBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
    ) {
        val compact = maxHeight < 700.dp
        val heroHeight = if (compact) 205.dp else 236.dp

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    // The player and floating navigation live above this screen.
                    // Keep the composer clear of both overlays on short phones.
                    .padding(bottom = 126.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ZunoxText,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "ZUNO AI",
                        color = ZunoxText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp,
                    )
                    Text(
                        copy.subtitle,
                        color = ZunoxAquaLight,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ZunoxAquaLight,
                    modifier = Modifier.size(22.dp),
                )
            }

            Box(
                modifier = Modifier.fillMaxWidth().height(heroHeight),
                contentAlignment = Alignment.Center,
            ) {
                ZunoxLiquidPet(
                    mood = mood,
                    onTap = {
                        gestureMood = when (gestureToken % 5) {
                            0 -> ZunoxMood.HAPPY
                            1 -> ZunoxMood.WINK
                            2 -> ZunoxMood.ANGRY
                            3 -> ZunoxMood.DIZZY
                            else -> ZunoxMood.SLEEP
                        }
                        gestureToken += 1
                    },
                    onDoubleTap = {
                        gestureMood = ZunoxMood.LOVE
                        gestureToken += 1
                    },
                    onLongPress = {
                        gestureMood = ZunoxMood.SURPRISE
                        gestureToken += 1
                    },
                    modifier = Modifier.fillMaxWidth().height(heroHeight).align(Alignment.Center),
                )
                Text(
                    text =
                        when (mood) {
                            ZunoxMood.THINKING -> copy.thinking
                            ZunoxMood.SAD -> copy.connectionIssue
                            ZunoxMood.PLAYING -> copy.playing
                            ZunoxMood.HAPPY,
                            ZunoxMood.LOVE,
                            ZunoxMood.WINK,
                            ZunoxMood.SURPRISE,
                            ZunoxMood.ANGRY,
                            ZunoxMood.DIZZY,
                            ZunoxMood.SLEEP -> copy.awake
                            ZunoxMood.IDLE -> copy.wake
                        },
                    color = ZunoxAquaLight,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp),
                )
            }

            Text(
                text = copy.tagline,
                color = ZunoxMuted,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 3.dp, bottom = 5.dp),
            )

            if (currentMetadata != null && playerConnection != null) {
                ZunoxNowPlayingCard(
                    metadata = currentMetadata!!,
                    isPlaying = isPlaying,
                    nowPlayingLabel = copy.nowPlaying,
                    pausedLabel = copy.paused,
                    onPrevious = playerConnection::seekToPrevious,
                    onTogglePlayback = {
                        // Use the same transport helper as ZUNO's player controls:
                        // it prepares idle players and restarts tracks that reached the end.
                        playerConnection.player.togglePlayPause()
                    },
                    onNext = playerConnection::seekToNext,
                    modifier = Modifier.padding(bottom = 7.dp),
                )
            }

            LazyColumn(
                state = chatListState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(vertical = 5.dp),
            ) {
                itemsIndexed(
                    items = state.messages,
                    key = { index, message -> "zunox-message-$index-${if (message.fromUser) "user" else "assistant"}" },
                ) { index, message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            color = if (message.fromUser) Color(0xFF123A45) else ZunoxSurface,
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomEnd = if (message.fromUser) 7.dp else 20.dp,
                                bottomStart = if (message.fromUser) 20.dp else 7.dp,
                            ),
                        ) {
                            Text(
                                text = if (index == 0 && !message.fromUser) copy.welcome else message.text,
                                color = ZunoxText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                            )
                        }
                    }
                }

                if (state.isSending) {
                    item(key = "zunox-thinking") {
                        Row(
                            modifier = Modifier.padding(start = 5.dp, top = 2.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = ZunoxAqua,
                                strokeWidth = 2.dp,
                            )
                            Text(
                                copy.thinking.lowercase().replaceFirstChar { it.uppercase() },
                                color = ZunoxAquaLight,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                state.error?.let { error ->
                    item(key = "zunox-error") {
                        Surface(
                            color = Color(0xFF321F25),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = error,
                                    color = Color(0xFFFFC4BD),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = { viewModel.retryLastMessage(musicContext) },
                                    enabled = !state.isSending,
                                ) {
                                    Text(copy.retryLabel, color = Color(0xFFFFD9D4))
                                }
                            }
                        }
                    }
                }
            }

            if (state.messages.size == 1 && !state.isSending) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                ) {
                    items(copy.suggestions) { suggestion ->
                        Surface(
                            color = ZunoxSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.clickable { viewModel.sendMessage(suggestion, musicContext) },
                        ) {
                            Text(
                                text = suggestion,
                                color = ZunoxAquaLight,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(ZunoxSurfaceRaised)
                        .padding(start = 15.dp, end = 7.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ZunoxText),
                    decorationBox = { inner ->
                        Box {
                            if (draft.isEmpty()) {
                                Text(
                                    copy.placeholder,
                                    color = ZunoxMuted,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            inner()
                        }
                    },
                )
                IconButton(
                    onClick = {
                        val message = draft.trim()
                        if (message.isNotEmpty() && !state.isSending) {
                            viewModel.sendMessage(message, musicContext)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank() && !state.isSending,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        Icons.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank() && !state.isSending) ZunoxAquaLight else ZunoxMuted,
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
        }
    }
}

@Composable
private fun ZunoxNowPlayingCard(
    metadata: MediaMetadata,
    isPlaying: Boolean,
    nowPlayingLabel: String,
    pausedLabel: String,
    onPrevious: () -> Unit,
    onTogglePlayback: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ZunoxSurface,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(ZunoxSurfaceRaised),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = ZunoxAquaLight,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    if (isPlaying) nowPlayingLabel else pausedLabel,
                    color = ZunoxAquaLight,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.8.sp,
                )
                Text(
                    metadata.title,
                    color = ZunoxText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    metadata.artists.joinToString(", ") { it.name }.ifBlank { metadata.album?.title.orEmpty() },
                    color = ZunoxMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous track",
                    tint = ZunoxText,
                    modifier = Modifier.size(21.dp),
                )
            }
            IconButton(onClick = onTogglePlayback, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = ZunoxAquaLight,
                    modifier = Modifier.size(23.dp),
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Rounded.SkipNext,
                    contentDescription = "Next track",
                    tint = ZunoxText,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

private const val ZunoxContourPoints = 180

private fun smoothZunoxContour(values: FloatArray, sigma: Float): FloatArray {
    if (sigma < 0.1f) return values
    val radius = kotlin.math.ceil(3f * sigma).toInt()
    val weights = FloatArray(radius * 2 + 1) { offset ->
        val distance = (offset - radius).toFloat()
        exp(-(distance * distance) / (2f * sigma * sigma))
    }
    val weightSum = weights.sum()
    return FloatArray(values.size) { index ->
        var sum = 0f
        for (offset in -radius..radius) {
            val wrapped = (index + offset + values.size) % values.size
            sum += values[wrapped] * weights[offset + radius]
        }
        sum / weightSum
    }
}

private fun buildZunoxContour(
    mean: Float,
    sigma: Float,
    shape: (Float) -> Float,
): FloatArray {
    val raw = FloatArray(ZunoxContourPoints) { index ->
        shape(index.toFloat() / ZunoxContourPoints * (Math.PI * 2.0).toFloat())
    }
    val smoothed = smoothZunoxContour(raw, sigma)
    val scale = mean * ZunoxContourPoints / smoothed.sum()
    return FloatArray(ZunoxContourPoints) { smoothed[it] * scale }
}

/**
 * These are the same four normalized contours in sade-bot.html:
 * soft ten-wave, smoothed pentagon, superellipse and eight-wave.
 */
private val ZunoxReferenceContours: List<FloatArray> by lazy {
    val twoPi = (Math.PI * 2.0).toFloat()
    val pentagon = 5
    val segment = twoPi / pentagon
    listOf(
        buildZunoxContour(mean = 1f, sigma = 0f) { angle ->
            1f + 0.1f * cos(10f * angle)
        },
        buildZunoxContour(mean = 1f, sigma = 5.5f) { angle ->
            val wrapped = ((angle + (Math.PI / 2.0).toFloat()) % segment + segment) % segment - segment / 2f
            cos((Math.PI / pentagon).toFloat()) / cos(wrapped)
        },
        buildZunoxContour(mean = 0.96f, sigma = 0f) { angle ->
            val x = abs(cos(angle)) / 0.74f
            val y = abs(sin(angle))
            (x.pow(3.2f) + y.pow(3.2f)).pow(-1f / 3.2f)
        },
        buildZunoxContour(mean = 1f, sigma = 0f) { angle ->
            1f + 0.14f * cos(8f * angle)
        },
    )
}

private data class ZunoxReferenceMode(
    val strength: Float,
    val speed: Float,
    val eyeWidth: Float,
    val eyeHeight: Float,
    val arc: Float,
    val lid: Float,
    val tilt: Float,
)

private fun zunoxReferenceMode(mood: ZunoxMood): ZunoxReferenceMode =
    when (mood) {
        ZunoxMood.IDLE -> ZunoxReferenceMode(0.45f, 0.6f, 1f, 1f, 0f, 0f, 0f)
        ZunoxMood.HAPPY -> ZunoxReferenceMode(0.8f, 1.3f, 1f, 1f, -1f, 0f, 0f)
        ZunoxMood.LOVE -> ZunoxReferenceMode(0.5f, 1f, 1.2f, 1.1f, 0f, 0f, 0f)
        ZunoxMood.WINK -> ZunoxReferenceMode(0.5f, 1f, 1f, 1f, 0f, 0f, 0f)
        ZunoxMood.SURPRISE -> ZunoxReferenceMode(0.6f, 2f, 1.3f, 1.25f, 0f, 0f, 0f)
        ZunoxMood.THINKING -> ZunoxReferenceMode(0.7f, 0.8f, 1f, 0.85f, 0f, 0.25f, -0.16f)
        ZunoxMood.PLAYING -> ZunoxReferenceMode(0.9f, 1.2f, 1f, 1f, 0f, 0f, 0f)
        ZunoxMood.SAD -> ZunoxReferenceMode(0.4f, 0.4f, 1f, 0.9f, 0f, 0.42f, -0.4f)
        ZunoxMood.ANGRY -> ZunoxReferenceMode(0.9f, 2.4f, 1.1f, 0.9f, 0f, 0.45f, 0.45f)
        ZunoxMood.DIZZY -> ZunoxReferenceMode(0.7f, 2.2f, 1.2f, 1f, 0f, 0f, 0f)
        ZunoxMood.SLEEP -> ZunoxReferenceMode(0.2f, 0.25f, 1f, 1f, 1f, 0f, 0f)
    }

@Composable
private fun ZunoxLiquidPet(
    mood: ZunoxMood,
    onTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Unlike the earlier 0..2π timer, this is an elapsed-time clock. The HTML
    // shape index and rotation therefore never jump back to their first frame.
    val transition = rememberInfiniteTransition(label = "zunox-reference-clock")
    val elapsedSeconds by transition.animateFloat(
        initialValue = 0f,
        targetValue = 10_000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_000_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zunox-elapsed-seconds",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zunox-breathe",
    )
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnDoubleTap by rememberUpdatedState(onDoubleTap)
    val currentOnLongPress by rememberUpdatedState(onLongPress)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onTap = { currentOnTap() },
                onDoubleTap = { currentOnDoubleTap() },
                onLongPress = { currentOnLongPress() },
            )
        },
    ) {
        val reference = zunoxReferenceMode(mood)
        val time = elapsedSeconds
        val speed = reference.speed

        // The standalone HTML sizes its creature from the viewport width. The
        // previous Compose version sized it from the short hero-box height,
        // shrinking the mascot to a small orb. Keep the same ~54% screen-width
        // silhouette while still respecting compact phone heights.
        val radius = minOf(size.width * 0.27f, size.height * 0.43f) * breathe
        val center = Offset(
            x = size.width / 2f + sin(time * 0.65f) * radius * 0.025f,
            y = size.height / 2f + sin(time * 2.1f) * radius * 0.025f,
        )

        val contours = ZunoxReferenceContours
        val accumulated = time * speed
        val shapeStep = floor(accumulated / 0.8f).toInt()
        val local = accumulated - shapeStep * 0.8f
        val morph = if (local < 0.55f) {
            val x = local / 0.55f
            (1f + 2.1f * (x - 1f).pow(3) + 1.1f * (x - 1f).pow(2)).coerceIn(0f, 1f)
        } else {
            1f
        }
        val shapeA = contours[((shapeStep % 4) + 4) % 4]
        val shapeB = contours[(((shapeStep + 1) % 4) + 4) % 4]
        val rotation = time * speed * 0.9f +
            if (mood == ZunoxMood.THINKING) time * 0.08f else 0f

        val bodyColor = when (mood) {
            ZunoxMood.LOVE -> Color(0xFFFF6FA5)
            ZunoxMood.ANGRY -> Color(0xFFFF5A52)
            ZunoxMood.SAD -> Color(0xFF5B8CFF)
            else -> Color(0xFF14C9BB)
        }
        val pulse = if (mood == ZunoxMood.PLAYING) (sin(time * Math.PI.toFloat() * 2f) + 1f) * 0.5f else 0f
        val bodyPulse = 1f + pulse * 0.055f
        val stretchX = when (mood) {
            ZunoxMood.ANGRY -> sin(time * 38f) * 0.05f
            ZunoxMood.DIZZY -> cos(time * 4f) * 0.16f
            else -> sin(time * 0.7f) * 0.018f
        }
        val stretchY = when (mood) {
            ZunoxMood.HAPPY -> -abs(sin(time * 6f)) * 0.07f
            ZunoxMood.SAD -> 0.045f
            ZunoxMood.SLEEP -> sin(time * 1.2f) * 0.025f
            else -> -stretchX * 0.5f
        }

        val path = Path()
        for (index in 0 until ZunoxContourPoints) {
            val angle = index.toFloat() / ZunoxContourPoints * (Math.PI * 2.0).toFloat()
            val contour = shapeA[index] + (shapeB[index] - shapeA[index]) * morph
            val radiusAtPoint = radius * (
                1f + (contour - 1f) * reference.strength + pulse * 0.04f
            ) * bodyPulse
            val rotatedAngle = angle + rotation + (shapeStep + morph) * 0.55f
            val x = center.x + cos(rotatedAngle) * radiusAtPoint * (1f + stretchX)
            val y = center.y + sin(rotatedAngle) * radiusAtPoint * (1f + stretchY)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        // The supplied bot has a solid turquoise/pink/blue/red body and a soft
        // white specular reflection. It is not the dark blue-gradient sphere
        // and dark-pupil face from the previous implementation.
        drawPath(path = path, color = bodyColor)
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.15f), Color.Transparent),
                center = Offset(center.x - radius * 0.34f, center.y - radius * 0.43f),
                radius = radius * 0.95f,
            ),
        )

        // Original face geometry: two white, orbiting oval/arc eyes. Mood values
        // use the exact eye proportions and arc/lid parameters from MODES in HTML.
        val blinkCycle = time % 3.7f
        val blink = if (blinkCycle in 3.15f..3.34f) {
            val blinkT = (blinkCycle - 3.15f) / 0.19f
            if (blinkT < 0.5f) 1f - blinkT * 1.72f else 0.14f + (blinkT - 0.5f) * 1.72f
        } else {
            1f
        }
        val gaze = when (mood) {
            ZunoxMood.THINKING -> Offset(0.30f, -0.28f)
            ZunoxMood.SAD -> Offset(0f, 0.18f)
            ZunoxMood.SLEEP -> Offset(0f, 0.14f)
            ZunoxMood.ANGRY -> Offset(0f, 0.02f)
            else -> Offset(sin(time * 0.8f) * 0.36f, sin(time * 0.4f) * 0.04f)
        }
        val eyeColor = Color.White

        for (eyeIndex in 0..1) {
            val side = if (eyeIndex == 0) -1f else 1f
            val ex = side * 0.28f + gaze.x * 0.65f
            val width = radius * 0.29f * reference.eyeWidth *
                kotlin.math.sqrt(max(0.25f, 1f - ex * ex * 0.95f))
            val height = max(width * 0.25f, radius * 0.56f * reference.eyeHeight * blink)
            val arc = if (mood == ZunoxMood.WINK && eyeIndex == 1) -1f else reference.arc
            val absArc = abs(arc)
            val eyeCenter = Offset(
                x = center.x + ex * radius,
                y = center.y + (gaze.y * 0.7f - 0.07f) * radius,
            )
            val eyePath = Path()
            when {
                mood == ZunoxMood.LOVE -> {
                    val heartSize = width * (0.74f + max(0f, sin(time * 12f)) * 0.12f)
                    eyePath.moveTo(eyeCenter.x, eyeCenter.y + heartSize * 0.8f)
                    eyePath.cubicTo(
                        eyeCenter.x - heartSize * 1.5f, eyeCenter.y - heartSize * 0.1f,
                        eyeCenter.x - heartSize * 0.7f, eyeCenter.y - heartSize * 1.1f,
                        eyeCenter.x, eyeCenter.y - heartSize * 0.35f,
                    )
                    eyePath.cubicTo(
                        eyeCenter.x + heartSize * 0.7f, eyeCenter.y - heartSize * 1.1f,
                        eyeCenter.x + heartSize * 1.5f, eyeCenter.y - heartSize * 0.1f,
                        eyeCenter.x, eyeCenter.y + heartSize * 0.8f,
                    )
                    eyePath.close()
                    drawPath(eyePath, color = eyeColor)
                }
                mood == ZunoxMood.DIZZY -> {
                    for (step in 0..45) {
                        val a = step / 45f * (Math.PI * 3.2).toFloat() + time * 9f * if (eyeIndex == 0) -1f else 1f
                        val r = step / 45f * width * 0.42f
                        val point = Offset(eyeCenter.x + cos(a.toFloat()) * r, eyeCenter.y + sin(a.toFloat()) * r)
                        if (step == 0) eyePath.moveTo(point.x, point.y) else eyePath.lineTo(point.x, point.y)
                    }
                    drawPath(eyePath, color = eyeColor, style = Stroke(width = radius * 0.05f))
                }
                absArc < 0.5f -> {
                    val f = 1f - absArc * 2f
                    val half = max(0f, height - width) / 2f * f
                    eyePath.moveTo(eyeCenter.x, eyeCenter.y - half)
                    eyePath.lineTo(eyeCenter.x, eyeCenter.y + half + 0.01f)
                    drawPath(
                        eyePath,
                        color = eyeColor,
                        style = Stroke(width = minOf(width, height) * (1f - absArc * 1.1f)),
                    )
                }
                else -> {
                    val f = absArc * 2f - 1f
                    val half = width * 0.6f * f
                    val up = if (arc < 0f) -1f else 1f
                    eyePath.moveTo(eyeCenter.x - half, eyeCenter.y - up * radius * 0.05f * f)
                    eyePath.quadraticTo(
                        eyeCenter.x,
                        eyeCenter.y + up * radius * 0.18f * f,
                        eyeCenter.x + half,
                        eyeCenter.y - up * radius * 0.05f * f,
                    )
                    drawPath(
                        eyePath,
                        color = eyeColor,
                        style = Stroke(width = radius * (0.13f - 0.03f * f)),
                    )
                }
            }

            if (mood == ZunoxMood.ANGRY) {
                val brow = Path().apply {
                    moveTo(eyeCenter.x - width * 0.58f, eyeCenter.y - height * 0.72f)
                    lineTo(eyeCenter.x + width * 0.56f, eyeCenter.y - height * 0.42f)
                }
                drawPath(brow, color = eyeColor, style = Stroke(width = radius * 0.035f))
            }
        }

        if (mood == ZunoxMood.SAD) {
            drawCircle(
                color = Color(0xFF8FD8FF),
                radius = radius * 0.045f,
                center = Offset(center.x + radius * 0.28f, center.y + radius * 0.44f),
            )
        }
        if (mood == ZunoxMood.LOVE) {
            repeat(5) { index ->
                val offsetX = listOf(-0.7f, 0.65f, -0.25f, 0.95f, 0.2f)[index]
                val floatY = (time * 0.45f + index * 0.2f) % 1.2f
                val heartSize = radius * 0.10f
                val heartPath = Path().apply {
                    moveTo(center.x + offsetX * radius, center.y - radius * (0.88f + floatY))
                    cubicTo(
                        center.x + offsetX * radius - heartSize * 1.5f, center.y - radius * (0.88f + floatY) - heartSize * 0.8f,
                        center.x + offsetX * radius - heartSize * 0.7f, center.y - radius * (0.88f + floatY) - heartSize * 1.3f,
                        center.x + offsetX * radius, center.y - radius * (0.88f + floatY) - heartSize * 0.5f,
                    )
                    cubicTo(
                        center.x + offsetX * radius + heartSize * 0.7f, center.y - radius * (0.88f + floatY) - heartSize * 1.3f,
                        center.x + offsetX * radius + heartSize * 1.5f, center.y - radius * (0.88f + floatY) - heartSize * 0.8f,
                        center.x + offsetX * radius, center.y - radius * (0.88f + floatY),
                    )
                }
                drawPath(heartPath, color = Color(0xFFFF6FA5).copy(alpha = 0.85f))
            }
        }
    }
}
