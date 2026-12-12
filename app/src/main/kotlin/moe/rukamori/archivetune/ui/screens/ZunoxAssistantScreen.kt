/*
 * ZUNO — Zunox assistant surface
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import moe.rukamori.archivetune.LocalPlayerConnection
import moe.rukamori.archivetune.branding.ZunoBrandColors
import moe.rukamori.archivetune.models.MediaMetadata
import moe.rukamori.archivetune.extensions.togglePlayPause
import moe.rukamori.archivetune.viewmodels.ZunoxAssistantViewModel
import moe.rukamori.archivetune.viewmodels.ZunoxMusicContext

private val ZunoxBackground = ZunoBrandColors.Canvas
private val ZunoxSurface = ZunoBrandColors.Surface
private val ZunoxSurfaceRaised = ZunoBrandColors.SurfaceRaised
private const val ZunoxMaxDraftLength = 4_000
private val ZunoxAqua = ZunoBrandColors.Aqua
private val ZunoxAquaLight = ZunoBrandColors.AquaBright
private val ZunoxText = ZunoBrandColors.TextPrimary
private val ZunoxMuted = ZunoBrandColors.TextSecondary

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
    WORK,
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

    val sendDraft = {
        val message = draft.trim()
        if (message.isNotEmpty() && !state.isSending) {
            viewModel.sendMessage(message, musicContext)
            draft = ""
        }
    }
    var gestureMood by remember { mutableStateOf(ZunoxMood.IDLE) }
    var gestureToken by remember { mutableStateOf(0) }

    LaunchedEffect(gestureToken) {
        if (gestureToken > 0) {
            val duration = when (gestureMood) {
                ZunoxMood.HAPPY -> 2_400L
                ZunoxMood.SURPRISE -> 1_400L
                ZunoxMood.LOVE -> 3_000L
                ZunoxMood.WINK -> 1_300L
                ZunoxMood.SAD -> 3_000L
                ZunoxMood.ANGRY -> 2_600L
                ZunoxMood.DIZZY -> 2_800L
                ZunoxMood.SLEEP, ZunoxMood.WORK -> 0L
                else -> 2_400L
            }
            if (duration > 0L) {
                delay(duration)
                gestureMood = ZunoxMood.IDLE
            }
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
            gestureMood != ZunoxMood.IDLE -> gestureMood
            isPlaying -> ZunoxMood.PLAYING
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
                    gestureToken = gestureToken,
                    onGesture = { nextMood ->
                        gestureMood = nextMood
                        gestureToken += 1
                    },
                    modifier = Modifier.fillMaxWidth().height(heroHeight).align(Alignment.Center),
                )
                Text(
                    text =
                        when (mood) {
                            ZunoxMood.THINKING, ZunoxMood.WORK -> copy.thinking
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
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (message.fromUser) ZunoxAqua.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.07f),
                            ),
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
                            border = androidx.compose.foundation.BorderStroke(1.dp, ZunoxAqua.copy(alpha = 0.14f)),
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
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ZunoxSurfaceRaised.copy(alpha = 0.98f),
                                    Color(0xFF10212A),
                                ),
                            ),
                        )
                        .border(1.dp, ZunoxAqua.copy(alpha = 0.22f), RoundedCornerShape(22.dp))
                        .padding(start = 15.dp, end = 7.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it.take(ZunoxMaxDraftLength) },
                    modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendDraft() }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = ZunoxText,
                        lineHeight = 20.sp,
                    ),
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
                    onClick = sendDraft,
                    enabled = draft.isNotBlank() && !state.isSending,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (draft.isNotBlank() && !state.isSending) Color(0xFF4EDBD2) else Color(0xFF263840),
                            RoundedCornerShape(16.dp),
                        ),
                ) {
                    Icon(
                        Icons.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank() && !state.isSending) Color(0xFF062126) else ZunoxMuted,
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

/** The exact four normalized contours used by sade-bot.html. */
private val ZunoxReferenceContours: List<FloatArray> by lazy {
    val twoPi = (Math.PI * 2.0).toFloat()
    val sides = 5
    val segment = twoPi / sides
    listOf(
        buildZunoxContour(mean = 1f, sigma = 0f) { angle ->
            1f + 0.1f * cos(10f * angle)
        },
        buildZunoxContour(mean = 1f, sigma = 5.5f) { angle ->
            val wrapped = ((angle + (Math.PI / 2.0).toFloat()) % segment + segment) % segment - segment / 2f
            cos((Math.PI / sides).toFloat()) / cos(wrapped)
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
        ZunoxMood.WORK -> ZunoxReferenceMode(1f, 1f, 1.05f, 0.75f, 0f, 0.2f, 0f)
    }

private class ZunoxSpring(
    initial: Float,
    private val stiffness: Float,
    private val damping: Float,
) {
    var value = initial
    var velocity = 0f
    var target = initial

    fun step(frameScale: Float) {
        velocity = (velocity + (target - value) * stiffness * frameScale) *
            damping.pow(frameScale)
        value += velocity * frameScale
    }
}

private data class ZunoxParticle(
    val heart: Boolean,
    val x: Float,
    var y: Float,
    var velocityY: Float,
    var life: Float,
    val gravity: Float,
)

private class ZunoxPetMotion {
    val gx = ZunoxSpring(-0.36f, 0.16f, 0.68f)
    val gy = ZunoxSpring(-0.04f, 0.16f, 0.68f)
    val bx = ZunoxSpring(0f, 0.035f, 0.82f)
    val by = ZunoxSpring(0f, 0.07f, 0.78f)
    val q = ZunoxSpring(0f, 0.14f, 0.82f)
    val amp = ZunoxSpring(0.45f, 0.03f, 0.75f)
    val arc = ZunoxSpring(0f, 0.12f, 0.68f)
    val lid = ZunoxSpring(0f, 0.12f, 0.7f)
    val angle = ZunoxSpring(0f, 0.1f, 0.7f)
    val rotation = ZunoxSpring(0f, 0.1f, 0.78f)
    val eyeWidth = ZunoxSpring(1f, 0.15f, 0.7f)
    val eyeHeight = ZunoxSpring(1f, 0.15f, 0.7f)
    val tilt = ZunoxSpring(0f, 0.08f, 0.75f)

    var time = 0f
        private set
    var shapeClock = 0f
        private set
    var contourRotation = 0f
        private set
    var modeAge = 0f
        private set
    var activeMood = ZunoxMood.IDLE
        private set
    private var activeGestureToken = -1
    var bodyRgb = floatArrayOf(20f, 201f, 187f)
        private set
    var pulse = 0f
        private set
    var nextBeat = 0.5f
    var blinkAtMs = 2_000f
    var pokeAngle = 0f
    var pokeStrength = 0f
    var pokeTime = 0f
    var hold = 0f
    var pressActive = false
    var pressMove = 0f
    var lastPointer = Offset.Zero
    var touchX = 0f
    var touchY = 0f
    var touchUntil = -1f
    var nextGlance = 0f
    val particles = mutableListOf<ZunoxParticle>()
    private val recentTaps = mutableListOf<Float>()

    fun advance(deltaSeconds: Float, mood: ZunoxMood, gestureToken: Int) {
        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        val frameScale = dt * 60f
        time += dt
        val currentReference = zunoxReferenceMode(mood)
        shapeClock += dt * currentReference.speed
        contourRotation += dt * currentReference.speed * 0.9f +
            if (mood == ZunoxMood.WORK) dt * 1.2f else 0f
        if (mood != activeMood || gestureToken != activeGestureToken) {
            activeMood = mood
            activeGestureToken = gestureToken
            modeAge = 0f
            q.velocity += if (mood == ZunoxMood.SURPRISE) 0.12f else 0.05f
            particles.clear()
            if (mood == ZunoxMood.LOVE) {
                val positions = floatArrayOf(-0.7f, 0.65f, -0.25f, 0.95f, 0.2f)
                positions.forEachIndexed { index, x ->
                    particles += ZunoxParticle(
                        heart = true,
                        x = x,
                        y = -0.95f,
                        velocityY = -0.55f,
                        life = 1f + index * 0.2f,
                        gravity = 0f,
                    )
                }
            }
        } else {
            modeAge += dt
        }

        if (time >= nextGlance) {
            val glance = arrayOf(
                -0.36f to -0.04f,
                0f to 0f,
                0.36f to -0.04f,
                0f to -0.18f,
            )[Random.nextInt(4)]
            gx.target = glance.first
            gy.target = glance.second
            nextGlance = time + 1.4f + Random.nextFloat() * 2.6f
        }

        if (time < touchUntil) {
            gx.target = touchX
            gy.target = touchY
            nextGlance = touchUntil
        }
        if (mood == ZunoxMood.THINKING) {
            gx.target = 0.3f
            gy.target = -0.28f
        }
        if (mood == ZunoxMood.WORK) {
            gx.target = if (floor(time * 1.8f).toInt() % 2 != 0) 0.25f else -0.25f
            gy.target = 0.05f
        }
        if (mood == ZunoxMood.SLEEP) {
            gx.target = 0f
            gy.target = 0.14f
        }

        bx.target = gx.value * 0.22f
        by.target = sin(time * if (mood == ZunoxMood.SLEEP) 1.2f else 2.1f) * 0.025f +
            gy.value * 0.12f

        if (mood == ZunoxMood.HAPPY) {
            by.target = -abs(sin(modeAge * 6f)) * 0.42f
        }

        pulse *= 0.88f.pow(frameScale)
        if (mood == ZunoxMood.PLAYING && time >= nextBeat) {
            pulse = 1f
            nextBeat = time + 0.5f
        }
        if (mood == ZunoxMood.PLAYING) {
            by.target = -pulse * 0.16f
            bx.target = sin(time * Math.PI.toFloat() * 2f) * 0.16f
        }
        if (mood == ZunoxMood.SURPRISE && modeAge < 0.16f) {
            by.target = 0.16f
            q.velocity -= 0.012f * frameScale
        } else if (mood == ZunoxMood.SURPRISE && modeAge < 0.5f) {
            by.target = -0.4f
        }
        if (mood == ZunoxMood.WINK) by.target = -0.08f
        if (mood == ZunoxMood.LOVE) {
            val beat = modeAge % 1f
            if (beat < 0.1f || beat in 0.22f..0.3f) q.velocity += 0.012f * frameScale
        }
        if (mood == ZunoxMood.SAD) {
            by.target = 0.2f
            gy.target = 0.18f
        }
        if (mood == ZunoxMood.ANGRY) {
            bx.target = sin(time * 38f) * 0.05f
            gx.target = 0f
            gy.target = 0.02f
        }
        if (mood == ZunoxMood.DIZZY) {
            gx.target = cos(time * 8f) * 0.22f
            gy.target = sin(time * 8f) * 0.16f
            bx.target = cos(time * 4f) * 0.2f
        }

        rotation.target = when (mood) {
            ZunoxMood.WINK -> 0.22f
            ZunoxMood.DIZZY -> sin(time * 4f) * 0.3f
            ZunoxMood.THINKING -> 0.14f
            else -> gx.value * 0.12f
        }
        val reference = zunoxReferenceMode(mood)
        arc.target = reference.arc
        lid.target = reference.lid
        angle.target = reference.tilt
        amp.target = reference.strength + if (mood == ZunoxMood.PLAYING) pulse * 0.4f else 0f
        eyeWidth.target = reference.eyeWidth
        eyeHeight.target = reference.eyeHeight
        tilt.target = reference.arc

        hold += ((if (pressActive && pressMove < 20f) 1f else 0f) - hold) *
            minOf(0.12f * frameScale, 1f)
        pokeStrength *= 0.94f.pow(frameScale)
        pokeTime += 0.4f * frameScale

        listOf(gx, gy, bx, by, q, amp, arc, lid, angle, rotation, eyeWidth, eyeHeight, tilt)
            .forEach { it.step(frameScale) }

        val tint = when (mood) {
            ZunoxMood.LOVE -> intArrayOf(0xFF, 0x6F, 0xA5)
            ZunoxMood.ANGRY -> intArrayOf(0xFF, 0x5A, 0x52)
            ZunoxMood.SAD -> intArrayOf(0x5B, 0x8C, 0xFF)
            else -> intArrayOf(0x14, 0xC9, 0xBB)
        }
        val blend = minOf(0.34f * frameScale, 1f)
        bodyRgb = FloatArray(3) { index ->
            bodyRgb[index] + (tint[index].toFloat() - bodyRgb[index]) * blend
        }

        val nowMs = time * 1_000f
        if (nowMs > blinkAtMs + 180f) {
            blinkAtMs = nowMs + if (Random.nextFloat() < 0.2f) 120f else 2_000f + Random.nextFloat() * 3_000f
        }

        if (mood == ZunoxMood.SAD && Random.nextFloat() < 0.07f * frameScale) {
            particles += ZunoxParticle(
                heart = false,
                x = if (Random.nextBoolean()) -0.28f else 0.28f,
                y = 0.3f,
                velocityY = 0.3f,
                life = 1f,
                gravity = 2.4f,
            )
        }
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()
            particle.life -= dt * 0.7f
            if (particle.life <= 0f) {
                iterator.remove()
            } else if (particle.life <= 1f) {
                particle.velocityY += particle.gravity * dt
                particle.y += particle.velocityY * dt
            }
        }
    }

    fun beginPointer(point: Offset, width: Float, height: Float, mood: ZunoxMood, insetPx: Float): Boolean {
        if (mood == ZunoxMood.SLEEP) return false
        updateAim(point, width, height, insetPx)
        pressActive = sqrt(touchX * touchX + touchY * touchY) * 2.2f < 1.1f
        pressMove = 0f
        lastPointer = point
        pokeAngle = atan2(touchY, touchX)
        pokeStrength = 0.16f
        pokeTime = 0f
        return true
    }

    fun movePointer(point: Offset, width: Float, height: Float, insetPx: Float, dragThresholdPx: Float): Boolean {
        pressMove += (point - lastPointer).getDistance()
        lastPointer = point
        updateAim(point, width, height, insetPx)
        return pressActive && pressMove > dragThresholdPx
    }

    private fun updateAim(point: Offset, width: Float, height: Float, insetPx: Float) {
        val radius = ((width + insetPx) * 0.27f).coerceAtLeast(1f)
        touchX = ((point.x - width / 2f) / (radius * 2.2f)).coerceIn(-0.45f, 0.45f)
        touchY = ((point.y - height / 2f) / (radius * 2.2f)).coerceIn(-0.35f, 0.35f)
        touchUntil = time + 1.6f
    }

    fun finishPointer(durationMs: Long): ZunoxMood? {
        val wasPress = pressActive
        pressActive = false
        if (!wasPress || pressMove >= 20f) return null
        if (durationMs > 450L) {
            q.velocity += 0.22f
            return ZunoxMood.SURPRISE
        }
        recentTaps.removeAll { time - it > 1.5f }
        recentTaps += time
        return when {
            recentTaps.size >= 6 -> ZunoxMood.ANGRY
            recentTaps.size >= 4 -> ZunoxMood.DIZZY
            recentTaps.size == 2 -> ZunoxMood.LOVE
            else -> listOf(ZunoxMood.SURPRISE, ZunoxMood.HAPPY, ZunoxMood.WINK)[Random.nextInt(3)]
        }
    }

    fun cancelPointer() {
        pressActive = false
    }
}

@Composable
private fun ZunoxLiquidPet(
    mood: ZunoxMood,
    gestureToken: Int,
    onGesture: (ZunoxMood) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = remember { ZunoxPetMotion() }
    val currentMood by rememberUpdatedState(mood)
    val currentGestureToken by rememberUpdatedState(gestureToken)
    val currentOnGesture by rememberUpdatedState(onGesture)
    var animationFrame by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        var previousFrame = 0L
        while (true) {
            withFrameNanos { frameTime ->
                val delta = if (previousFrame == 0L) 1f / 60f
                else ((frameTime - previousFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
                previousFrame = frameTime
                motion.advance(delta, currentMood, currentGestureToken)
                animationFrame += 1L
            }
        }
    }

    val density = LocalDensity.current.density
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val startedAt = down.uptimeMillis
                val tracking = motion.beginPointer(
                    down.position,
                    size.width.toFloat(),
                    size.height.toFloat(),
                    currentMood,
                    36f * density,
                )
                if (!tracking) {
                    currentOnGesture(ZunoxMood.SURPRISE)
                } else {
                    var released = false
                    var dragMoodSent = false
                    while (!released) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.position != motion.lastPointer) {
                            val dragged = motion.movePointer(
                                change.position,
                                size.width.toFloat(),
                                size.height.toFloat(),
                                36f * density,
                                200f * density,
                            )
                            if (dragged && !dragMoodSent && currentMood != ZunoxMood.LOVE) {
                                dragMoodSent = true
                                currentOnGesture(ZunoxMood.LOVE)
                            }
                        }
                        if (!change.pressed) {
                            motion.finishPointer(change.uptimeMillis - startedAt)?.let(currentOnGesture)
                            released = true
                        }
                        change.consume()
                    }
                    if (!released) motion.cancelPointer()
                }
            }
        },
    ) {
        // Reading this frame counter invalidates only the pet drawing, not the chat list.
        if (animationFrame < 0L) return@Canvas
        val time = motion.time
        val reference = zunoxReferenceMode(mood)
        val radius = (size.width + 36f * density) * 0.27f
        val center = Offset(
            size.width / 2f + motion.bx.value * radius,
            size.height / 2f + motion.by.value * radius,
        )
        val particleOrigin = Offset(size.width / 2f, size.height / 2f)
        val contours = ZunoxReferenceContours
        val accumulated = motion.shapeClock
        val shapeStep = floor(accumulated / 0.8f).toInt()
        val local = accumulated - shapeStep * 0.8f
        val transition = if (local < 0.55f) {
            val x = local / 0.55f
            (1f + 2.1f * (x - 1f).pow(3) + 1.1f * (x - 1f).pow(2)).coerceIn(0f, 1f)
        } else {
            1f
        }
        val shapeA = contours[((shapeStep % 4) + 4) % 4]
        val shapeB = contours[(((shapeStep + 1) % 4) + 4) % 4]
        val rotation = motion.contourRotation

        val path = Path()
        for (index in 0 until ZunoxContourPoints) {
            val angle = index.toFloat() / ZunoxContourPoints * (Math.PI * 2.0).toFloat()
            val contour = shapeA[index] + (shapeB[index] - shapeA[index]) * transition
            val rotatedAngle = angle + rotation + (shapeStep + minOf(transition, 1f)) * 0.55f
            val gap = atan2(
                sin(rotatedAngle - motion.pokeAngle),
                cos(rotatedAngle - motion.pokeAngle),
            )
            val pointRadius = radius * (
                1f + (contour - 1f) * motion.amp.value -
                    motion.pokeStrength * cos(motion.pokeTime) * exp(-gap * gap * 5f)
                )
            val x = cos(rotatedAngle) * pointRadius
            val y = sin(rotatedAngle) * pointRadius
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        val stretch = -motion.hold * 0.18f + motion.q.value +
            (motion.by.velocity * 1.6f).coerceIn(-0.12f, 0.12f)
        val bodyColor = Color(
            red = motion.bodyRgb[0] / 255f,
            green = motion.bodyRgb[1] / 255f,
            blue = motion.bodyRgb[2] / 255f,
        )
        val blinkMs = time * 1_000f
        val blinkProgress = ((blinkMs - motion.blinkAtMs) / 180f).coerceIn(0f, 1f)
        val eyeOpen = if (blinkMs > motion.blinkAtMs) {
            1f - sin(blinkProgress * Math.PI.toFloat()) * 0.92f
        } else {
            1f
        }

        withTransform({
            translate(center.x, center.y + motion.hold * radius * 0.18f)
            rotate(motion.rotation.value * 0.5f * 57.29578f, pivot = Offset.Zero)
            scale(1f - stretch, 1f + stretch, pivot = Offset.Zero)
        }) {
            drawPath(path, color = bodyColor)
            clipPath(path) {
                for (eyeIndex in 0..1) {
                val side = if (eyeIndex == 0) -1f else 1f
                val eyeX = side * 0.28f + motion.gx.value.coerceIn(-0.4f, 0.4f) * 0.65f
                val width = radius * 0.29f * motion.eyeWidth.value *
                    kotlin.math.sqrt(max(0.25f, 1f - eyeX * eyeX * 0.95f))
                val height = max(width * 0.25f, radius * 0.56f * motion.eyeHeight.value * eyeOpen)
                val arc = (if (mood == ZunoxMood.WINK && eyeIndex == 1) -1f else motion.arc.value)
                    .coerceIn(-1f, 1f)
                val absoluteArc = abs(arc)
                val eyeCenter = Offset(eyeX * radius, (motion.gy.value * 0.7f - 0.07f) * radius)

                val drawEye: () -> Unit = {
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
                            drawPath(eyePath, color = Color.White)
                        }
                        mood == ZunoxMood.DIZZY -> {
                            var angle = 0f
                            while (angle < 14f) {
                                val spiralRadius = angle * radius * 0.013f
                                val spiralAngle = angle + time * 9f * if (eyeIndex == 0) -1f else 1f
                                eyePath.lineTo(cos(spiralAngle) * spiralRadius, sin(spiralAngle) * spiralRadius)
                                angle += 0.3f
                            }
                            drawPath(eyePath, color = Color.White, style = Stroke(width = radius * 0.05f, cap = StrokeCap.Round))
                        }
                        absoluteArc < 0.5f -> {
                            val factor = 1f - absoluteArc * 2f
                            val half = max(0f, height - width) / 2f * factor
                            eyePath.moveTo(eyeCenter.x, eyeCenter.y - half)
                            eyePath.lineTo(eyeCenter.x, eyeCenter.y + half + 0.01f)
                            drawPath(
                                eyePath,
                                color = Color.White,
                                style = Stroke(width = minOf(width, height) * (1f - absoluteArc * 1.1f), cap = StrokeCap.Round),
                            )
                        }
                        else -> {
                            val factor = absoluteArc * 2f - 1f
                            val half = width * 0.6f * factor
                            val up = if (arc < 0f) -1f else 1f
                            eyePath.moveTo(
                                eyeCenter.x - half - 0.01f,
                                eyeCenter.y - up * radius * 0.05f * factor,
                            )
                            eyePath.quadraticTo(
                                eyeCenter.x,
                                eyeCenter.y + up * radius * 0.18f * factor,
                                eyeCenter.x + half,
                                eyeCenter.y - up * radius * 0.05f * factor,
                            )
                            drawPath(
                                eyePath,
                                color = Color.White,
                                style = Stroke(width = radius * (0.13f - 0.03f * factor), cap = StrokeCap.Round),
                            )
                        }
                    }
                }

                if (motion.lid.value > 0.02f && absoluteArc < 0.3f) {
                    val clipTilt = motion.angle.value * (if (eyeIndex == 1) -1f else 1f) * 57.29578f
                    withTransform({ rotate(clipTilt, pivot = eyeCenter) }) {
                        clipRect(
                            left = eyeCenter.x - radius,
                            top = eyeCenter.y - height / 2f + height * motion.lid.value,
                            right = eyeCenter.x + radius,
                            bottom = eyeCenter.y - height / 2f + height * motion.lid.value + radius * 2f,
                        ) {
                            withTransform({ rotate(-clipTilt, pivot = eyeCenter) }) {
                                drawEye()
                            }
                        }
                    }
                } else {
                    drawEye()
                }
                }
            }
        }

        motion.particles.forEach { particle ->
            val alpha = particle.life.coerceIn(0f, 1f)
            if (particle.heart) {
                val heartSize = radius * 0.2f
                val heartPath = Path().apply {
                    moveTo(particleOrigin.x + particle.x * radius, particleOrigin.y + particle.y * radius + heartSize * 0.8f)
                    cubicTo(
                        particleOrigin.x + particle.x * radius - heartSize * 1.5f,
                        particleOrigin.y + particle.y * radius - heartSize * 0.1f,
                        particleOrigin.x + particle.x * radius - heartSize * 0.7f,
                        particleOrigin.y + particle.y * radius - heartSize * 1.1f,
                        particleOrigin.x + particle.x * radius,
                        particleOrigin.y + particle.y * radius - heartSize * 0.35f,
                    )
                    cubicTo(
                        particleOrigin.x + particle.x * radius + heartSize * 0.7f,
                        particleOrigin.y + particle.y * radius - heartSize * 1.1f,
                        particleOrigin.x + particle.x * radius + heartSize * 1.5f,
                        particleOrigin.y + particle.y * radius - heartSize * 0.1f,
                        particleOrigin.x + particle.x * radius,
                        particleOrigin.y + particle.y * radius + heartSize * 0.8f,
                    )
                    close()
                }
                drawPath(heartPath, color = Color(0xFFFF6FA5).copy(alpha = alpha))
            } else {
                drawOval(
                    color = Color(0xFF8FD8FF).copy(alpha = alpha),
                    topLeft = Offset(
                        particleOrigin.x + particle.x * radius - radius * 0.045f,
                        particleOrigin.y + particle.y * radius - radius * 0.065f,
                    ),
                    size = Size(radius * 0.09f, radius * 0.13f),
                )
            }
        }
    }
}
