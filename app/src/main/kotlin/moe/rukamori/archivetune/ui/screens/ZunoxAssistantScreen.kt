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
import kotlin.math.cos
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
            animation = tween(durationMillis = if (mood == ZunoxMood.PLAYING) 1500 else 3900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zunox-phase",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zunox-breathe",
    )

    // pointerInput(Unit) keeps its coroutine alive across recompositions. Keep the
    // gesture callbacks current so taps use the latest Compose state, not stale captures.
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnDoubleTap by rememberUpdatedState(onDoubleTap)
    val currentOnLongPress by rememberUpdatedState(onLongPress)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            androidx.compose.foundation.gestures.detectTapGestures(
                onTap = { currentOnTap() },
                onDoubleTap = { currentOnDoubleTap() },
                onLongPress = { currentOnLongPress() },
            )
        },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val base = size.minDimension * 0.385f * breathe
        val playingPulse = if (mood == ZunoxMood.PLAYING) 1f + sin(phase * 2f) * 0.035f else 1f
        val bodyRadius = base * playingPulse
        val glowColor =
            when (mood) {
                ZunoxMood.SAD -> Color(0xFF7EA8E8)
                ZunoxMood.ANGRY -> Color(0xFFFF8B92)
                ZunoxMood.LOVE -> Color(0xFFFF83B2)
                else -> ZunoxAqua
            }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.24f), glowColor.copy(alpha = 0.07f), Color.Transparent),
                center = center,
                radius = base * 1.9f,
            ),
            radius = base * 1.9f,
            center = center,
        )

        if (mood == ZunoxMood.PLAYING) {
            drawCircle(
                color = ZunoxAqua.copy(alpha = 0.16f + (sin(phase * 2f) + 1f) * 0.08f),
                radius = base * (1.35f + (sin(phase * 2f) + 1f) * 0.08f),
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        val path = Path()
        val segments = 96
        for (index in 0..segments) {
            val angle = (index.toFloat() / segments) * (Math.PI * 2.0).toFloat()
            val wave =
                sin(angle * 4f + phase * 0.85f) * 0.025f +
                    cos(angle * 3f - phase * 0.62f) * 0.018f +
                    sin(angle * 7f + phase * 0.35f) * 0.008f
            val radius = bodyRadius * (1f + wave)
            val point = Offset(
                x = center.x + cos(angle) * radius,
                y = center.y + sin(angle) * radius,
            )
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()

        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE8FFFF),
                    Color(0xFF70E3E0),
                    Color(0xFF28AFC0),
                    Color(0xFF12618F),
                ),
                start = Offset(center.x - base, center.y - base),
                end = Offset(center.x + base, center.y + base),
            ),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.8f), Color(0x667EFFFF), Color.Transparent),
                center = Offset(center.x - base * 0.36f, center.y - base * 0.43f),
                radius = base * 0.92f,
            ),
            radius = base * 0.76f,
            center = Offset(center.x - base * 0.16f, center.y - base * 0.19f),
        )

        val ringAlpha = if (mood == ZunoxMood.PLAYING) 0.8f else 0.58f
        drawCircle(
            color = ZunoxAquaLight.copy(alpha = ringAlpha),
            radius = base * 1.19f,
            center = center,
            style = Stroke(width = 1.7.dp.toPx()),
        )

        val gazeX =
            when (mood) {
                ZunoxMood.THINKING -> base * 0.12f
                ZunoxMood.SAD -> -base * 0.03f
                else -> sin(phase * 0.65f) * base * 0.055f
            }
        val gazeY =
            when (mood) {
                ZunoxMood.THINKING -> -base * 0.06f
                ZunoxMood.SAD -> base * 0.08f
                ZunoxMood.SURPRISE -> -base * 0.025f
                else -> 0f
            }
        val eyeWidth = base * 0.24f
        val eyeHeight =
            when (mood) {
                ZunoxMood.SURPRISE -> base * 0.42f
                ZunoxMood.THINKING -> base * 0.29f
                ZunoxMood.SAD -> base * 0.27f
                else -> base * 0.33f
            }
        val blinkCycle = (phase / (Math.PI * 2.0).toFloat())
        val blinkWindow = if (blinkCycle > 0.76f && blinkCycle < 0.82f) {
            val blinkPhase = ((blinkCycle - 0.76f) / 0.06f)
            if (blinkPhase < 0.5f) 1f - blinkPhase * 1.72f else 0.14f + (blinkPhase - 0.5f) * 1.72f
        } else {
            1f
        }
        val visibleEyeHeight = eyeHeight * blinkWindow.coerceIn(0.14f, 1f)

        for ((eyeIndex, side) in listOf(-1f, 1f).withIndex()) {
            val eyeCenter = Offset(
                x = center.x + side * base * 0.31f + gazeX,
                y = center.y - base * 0.015f + gazeY,
            )
            val closedEye =
                mood == ZunoxMood.HAPPY ||
                    mood == ZunoxMood.SLEEP ||
                    mood == ZunoxMood.SAD ||
                    mood == ZunoxMood.ANGRY ||
                    (mood == ZunoxMood.WINK && eyeIndex == 1)

            when {
                mood == ZunoxMood.LOVE -> {
                    val heartSize = eyeWidth * 0.88f
                    val heart = Path().apply {
                        moveTo(eyeCenter.x, eyeCenter.y + heartSize * 0.48f)
                        cubicTo(eyeCenter.x - heartSize * 1.08f, eyeCenter.y - heartSize * 0.22f,
                            eyeCenter.x - heartSize * 0.48f, eyeCenter.y - heartSize * 1.02f,
                            eyeCenter.x, eyeCenter.y - heartSize * 0.34f)
                        cubicTo(eyeCenter.x + heartSize * 0.48f, eyeCenter.y - heartSize * 1.02f,
                            eyeCenter.x + heartSize * 1.08f, eyeCenter.y - heartSize * 0.22f,
                            eyeCenter.x, eyeCenter.y + heartSize * 0.48f)
                    }
                    drawPath(heart, color = Color(0xFFFF4F98))
                }
                mood == ZunoxMood.DIZZY -> {
                    val spiral = Path()
                    for (step in 0..20) {
                        val angle = step / 20f * (Math.PI * 3.2).toFloat()
                        val radius = eyeWidth * 0.42f * (step / 20f)
                        val point = Offset(eyeCenter.x + cos(angle) * radius, eyeCenter.y + sin(angle) * radius)
                        if (step == 0) spiral.moveTo(point.x, point.y) else spiral.lineTo(point.x, point.y)
                    }
                    drawPath(spiral, color = Color(0xFF073A4A), style = Stroke(width = 2.8.dp.toPx()))
                }
                closedEye -> {
                    val curve = Path().apply {
                        val curveDirection = if (mood == ZunoxMood.SAD) -0.18f else 0.24f
                        moveTo(eyeCenter.x - eyeWidth * 0.5f, eyeCenter.y)
                        quadraticTo(eyeCenter.x, eyeCenter.y + visibleEyeHeight * curveDirection,
                            eyeCenter.x + eyeWidth * 0.5f, eyeCenter.y)
                    }
                    drawPath(curve, color = Color(0xFF073A4A), style = Stroke(width = 3.dp.toPx()))
                }
                else -> {
                    drawOval(
                        color = Color(0xFF083A4A),
                        topLeft = Offset(eyeCenter.x - eyeWidth / 2f, eyeCenter.y - visibleEyeHeight / 2f),
                        size = Size(eyeWidth, visibleEyeHeight),
                    )
                    drawCircle(
                        color = Color(0xFFE9FFFF),
                        radius = eyeWidth * 0.105f,
                        center = Offset(eyeCenter.x - eyeWidth * 0.1f, eyeCenter.y - visibleEyeHeight * 0.18f),
                    )
                }
            }
            if (mood == ZunoxMood.ANGRY) {
                drawLine(
                    color = Color(0xFF073A4A),
                    start = Offset(eyeCenter.x - eyeWidth * 0.58f, eyeCenter.y - eyeHeight * 0.72f),
                    end = Offset(eyeCenter.x + eyeWidth * 0.56f, eyeCenter.y - eyeHeight * 0.42f),
                    strokeWidth = 3.dp.toPx(),
                )
            }
        }

        if (mood == ZunoxMood.HAPPY || mood == ZunoxMood.LOVE) {
            drawCircle(Color(0x44FF8EAE), base * 0.085f, Offset(center.x - base * 0.56f, center.y + base * 0.22f))
            drawCircle(Color(0x44FF8EAE), base * 0.085f, Offset(center.x + base * 0.56f, center.y + base * 0.22f))
        }

        if (mood == ZunoxMood.SAD) {
            drawCircle(
                color = Color(0xFFB9E9FF),
                radius = base * 0.035f,
                center = Offset(center.x + base * 0.48f, center.y + base * 0.45f),
            )
        }

        val sparkleOrbit = base * 1.34f
        val sparkleX = center.x + cos(phase * 1.1f) * sparkleOrbit
        val sparkleY = center.y + sin(phase * 1.1f) * sparkleOrbit
        drawCircle(
            color = ZunoxAquaLight.copy(alpha = 0.75f),
            radius = 2.2.dp.toPx(),
            center = Offset(sparkleX, sparkleY),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.46f),
            radius = 1.3.dp.toPx(),
            center = Offset(center.x - sparkleOrbit * 0.74f, center.y - sparkleOrbit * 0.62f),
        )
    }
}
