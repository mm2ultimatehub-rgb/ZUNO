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
        val heroHeight = if (compact) 154.dp else 198.dp
        val petSize = if (compact) 142.dp else 178.dp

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
                    modifier = Modifier.size(petSize).align(Alignment.Center).offset(y = (-6).dp),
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

@Composable
private fun ZunoxLiquidPet(
    mood: ZunoxMood,
    onTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "zunox-liquid-pet")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == ZunoxMood.PLAYING) 1500 else 3900,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zunox-phase",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.035f,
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
        val center = Offset(size.width / 2f, size.height / 2f)
        val base = size.minDimension * 0.355f * breathe
        val time = phase
        val moodSpeed = when (mood) {
            ZunoxMood.ANGRY, ZunoxMood.DIZZY -> 2.4f
            ZunoxMood.PLAYING -> 1.65f
            ZunoxMood.SLEEP -> 0.28f
            ZunoxMood.THINKING -> 0.72f
            else -> 1f
        }
        val moodTint = when (mood) {
            ZunoxMood.SAD -> Color(0xFF78A8F2)
            ZunoxMood.ANGRY -> Color(0xFFFF625D)
            ZunoxMood.LOVE -> Color(0xFFFF70A7)
            else -> Color(0xFF20C9BB)
        }
        val bodyColors = when (mood) {
            ZunoxMood.SAD -> listOf(Color(0xFFE2EDFF), Color(0xFF80B1F1), Color(0xFF397CB9), Color(0xFF174E78))
            ZunoxMood.ANGRY -> listOf(Color(0xFFFFE6E2), Color(0xFFFF8278), Color(0xFFD9474C), Color(0xFF842B42))
            ZunoxMood.LOVE -> listOf(Color(0xFFFFE7F1), Color(0xFFFF9DC7), Color(0xFFE85F9D), Color(0xFF9D397C))
            else -> listOf(Color(0xFFE8FFFF), Color(0xFF75E8E0), Color(0xFF23B8C5), Color(0xFF12618F))
        }

        // The HTML reference uses four distinct contours that continuously morph:
        // a soft ripple, a rounded pentagon, a superellipse and an eight-wave edge.
        // Recreate those profiles directly in Canvas instead of drawing a fixed orb.
        val morphPosition = (time * moodSpeed / 0.8f)
        val morphIndex = kotlin.math.floor(morphPosition).toInt()
        val morphFraction = morphPosition - kotlin.math.floor(morphPosition)
        val eased = if (morphFraction < 0.6875f) {
            val x = (morphFraction / 0.6875f).coerceIn(0f, 1f)
            1f + 2.1f * (x - 1f).pow(3) + 1.1f * (x - 1f).pow(2)
        } else {
            1f
        }
        val morph = eased.coerceIn(0f, 1f)
        val shapeA = ((morphIndex % 4) + 4) % 4
        val shapeB = (shapeA + 1) % 4

        fun profile(shape: Int, angle: Float): Float {
            val safeAngle = angle + time * moodSpeed * 0.9f
            return when (shape) {
                0 -> 1f + 0.10f * cos(safeAngle * 10f)
                1 -> {
                    val segment = (Math.PI * 2.0 / 5.0).toFloat()
                    val wrapped = ((safeAngle + (Math.PI / 2.0).toFloat()) % segment + segment) % segment - segment / 2f
                    (cos((Math.PI / 5.0).toFloat()) / cos(wrapped)).coerceIn(0.78f, 1.12f)
                }
                2 -> {
                    val x = abs(cos(safeAngle)) / 0.74f
                    val y = abs(sin(safeAngle))
                    (x.pow(3.2f) + y.pow(3.2f)).coerceAtLeast(0.001f).pow(-1f / 3.2f) * 0.96f
                }
                else -> 1f + 0.14f * cos(safeAngle * 8f)
            }
        }

        val musicPulse = if (mood == ZunoxMood.PLAYING) (sin(time * 2f) + 1f) * 0.5f else 0f
        val moodAmplitude = when (mood) {
            ZunoxMood.IDLE -> 0.45f
            ZunoxMood.HAPPY, ZunoxMood.LOVE -> 0.82f
            ZunoxMood.THINKING -> 0.68f
            ZunoxMood.SLEEP -> 0.22f
            ZunoxMood.ANGRY, ZunoxMood.DIZZY -> 0.95f
            else -> 0.72f
        }
        val stretchX = when (mood) {
            ZunoxMood.DIZZY -> cos(time * 4f) * 0.13f
            ZunoxMood.ANGRY -> sin(time * 16f) * 0.035f
            else -> sin(time * 0.7f) * 0.012f
        }
        val stretchY = when (mood) {
            ZunoxMood.HAPPY -> -abs(sin(time * 3f)) * 0.045f
            ZunoxMood.SLEEP -> sin(time * 0.5f) * 0.018f
            ZunoxMood.SURPRISE -> -0.035f
            else -> -stretchX * 0.5f
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(moodTint.copy(alpha = 0.25f), moodTint.copy(alpha = 0.08f), Color.Transparent),
                center = center,
                radius = base * 1.95f,
            ),
            radius = base * 1.95f,
            center = center,
        )

        if (mood == ZunoxMood.PLAYING) {
            repeat(2) { ring ->
                val radius = base * (1.22f + ring * 0.18f + musicPulse * 0.08f)
                drawCircle(
                    color = Color(0xFF9DF7F0).copy(alpha = 0.32f - ring * 0.10f + musicPulse * 0.12f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = (1.6f - ring * 0.35f).dp.toPx()),
                )
            }
        }

        val bodyPath = Path()
        val points = 180
        for (index in 0..points) {
            val angle = index.toFloat() / points * (Math.PI * 2.0).toFloat()
            val a = profile(shapeA, angle)
            val b = profile(shapeB, angle)
            val edgeWave =
                sin(angle * 4f + time * moodSpeed * 0.85f) * 0.024f +
                    cos(angle * 3f - time * moodSpeed * 0.62f) * 0.017f +
                    sin(angle * 7f + time * moodSpeed * 0.35f) * 0.008f
            val radius = base * (a + (b - a) * morph) * moodAmplitude.coerceAtLeast(0.45f) +
                base * (1f - moodAmplitude.coerceAtLeast(0.45f)) +
                base * edgeWave + base * musicPulse * 0.035f
            val x = center.x + cos(angle) * radius * (1f + stretchX)
            val y = center.y + sin(angle) * radius * (1f + stretchY)
            if (index == 0) bodyPath.moveTo(x, y) else bodyPath.lineTo(x, y)
        }
        bodyPath.close()

        drawPath(
            path = bodyPath,
            brush = Brush.linearGradient(
                colors = bodyColors,
                start = Offset(center.x - base, center.y - base),
                end = Offset(center.x + base, center.y + base),
            ),
        )
        drawPath(
            path = bodyPath,
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(center.x - base * 0.32f, center.y - base * 0.42f),
                radius = base * 1.1f,
            ),
        )

        // Soft glossy highlight and the fine orbit line from the reference.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(center.x - base * 0.34f, center.y - base * 0.46f),
                radius = base * 0.52f,
            ),
            radius = base * 0.52f,
            center = Offset(center.x - base * 0.34f, center.y - base * 0.46f),
        )
        drawCircle(
            color = Color(0xFF9DEDE8).copy(alpha = 0.58f + musicPulse * 0.2f),
            radius = base * 1.19f,
            center = center,
            style = Stroke(width = 1.6.dp.toPx()),
        )

        val gazeX = when (mood) {
            ZunoxMood.THINKING -> base * 0.18f
            ZunoxMood.SAD -> -base * 0.05f
            ZunoxMood.ANGRY -> 0f
            else -> sin(time * 0.65f) * base * 0.07f
        }
        val gazeY = when (mood) {
            ZunoxMood.THINKING -> -base * 0.12f
            ZunoxMood.SAD -> base * 0.12f
            ZunoxMood.SURPRISE -> -base * 0.04f
            ZunoxMood.SLEEP -> base * 0.12f
            else -> sin(time * 0.9f) * base * 0.018f
        }
        val eyeWidth = base * if (mood == ZunoxMood.SURPRISE) 0.29f else 0.255f
        val eyeHeight = when (mood) {
            ZunoxMood.SURPRISE -> base * 0.43f
            ZunoxMood.THINKING -> base * 0.27f
            ZunoxMood.SLEEP, ZunoxMood.SAD -> base * 0.11f
            else -> base * 0.34f
        }
        val blinkCycle = (time % (Math.PI * 2.0).toFloat()) / (Math.PI * 2.0).toFloat()
        val blink = if (blinkCycle in 0.76f..0.82f) {
            val t = (blinkCycle - 0.76f) / 0.06f
            if (t < 0.5f) 1f - t * 1.72f else 0.14f + (t - 0.5f) * 1.72f
        } else {
            1f
        }
        val eyeH = eyeHeight * blink.coerceIn(0.14f, 1f)

        for (eyeIndex in 0..1) {
            val side = if (eyeIndex == 0) -1f else 1f
            val eyeCenter = Offset(
                x = center.x + side * base * 0.30f + gazeX,
                y = center.y - base * 0.015f + gazeY,
            )
            val isWink = mood == ZunoxMood.WINK && eyeIndex == 1
            val closed = mood == ZunoxMood.SLEEP || mood == ZunoxMood.SAD ||
                mood == ZunoxMood.ANGRY || isWink ||
                (mood == ZunoxMood.HAPPY && sin(time * 2.8f) > 0.2f)

            when {
                mood == ZunoxMood.LOVE -> {
                    val heartSize = eyeWidth * 0.92f
                    val heart = Path().apply {
                        moveTo(eyeCenter.x, eyeCenter.y + heartSize * 0.5f)
                        cubicTo(eyeCenter.x - heartSize * 1.05f, eyeCenter.y - heartSize * 0.18f,
                            eyeCenter.x - heartSize * 0.48f, eyeCenter.y - heartSize,
                            eyeCenter.x, eyeCenter.y - heartSize * 0.34f)
                        cubicTo(eyeCenter.x + heartSize * 0.48f, eyeCenter.y - heartSize,
                            eyeCenter.x + heartSize * 1.05f, eyeCenter.y - heartSize * 0.18f,
                            eyeCenter.x, eyeCenter.y + heartSize * 0.5f)
                    }
                    drawPath(heart, color = Color(0xFFFF4F98))
                }
                mood == ZunoxMood.DIZZY -> {
                    val spiral = Path()
                    for (step in 0..20) {
                        val angle = step / 20f * (Math.PI * 3.2).toFloat()
                        val radius = eyeWidth * 0.42f * (step / 20f)
                        val x = eyeCenter.x + cos(angle) * radius
                        val y = eyeCenter.y + sin(angle) * radius
                        if (step == 0) spiral.moveTo(x, y) else spiral.lineTo(x, y)
                    }
                    drawPath(spiral, color = Color(0xFF073A4A), style = Stroke(width = 2.8.dp.toPx()))
                }
                closed -> {
                    val eyeLine = Path().apply {
                        val curve = if (mood == ZunoxMood.SAD) -0.22f else 0.18f
                        moveTo(eyeCenter.x - eyeWidth * 0.5f, eyeCenter.y)
                        quadraticTo(eyeCenter.x, eyeCenter.y + eyeH * curve, eyeCenter.x + eyeWidth * 0.5f, eyeCenter.y)
                    }
                    drawPath(eyeLine, color = Color(0xFF073A4A), style = Stroke(width = 3.dp.toPx()))
                }
                else -> {
                    drawOval(
                        color = Color(0xFF073A4A),
                        topLeft = Offset(eyeCenter.x - eyeWidth / 2f, eyeCenter.y - eyeH / 2f),
                        size = Size(eyeWidth, eyeH),
                    )
                    drawCircle(
                        color = Color(0xFFE8FFFF),
                        radius = eyeWidth * 0.105f,
                        center = Offset(eyeCenter.x - eyeWidth * 0.1f, eyeCenter.y - eyeH * 0.18f),
                    )
                }
            }

            if (mood == ZunoxMood.ANGRY) {
                drawLine(
                    color = Color(0xFF073A4A),
                    start = Offset(eyeCenter.x - eyeWidth * 0.56f, eyeCenter.y - eyeHeight * 0.72f),
                    end = Offset(eyeCenter.x + eyeWidth * 0.56f, eyeCenter.y - eyeHeight * 0.42f),
                    strokeWidth = 3.dp.toPx(),
                )
            }
        }

        if (mood == ZunoxMood.HAPPY || mood == ZunoxMood.LOVE) {
            drawCircle(Color(0x44FF8EAE), base * 0.085f, Offset(center.x - base * 0.57f, center.y + base * 0.22f))
            drawCircle(Color(0x44FF8EAE), base * 0.085f, Offset(center.x + base * 0.57f, center.y + base * 0.22f))
        }

        if (mood == ZunoxMood.SAD) {
            drawCircle(Color(0xFFB9E9FF), base * 0.035f, Offset(center.x + base * 0.49f, center.y + base * 0.45f))
        }

        // Floating motes make the idle pet feel alive; on music they pulse to the beat.
        repeat(3) { mote ->
            val angle = time * (0.42f + mote * 0.12f) + mote * 2.1f
            val orbit = base * (1.30f + mote * 0.12f + musicPulse * 0.05f)
            drawCircle(
                color = Color(0xFFB8F7F5).copy(alpha = 0.32f + musicPulse * 0.3f),
                radius = (1.4f + mote * 0.45f).dp.toPx(),
                center = Offset(center.x + cos(angle) * orbit, center.y + sin(angle) * orbit),
            )
        }
    }
}
