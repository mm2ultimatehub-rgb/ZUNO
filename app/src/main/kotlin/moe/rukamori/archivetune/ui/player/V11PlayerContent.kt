/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package moe.rukamori.archivetune.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.zIndex
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import dagger.hilt.android.EntryPointAccessors
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.min
import androidx.media3.common.Player.STATE_BUFFERING
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.materialkolor.ktx.toColor
import com.materialkolor.ktx.toHct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import moe.rukamori.archivetune.LocalAnimationsDisabled
import moe.rukamori.archivetune.branding.ZunoBrandColors
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.canvas.CanvasSource
import moe.rukamori.archivetune.constants.EnableHapticFeedbackKey
import moe.rukamori.archivetune.constants.V11PlayerLayout
import moe.rukamori.archivetune.constants.V11PlayerLayoutKey
import moe.rukamori.archivetune.extensions.togglePlayPause
import moe.rukamori.archivetune.models.MediaMetadata
import moe.rukamori.archivetune.db.entities.LyricsEntity
import moe.rukamori.archivetune.db.entities.needsRemoteFetch
import moe.rukamori.archivetune.lyrics.LyricsEntry
import moe.rukamori.archivetune.lyrics.LyricsUtils
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.playback.queues.YouTubeQueue
import moe.rukamori.archivetune.ui.component.BottomSheetState
import moe.rukamori.archivetune.ui.utils.highRes
import moe.rukamori.archivetune.ui.utils.tvFocusIndicationOrNull
import moe.rukamori.archivetune.utils.isLocalMediaId
import moe.rukamori.archivetune.utils.makeTimeString
import moe.rukamori.archivetune.utils.rememberLowDataModeActive
import moe.rukamori.archivetune.utils.rememberPreference
import moe.rukamori.archivetune.utils.rememberEnumPreference
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.atan2
import kotlin.math.PI
import kotlin.math.sign

@Immutable
data class V11Palette(
    val field: Color,
    val onField: Color,
    val accent: Color,
    val onAccent: Color,
    val ambient: Color,
)

internal fun v11PaletteFrom(
    seeds: Pair<Color, Color>?,
    darkTheme: Boolean,
    fallback: ColorScheme,
): V11Palette {
    val artworkSeed = seeds?.first?.toHct()
    val accentSeed = (seeds?.second ?: seeds?.first)?.toHct()
    val artworkField = artworkSeed?.withTone(if (darkTheme) 30.0 else 93.0)?.toColor()
    val artworkAccent = accentSeed?.withTone(if (darkTheme) 82.0 else 36.0)?.toColor()
    val artworkAmbient = accentSeed?.withTone(if (darkTheme) 42.0 else 86.0)?.toColor()

    return if (darkTheme) {
        V11Palette(
            // Keep the surface richly tinted by the active cover instead of forcing black.
            field = artworkField ?: ZunoBrandColors.CanvasRaised,
            onField = Color(0xFFF8FBFB),
            accent = artworkAccent ?: ZunoBrandColors.Aqua,
            onAccent = Color(0xFF102022),
            ambient = artworkAmbient ?: fallback.secondaryContainer,
        )
    } else {
        V11Palette(
            field = artworkField ?: Color(0xFFF2FAF9),
            onField = Color(0xFF172729),
            accent = artworkAccent ?: ZunoBrandColors.AquaDeep,
            onAccent = Color.White,
            ambient = artworkAmbient ?: fallback.secondaryContainer,
        )
    }
}

@Composable
internal fun animateV11Palette(target: V11Palette): V11Palette {
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Color>()
    val field by animateColorAsState(target.field, spec, label = "v11Field")
    val onField by animateColorAsState(target.onField, spec, label = "v11OnField")
    val accent by animateColorAsState(target.accent, spec, label = "v11Accent")
    val onAccent by animateColorAsState(target.onAccent, spec, label = "v11OnAccent")
    val ambient by animateColorAsState(target.ambient, spec, label = "v11Ambient")
    return V11Palette(field, onField, accent, onAccent, ambient)
}

@Immutable
private data class V11TrackKey(
    val id: String,
    val index: Int,
)

@Immutable
private data class V11Frame(
    val key: V11TrackKey,
    val metadata: MediaMetadata,
    val artworkUrl: String?,
)

private class V11SwipeState {
    val offset = Animatable(0f)
    var owner by mutableStateOf<String?>(null)
    var direction by mutableIntStateOf(0)
}

@Composable
fun V11PlayerContent(
    mediaMetadata: MediaMetadata,
    playbackState: Int,
    isPlaying: Boolean,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    sliderPosition: Long?,
    position: Long,
    duration: Long,
    playerConnection: PlayerConnection,
    navController: NavController,
    state: BottomSheetState,
    palette: V11Palette,
    queueTitle: String?,
    currentSongLiked: Boolean,
    canvasSource: CanvasSource?,
    canvasPrimaryUrl: String?,
    canvasFallbackUrl: String?,
    sleepTimerEnabled: Boolean,
    sleepTimerTimeLeft: Long,
    onCollapseClick: () -> Unit,
    onQueueClick: () -> Unit,
    onLyricsClick: () -> Unit,
    onSliderValueChange: (Long) -> Unit,
    onSliderValueChangeFinished: () -> Unit,
    onSleepTimerClick: () -> Unit,
    onMenuClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    landscape: Boolean,
    modifier: Modifier = Modifier,
) {
    val thumbnailSwapState =
        rememberThumbnailSwapState(
            videoId = mediaMetadata.id,
            ytmUrl = mediaMetadata.thumbnailUrl?.highRes(),
            lowDataMode = rememberLowDataModeActive(),
            isMusicVideo = mediaMetadata.isMusicVideo,
        )
    val titleActions = rememberPlayerTitleActions(mediaMetadata, navController, state)
    val (selectedLayout, onSelectedLayoutChange) =
        rememberEnumPreference(V11PlayerLayoutKey, V11PlayerLayout.ORIGINAL)
    var showLayoutPicker by remember { mutableStateOf(false) }
    val displayPalette =
        when (selectedLayout) {
            V11PlayerLayout.SOFT_NEUMORPHIC ->
                V11Palette(
                    field = Color(0xFFF0E7D6),
                    onField = Color(0xFF66573E),
                    accent = Color(0xFFB58D52),
                    onAccent = Color(0xFFFFF9ED),
                    ambient = Color(0xFFDDCFB4),
                )
            V11PlayerLayout.MONO_ARC ->
                V11Palette(
                    // Pearl graphite surfaces keep the mono layout bright, layered and readable.
                    field = Color(0xFFE7E9EC),
                    onField = Color(0xFF202329),
                    accent = Color(0xFF292E35),
                    onAccent = Color.White,
                    ambient = Color(0xFFFAFBFC),
                )
            V11PlayerLayout.LIQUID_WAVE ->
                V11Palette(
                    field = Color(0xFFF6F4F2),
                    onField = Color(0xFF25272B),
                    accent = Color(0xFFD95B68),
                    onAccent = Color.White,
                    ambient = Color(0xFFE8DDDF),
                )
            else -> palette
        }
    val queue by playerConnection.queue.collectAsState()
    val currentLyrics by playerConnection.currentLyrics.collectAsState(initial = null)
    val context = LocalContext.current
    val lyricsHelper =
        remember(context) {
            EntryPointAccessors
                .fromApplication(
                    context.applicationContext,
                    moe.rukamori.archivetune.di.LyricsHelperEntryPoint::class.java,
                ).lyricsHelper()
        }
    var lyricsLoading by remember(mediaMetadata.id) { mutableStateOf(false) }

    LaunchedEffect(mediaMetadata.id, currentLyrics?.lyrics) {
        if (mediaMetadata.isPodcast || !currentLyrics.needsRemoteFetch()) return@LaunchedEffect
        lyricsLoading = true
        try {
            val existingLyrics =
                withContext(Dispatchers.IO) {
                    playerConnection.database.lyrics(mediaMetadata.id).first()
                }
            if (!existingLyrics.needsRemoteFetch()) return@LaunchedEffect

            val fetched =
                withContext(Dispatchers.IO) {
                    lyricsHelper.getLyrics(mediaMetadata)
                }
            if (!fetched.isConclusive) return@LaunchedEffect

            withContext(Dispatchers.IO) {
                playerConnection.database.query {
                    saveFetchedLyrics(
                        id = mediaMetadata.id,
                        lyrics = fetched.lyrics,
                        provider = fetched.providerName,
                        providerUrl = fetched.providerUrl,
                        providerAuthor = fetched.author,
                        providerAuthorUrl = fetched.authorUrl,
                    )
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            // Lyrics preview remains in its neutral empty state; playback is unaffected.
        } finally {
            lyricsLoading = false
        }
    }

    val rawLyrics = currentLyrics?.lyrics.orEmpty()
    val lyricsAreTimed = remember(rawLyrics) {
        rawLyrics.isNotBlank() &&
            rawLyrics != LyricsEntity.LYRICS_NOT_FOUND &&
            (LyricsUtils.isTtml(rawLyrics) || LyricsUtils.isLineSyncedLrc(rawLyrics))
    }
    val lyricsPreviewEntries = remember(rawLyrics) {
        if (rawLyrics.isBlank() || rawLyrics == LyricsEntity.LYRICS_NOT_FOUND) {
            emptyList()
        } else {
            runCatching {
                val parsed =
                    when {
                        LyricsUtils.isTtml(rawLyrics) -> LyricsUtils.parseTtml(rawLyrics)
                        LyricsUtils.isLineSyncedLrc(rawLyrics) -> LyricsUtils.parseLyrics(rawLyrics)
                        else -> emptyList()
                    }
                parsed.ifEmpty {
                    LyricsUtils.displayLyricsText(rawLyrics)
                        .lineSequence()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { line -> LyricsEntry(time = 0L, text = line) }
                        .toList()
                }
            }.getOrElse { emptyList() }
        }
    }
    val activeLyricsIndex = remember(lyricsPreviewEntries, lyricsAreTimed, position) {
        if (lyricsPreviewEntries.isEmpty()) {
            -1
        } else if (lyricsAreTimed) {
            lyricsPreviewEntries.indexOfLast { it.time <= position }.coerceAtLeast(0)
        } else {
            0
        }
    }
    val lyricsEmptyLabel =
        stringResource(if (lyricsLoading || currentLyrics == null) R.string.lyrics else R.string.lyrics_not_found)
    val trackKey = V11TrackKey(mediaMetadata.id, queue.currentIndex)
    val frame = V11Frame(trackKey, mediaMetadata, thumbnailSwapState.displayUrl)
    val swipeState = remember { V11SwipeState() }
    val isBuffering = playbackState == STATE_BUFFERING
    val isEnded = playbackState == STATE_ENDED
    val onPlayPause = {
        if (isEnded) {
            playerConnection.player.seekTo(0, 0)
            playerConnection.player.playWhenReady = true
        } else {
            playerConnection.player.togglePlayPause()
        }
    }
    val onNext = playerConnection::seekToNext
    val onPrevious = playerConnection::seekToPrevious

    val artwork: @Composable (Dp) -> Unit = { size ->
        V11ArtworkStage(
            frame = frame,
            swipeState = swipeState,
            canvasSource = canvasSource,
            canvasPrimaryUrl = canvasPrimaryUrl,
            canvasFallbackUrl = canvasFallbackUrl,
            isPlaying = isPlaying,
            audioSessionId = playerConnection.localPlayer.audioSessionId,
            canSkipPrevious = canSkipPrevious,
            canSkipNext = canSkipNext,
            palette = displayPalette,
            artSize = size,
            onPlayPause = onPlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
        )
    }
    val header: @Composable () -> Unit = {
        V11Header(
            queueTitle = queueTitle,
            palette = displayPalette,
            onCollapseClick = onCollapseClick,
            onLayoutClick = { showLayoutPicker = true },
            onMenuClick = onMenuClick,
        )
    }
    val lyricsPreview: @Composable () -> Unit = {
        ZunoLyricsPreview(
            entries = lyricsPreviewEntries,
            activeIndex = activeLyricsIndex,
            primaryColor = displayPalette.onField.copy(alpha = 0.96f),
            mutedColor = displayPalette.onField.copy(alpha = 0.42f),
            emptyLabel = lyricsEmptyLabel,
            onClick = onLyricsClick,
        )
    }
    val seekSection: @Composable () -> Unit = {
        V11SeekSection(
            sliderPosition = sliderPosition,
            position = position,
            duration = duration,
            isPlaying = isPlaying,
            palette = displayPalette,
            onSliderValueChange = onSliderValueChange,
            onSliderValueChangeFinished = onSliderValueChangeFinished,
        )
    }
    val softSeekSection: @Composable () -> Unit = {
        V11LinearSeekSection(
            sliderPosition = sliderPosition,
            position = position,
            duration = duration,
            isPlaying = isPlaying,
            palette = displayPalette,
            onSliderValueChange = onSliderValueChange,
            onSliderValueChangeFinished = onSliderValueChangeFinished,
        )
    }
    val alternativeWaveSeekSection: @Composable () -> Unit = {
        V11AlternativeWaveSeekSection(
            sliderPosition = sliderPosition,
            position = position,
            duration = duration,
            isPlaying = isPlaying,
            palette = displayPalette,
            onSliderValueChange = onSliderValueChange,
            onSliderValueChangeFinished = onSliderValueChangeFinished,
        )
    }
    val metadata: @Composable (Boolean) -> Unit = { centered ->
        V11Metadata(
            frame = frame,
            swipeState = swipeState,
            palette = displayPalette,
            titleStyleLevel = if (centered) 1 else 0,
            onTitleClick = titleActions.onTitleClick,
            onTitleLongClick = titleActions.onCopyTitle,
            onArtistClick = titleActions.onArtistClick,
            onArtistLongClick = titleActions.onCopyArtists,
            centered = centered,
        )
    }
    val originalMetadata: @Composable (Boolean) -> Unit = { wide ->
        V11Metadata(
            frame = frame,
            swipeState = swipeState,
            palette = displayPalette,
            titleStyleLevel = if (wide) 1 else 0,
            onTitleClick = titleActions.onTitleClick,
            onTitleLongClick = titleActions.onCopyTitle,
            onArtistClick = titleActions.onArtistClick,
            onArtistLongClick = titleActions.onCopyArtists,
        )
    }
    val transport: @Composable (Dp) -> Unit = { height ->
        if (selectedLayout == V11PlayerLayout.ORIGINAL || selectedLayout == V11PlayerLayout.COLOR_FLOW) {
            V11TransportGroup(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isEnded = isEnded,
                canSkipPrevious = canSkipPrevious,
                canSkipNext = canSkipNext,
                palette = displayPalette,
                height = height,
                onPrevious = onPrevious,
                onPlayPause = onPlayPause,
                onNext = onNext,
            )
        } else {
            V11ReferenceTransportGroup(
                layout = selectedLayout,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isEnded = isEnded,
                canSkipPrevious = canSkipPrevious,
                canSkipNext = canSkipNext,
                palette = displayPalette,
                height = height,
                onPrevious = onPrevious,
                onPlayPause = onPlayPause,
                onNext = onNext,
            )
        }
    }
    val details: @Composable (compact: Boolean, wide: Boolean) -> Unit = { compact, wide ->
        lyricsPreview()
        Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
        seekSection()
        Spacer(Modifier.height(if (compact) 10.dp else 16.dp))
        originalMetadata(wide)
        Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
        transport(if (wide) 76.dp else if (compact) 58.dp else 62.dp)
    }
    val toolbar: @Composable (narrow: Boolean) -> Unit = { narrow ->
        V11ActionToolbar(
            palette = displayPalette,
            liked = currentSongLiked,
            sleepTimerEnabled = sleepTimerEnabled,
            sleepTimerTimeLeft = sleepTimerTimeLeft,
            showSleepCountdown = !narrow,
            onQueueClick = onQueueClick,
            onLyricsClick = onLyricsClick,
            onFlowClick = { playerConnection.playQueue(YouTubeQueue.radio(mediaMetadata)) },
            flowEnabled = !mediaMetadata.id.isLocalMediaId(),
            onLikeClick = playerConnection::toggleLike,
            onAddToPlaylistClick = onAddToPlaylistClick,
            onSleepTimerClick = onSleepTimerClick,
        )
    }

    if (selectedLayout == V11PlayerLayout.ORIGINAL) {
        BoxWithConstraints(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(displayPalette.field, lerp(displayPalette.field, displayPalette.ambient, 0.4f)),
                        ),
                    ),
        ) {
            val narrow = maxWidth < 360.dp
            if (landscape) {
                Column(modifier = Modifier.fillMaxSize()) {
                    header()
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier.weight(0.45f).fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            artwork(min(maxWidth, maxHeight) * 0.90f)
                        }
                        BoxWithConstraints(
                            modifier = Modifier.weight(0.55f).fillMaxSize().padding(end = 24.dp),
                        ) {
                            val paneHeight = maxHeight
                            Column(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .verticalScroll(rememberScrollState())
                                            .heightIn(min = (paneHeight - 88.dp).coerceAtLeast(0.dp)),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    details(true, false)
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    toolbar(narrow)
                                }
                            }
                        }
                    }
                }
            } else {
                val wide = maxWidth >= 600.dp
                val compact = maxHeight < 700.dp
                BoxWithConstraints(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 560.dp)
                            .fillMaxSize(),
                ) {
                    // Match the supplied HTML cover-stage geometry.
                    // A little larger while preserving the established upper-left placement.
                    // Keep the requested oversized, upper-left cover, but cap it by the actual sheet height
                    // so short screens do not push lyrics and transport controls into each other.
                    val artSize = minOf(maxWidth * 1.177f, 493.dp, maxHeight * 0.62f)
                    val coverOffsetX = -(maxWidth * 0.13f)
                    val coverOffsetY = -(maxHeight * 0.055f)
                    Box(
                        modifier = Modifier.fillMaxSize().zIndex(0f),
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = coverOffsetX,
                                    y = coverOffsetY,
                                ),
                        ) {
                            artwork(artSize)
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxSize().zIndex(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        header()
                        Spacer(Modifier.weight(1f))
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp)) {
                            details(compact, wide)
                        }
                        Spacer(Modifier.height(if (compact) 10.dp else 16.dp))
                        toolbar(narrow)
                        Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
                    }
                }
            }
        }
    } else {
        val currentPositionMs = (sliderPosition ?: position).coerceAtLeast(0L)
        val progress = if (duration > 0L) {
            (currentPositionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        V11AlternativePlayerContent(
            modifier = modifier,
            layout = selectedLayout,
            landscape = landscape,
            palette = displayPalette,
            artworkUrl = frame.artworkUrl,
            progress = progress,
            currentPositionMs = currentPositionMs,
            durationMs = duration,
            header = header,
            lyricsPreview = lyricsPreview,
            alternativeWaveSeekSection = alternativeWaveSeekSection,
            softSeekSection = softSeekSection,
            metadata = metadata,
            isPlaying = isPlaying,
            transport = transport,
            toolbar = toolbar,
            onPlayPause = onPlayPause,
            onSeek = { fraction ->
                if (duration > 0L) onSliderValueChange((fraction * duration).toLong())
            },
            onSeekFinished = onSliderValueChangeFinished,
        )
    }
    if (showLayoutPicker) {
        V11PlayerLayoutPickerSheet(
            selectedLayout = selectedLayout,
            onSelect = { selected ->
                onSelectedLayoutChange(selected)
                showLayoutPicker = false
            },
            onDismiss = { showLayoutPicker = false },
        )
    }
}


@Composable
private fun V11AlternativePlayerContent(
    modifier: Modifier,
    layout: V11PlayerLayout,
    landscape: Boolean,
    palette: V11Palette,
    artworkUrl: String?,
    progress: Float,
    currentPositionMs: Long,
    durationMs: Long,
    header: @Composable () -> Unit,
    lyricsPreview: @Composable () -> Unit,
    alternativeWaveSeekSection: @Composable () -> Unit,
    softSeekSection: @Composable () -> Unit,
    metadata: @Composable (Boolean) -> Unit,
    transport: @Composable (Dp) -> Unit,
    toolbar: @Composable (Boolean) -> Unit,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekFinished: () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val narrow = maxWidth < 360.dp
        val widthArtworkLimit = maxWidth * if (layout == V11PlayerLayout.MONO_ARC) 0.88f else 0.82f
        val heightArtworkLimit = maxHeight * if (landscape) 0.52f else 0.46f
        // Keep the cover prominent without letting the title, seek bar and transport controls
        // become cramped on shorter phones or when the player is opened above the mini-player.
        val artworkLimit = minOf(widthArtworkLimit, heightArtworkLimit)
        val artworkSize = minOf(
            artworkLimit,
            when (layout) {
                V11PlayerLayout.COLOR_FLOW -> 286.dp
                V11PlayerLayout.SOFT_NEUMORPHIC -> 286.dp
                V11PlayerLayout.MONO_ARC -> 340.dp
                V11PlayerLayout.LIQUID_WAVE -> 300.dp
                V11PlayerLayout.ORIGINAL -> 258.dp
            },
        ).coerceAtLeast(164.dp)
        val layoutTitle = when (layout) {
            V11PlayerLayout.ORIGINAL -> stringResource(R.string.v11_layout_original)
            V11PlayerLayout.COLOR_FLOW -> stringResource(R.string.v11_layout_color_flow)
            V11PlayerLayout.SOFT_NEUMORPHIC -> stringResource(R.string.v11_layout_soft_neumorphic)
            V11PlayerLayout.MONO_ARC -> stringResource(R.string.v11_layout_mono_arc)
            V11PlayerLayout.LIQUID_WAVE -> stringResource(R.string.v11_layout_liquid_wave)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.field,
                            lerp(palette.field, palette.ambient, 0.34f),
                            lerp(palette.field, palette.onField, 0.035f),
                        ),
                    ),
                ),
        ) {
            if (layout == V11PlayerLayout.SOFT_NEUMORPHIC) {
                V11ContourBackdrop(palette)
            }
            if (layout == V11PlayerLayout.MONO_ARC) {
                V11MonoArcBackdrop(palette)
            }
            if (layout == V11PlayerLayout.LIQUID_WAVE) {
                V11LiquidWaveBackdrop(palette)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-170).dp)
                    .size(420.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                palette.accent.copy(alpha = 0.22f),
                                palette.ambient.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                        ),
                        CircleShape,
                    ),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 132.dp, y = 126.dp)
                    .size(310.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                palette.ambient.copy(alpha = 0.18f),
                                palette.accent.copy(alpha = 0.07f),
                                Color.Transparent,
                            ),
                        ),
                        CircleShape,
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                header()
                Spacer(Modifier.height(if (landscape) 4.dp else 12.dp))
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (narrow) 12.dp else 16.dp),
                ) {
                    when (layout) {
                        V11PlayerLayout.COLOR_FLOW -> {
                            V11AlternativeStyleTag(layoutTitle, palette)
                            V11CircularArtworkProgress(
                                artworkUrl = artworkUrl,
                                progress = progress,
                                palette = palette,
                                size = artworkSize,
                                enabled = durationMs > 0L,
                                onPlayPause = onPlayPause,
                                onSeek = onSeek,
                                onSeekFinished = onSeekFinished,
                            )
                            V11ProgressTimeLabels(currentPositionMs, durationMs, palette)
                            V11AlternativeMetadataPanel(palette) {
                                metadata(true)
                                Spacer(Modifier.height(16.dp))
                                transport(if (narrow) 60.dp else 70.dp)
                            }
                            V11AlternativeLyricsPanel(palette, lyricsPreview)
                        }

                        V11PlayerLayout.SOFT_NEUMORPHIC -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(34.dp),
                                color = Color(0xFFF0E7D6),
                                contentColor = Color(0xFF66573E),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.88f)),
                                shadowElevation = 22.dp,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(0xFFF8F2E6),
                                                    Color(0xFFEDE2CC),
                                                    Color(0xFFF2EBDD),
                                                ),
                                            ),
                                            RoundedCornerShape(34.dp),
                                        )
                                        .padding(horizontal = 18.dp, vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(15.dp),
                                ) {
                                    V11AlternativeStyleTag(layoutTitle, palette.copy(
                                        field = Color(0xFFF0E7D6),
                                        onField = Color(0xFF66573E),
                                        accent = Color(0xFFB58D52),
                                        onAccent = Color(0xFFFFF9ED),
                                        ambient = Color(0xFFDDCFB4),
                                    ))
                                    V11SquareArtworkControl(
                                        artworkUrl = artworkUrl,
                                        size = minOf(artworkSize * 0.90f, 258.dp),
                                        palette = palette,
                                        isPlaying = isPlaying,
                                        onPlayPause = onPlayPause,
                                        cornerRadius = 30.dp,
                                    )
                                    metadata(true)
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(22.dp),
                                        color = Color(0xFFE8DCC2),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.64f)),
                                        shadowElevation = 4.dp,
                                    ) {
                                        Column(Modifier.padding(horizontal = 15.dp, vertical = 8.dp)) {
                                            softSeekSection()
                                        }
                                    }
                                    transport(if (narrow) 60.dp else 70.dp)
                                    V11AlternativeLyricsPanel(
                                        palette.copy(
                                            field = Color(0xFFF0E7D6),
                                            onField = Color(0xFF66573E),
                                            accent = Color(0xFFB58D52),
                                            onAccent = Color(0xFFFFF9ED),
                                            ambient = Color(0xFFDDCFB4),
                                        ),
                                        lyricsPreview,
                                    )
                                }
                            }
                        }

                        V11PlayerLayout.MONO_ARC -> {
                            // Let the cover lead, then keep title, transport and lyrics in one calm rhythm.
                            V11AlternativeStyleTag(layoutTitle, palette)
                            V11CircularArtworkProgress(
                                artworkUrl = artworkUrl,
                                progress = progress,
                                palette = palette,
                                size = artworkSize,
                                enabled = durationMs > 0L,
                                onPlayPause = onPlayPause,
                                onSeek = onSeek,
                                onSeekFinished = onSeekFinished,
                            )
                            V11ProgressTimeLabels(currentPositionMs, durationMs, palette)
                            Spacer(Modifier.height(5.dp))
                            metadata(true)
                            Spacer(Modifier.height(5.dp))
                            transport(if (narrow) 58.dp else 66.dp)
                            V11AlternativeLyricsPanel(palette, lyricsPreview)
                        }

                        V11PlayerLayout.LIQUID_WAVE -> {
                            // Album first, followed by a clean title, fine wave seek and lower controls.
                            V11AlternativeStyleTag(layoutTitle, palette)
                            V11SquareArtworkControl(
                                artworkUrl = artworkUrl,
                                size = artworkSize,
                                palette = palette,
                                isPlaying = isPlaying,
                                onPlayPause = onPlayPause,
                                cornerRadius = 30.dp,
                            )
                            metadata(true)
                            Spacer(Modifier.height(8.dp))
                            alternativeWaveSeekSection()
                            Spacer(Modifier.height(4.dp))
                            transport(if (narrow) 58.dp else 66.dp)
                            V11AlternativeLyricsPanel(palette, lyricsPreview)
                        }

                        V11PlayerLayout.ORIGINAL -> Unit
                    }
                    Spacer(Modifier.height(2.dp))
                    toolbar(narrow)
                }
            }
        }
    }
}

@Composable
private fun V11MonoArcBackdrop(palette: V11Palette) {
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.52f, size.height * 0.36f)
        val glowRadius = size.minDimension * 0.82f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.74f), Color.Transparent),
                center = center,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = center,
        )
        val stroke = Stroke(width = 1.dp.toPx())
        for (index in 0..9) {
            val radius = size.minDimension * (0.34f + index * 0.105f)
            drawCircle(
                color = palette.onField.copy(alpha = 0.034f - index * 0.0022f),
                radius = radius,
                center = center,
                style = stroke,
            )
        }
        drawArc(
            color = palette.accent.copy(alpha = 0.045f),
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(size.width * 0.05f, size.height * 0.08f),
            size = Size(size.width * 0.9f, size.width * 0.9f),
            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun V11LiquidWaveBackdrop(palette: V11Palette) {
    Canvas(Modifier.fillMaxSize()) {
        val stroke = Stroke(width = 1.dp.toPx())
        for (index in 0..10) {
            val inset = index * 15.dp.toPx()
            val alpha = (0.044f - index * 0.0032f).coerceAtLeast(0.010f)
            drawOval(
                color = palette.accent.copy(alpha = alpha),
                topLeft = Offset(-size.width * 0.34f + inset, size.height * 0.17f + inset * 0.36f),
                size = Size(
                    (size.width * 1.68f - inset * 0.45f).coerceAtLeast(1f),
                    (size.height * 0.22f + inset * 0.16f).coerceAtLeast(1f),
                ),
                style = stroke,
            )
        }
        for (index in 0..6) {
            val inset = index * 19.dp.toPx()
            drawOval(
                color = palette.ambient.copy(alpha = 0.052f - index * 0.005f),
                topLeft = Offset(size.width * 0.53f + inset * 0.15f, size.height * 0.60f + inset * 0.16f),
                size = Size(
                    (size.width * 0.78f - inset * 0.18f).coerceAtLeast(1f),
                    (size.height * 0.37f - inset * 0.22f).coerceAtLeast(1f),
                ),
                style = stroke,
            )
        }
    }
}

@Composable
private fun V11ContourBackdrop(palette: V11Palette) {
    Canvas(Modifier.fillMaxSize()) {
        val stroke = Stroke(width = 1.dp.toPx())
        // Fine, flowing topographic contours stay subtle behind the cream player card.
        for (index in 0..10) {
            val inset = index * 17.dp.toPx()
            drawOval(
                color = palette.onField.copy(alpha = 0.075f - index * 0.0035f),
                topLeft = Offset(-size.width * 0.36f + inset, -size.height * 0.20f + inset * 0.46f),
                size = Size(
                    (size.width * 1.72f - inset * 0.48f).coerceAtLeast(1f),
                    (size.height * 0.78f - inset * 0.34f).coerceAtLeast(1f),
                ),
                style = stroke,
            )
        }
        for (index in 0..7) {
            val inset = index * 20.dp.toPx()
            drawOval(
                color = palette.onField.copy(alpha = 0.055f - index * 0.003f),
                topLeft = Offset(size.width * 0.58f + inset * 0.12f, size.height * 0.43f + inset * 0.18f),
                size = Size(size.width * 0.72f - inset * 0.20f, size.height * 0.66f - inset * 0.30f),
                style = stroke,
            )
        }
    }
}

@Composable
private fun V11AlternativeStyleTag(
    title: String,
    palette: V11Palette,
) {
    Surface(
        shape = CircleShape,
        color = palette.accent.copy(alpha = 0.09f),
        contentColor = palette.onField.copy(alpha = 0.82f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    palette.accent.copy(alpha = 0.34f),
                    palette.onField.copy(alpha = 0.12f),
                    palette.accent.copy(alpha = 0.16f),
                ),
            ),
        ),
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(Modifier.size(7.dp).background(palette.accent, CircleShape))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun V11AlternativeMetadataPanel(
    palette: V11Palette,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = palette.onField.copy(alpha = 0.035f),
        contentColor = palette.onField,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    palette.onField.copy(alpha = 0.15f),
                    palette.accent.copy(alpha = 0.22f),
                    palette.onField.copy(alpha = 0.065f),
                ),
            ),
        ),
        shadowElevation = 8.dp,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.055f),
                            palette.onField.copy(alpha = 0.018f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(horizontal = 19.dp, vertical = 18.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun V11AlternativeLyricsPanel(
    palette: V11Palette,
    lyricsPreview: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = palette.onField.copy(alpha = 0.032f),
        contentColor = palette.onField,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    palette.onField.copy(alpha = 0.13f),
                    palette.accent.copy(alpha = 0.17f),
                    palette.onField.copy(alpha = 0.055f),
                ),
            ),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(palette.accent.copy(alpha = 0.045f), Color.Transparent),
                    ),
                )
                .padding(horizontal = 15.dp, vertical = 13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.accent.copy(alpha = 0.10f),
                    contentColor = palette.onField.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.16f)),
                ) {
                    Text(
                        text = stringResource(R.string.lyrics).uppercase(),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.0.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(palette.accent.copy(alpha = 0.92f), CircleShape),
                )
            }
            Spacer(Modifier.height(7.dp))
            lyricsPreview()
        }
    }
}

@Composable
private fun V11SquareArtworkControl(
    artworkUrl: String?,
    size: Dp,
    palette: V11Palette,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    cornerRadius: Dp,
) {
    val artworkShape = RoundedCornerShape(cornerRadius)
    val artworkScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.976f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "v11SquareArtworkScale",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 0.24f else 0.11f,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "v11SquareArtworkGlow",
    )
    Box(
        modifier = Modifier.size(size + 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size + 20.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = glowAlpha),
                            palette.ambient.copy(alpha = glowAlpha * 0.44f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    shape = artworkShape
                    clip = true
                    shadowElevation = 24.dp.toPx()
                    scaleX = artworkScale
                    scaleY = artworkScale
                }
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.82f),
                            palette.accent.copy(alpha = 0.60f),
                            palette.onField.copy(alpha = 0.20f),
                        ),
                    ),
                    shape = artworkShape,
                )
                .clickable(role = Role.Button, onClick = onPlayPause),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = rememberOfflineArtworkImageRequest(artworkUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.27f),
                            ),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun V11AlternativeWaveSeekSection(
    sliderPosition: Long?,
    position: Long,
    duration: Long,
    isPlaying: Boolean,
    palette: V11Palette,
    onSliderValueChange: (Long) -> Unit,
    onSliderValueChangeFinished: () -> Unit,
) {
    val knownDuration = duration > 0L
    val (smoothFraction, displayedPosition) =
        rememberSmoothProgress(
            isPlayingProvider = { isPlaying },
            currentPositionProvider = { sliderPosition ?: position },
            totalDuration = duration.coerceAtLeast(0L),
        )
    val scrubbing = sliderPosition != null
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (knownDuration) makeTimeString(sliderPosition ?: displayedPosition.value) else "--:--",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (scrubbing) palette.accent else palette.onField.copy(alpha = 0.78f),
        )
        Text(
            text = if (knownDuration) makeTimeString(duration) else "--:--",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = palette.onField.copy(alpha = 0.62f),
        )
    }
    ZunoWaveSeekBar(
        value = smoothFraction.value,
        onValueChange = { fraction ->
            if (knownDuration) onSliderValueChange((fraction * duration).toLong())
        },
        onValueChangeFinished = onSliderValueChangeFinished,
        enabled = knownDuration,
        isPlaying = isPlaying,
        activeColor = palette.accent,
        inactiveColor = palette.onField.copy(alpha = 0.18f),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun V11CircularArtworkProgress(
    artworkUrl: String?,
    progress: Float,
    palette: V11Palette,
    size: Dp,
    enabled: Boolean,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekFinished: () -> Unit,
) {
    val latestOnPlayPause by rememberUpdatedState(onPlayPause)
    val latestOnSeek by rememberUpdatedState(onSeek)
    val latestOnSeekFinished by rememberUpdatedState(onSeekFinished)
    val safeProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "v11CircularArtworkProgress",
    )

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(enabled) {
                    fun fractionAt(point: Offset): Float? {
                        val centerX = this.size.width / 2f
                        val centerY = this.size.height / 2f
                        val dx = point.x - centerX
                        val dy = point.y - centerY
                        val distance = sqrt(dx * dx + dy * dy)
                        val outerRadius = minOf(this.size.width, this.size.height) * 0.49f
                        val innerRadius = outerRadius - 27.dp.toPx()
                        if (distance < innerRadius || distance > outerRadius) return null
                        val angle = ((atan2(dy, dx) * 180f / PI.toFloat()) + 360f) % 360f
                        val sweep = (angle - 135f + 360f) % 360f
                        return if (sweep <= 270f) (sweep / 270f).coerceIn(0f, 1f) else null
                    }

                    detectTapGestures { point ->
                        val fraction = fractionAt(point)
                        if (fraction != null && enabled) {
                            latestOnSeek(fraction)
                            latestOnSeekFinished()
                        }
                    }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    fun fractionAt(point: Offset): Float? {
                        val centerX = this.size.width / 2f
                        val centerY = this.size.height / 2f
                        val dx = point.x - centerX
                        val dy = point.y - centerY
                        val distance = sqrt(dx * dx + dy * dy)
                        val outerRadius = minOf(this.size.width, this.size.height) * 0.49f
                        val innerRadius = outerRadius - 27.dp.toPx()
                        if (distance < innerRadius || distance > outerRadius) return null
                        val angle = ((atan2(dy, dx) * 180f / PI.toFloat()) + 360f) % 360f
                        val sweep = (angle - 135f + 360f) % 360f
                        return if (sweep <= 270f) (sweep / 270f).coerceIn(0f, 1f) else null
                    }
                    var scrubbing = false
                    detectDragGestures(
                        onDragStart = { start ->
                            scrubbing = fractionAt(start) != null
                            if (scrubbing) fractionAt(start)?.let(latestOnSeek)
                        },
                        onDragEnd = {
                            if (scrubbing) latestOnSeekFinished()
                            scrubbing = false
                        },
                        onDragCancel = {
                            if (scrubbing) latestOnSeekFinished()
                            scrubbing = false
                        },
                    ) { change, _ ->
                        if (scrubbing) {
                            fractionAt(change.position)?.let(latestOnSeek)
                            change.consume()
                        }
                    }
                },
        ) {
            val stroke = 5.dp.toPx()
            val arcDiameter = this.size.minDimension - stroke * 2f - 4.dp.toPx()
            val arcTopLeft = Offset(
                (this.size.width - arcDiameter) / 2f,
                (this.size.height - arcDiameter) / 2f,
            )
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(
                color = palette.accent.copy(alpha = 0.08f),
                radius = this.size.minDimension * 0.48f,
                center = center,
            )
            drawArc(
                color = palette.onField.copy(alpha = 0.12f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = Size(arcDiameter, arcDiameter),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.58f),
                        palette.accent,
                        palette.onAccent.copy(alpha = 0.94f),
                        palette.accent,
                    ),
                ),
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                topLeft = arcTopLeft,
                size = Size(arcDiameter, arcDiameter),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            val innerDiameter = arcDiameter - 9.dp.toPx()
            drawArc(
                color = palette.onField.copy(alpha = 0.06f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(
                    (this.size.width - innerDiameter) / 2f,
                    (this.size.height - innerDiameter) / 2f,
                ),
                size = Size(innerDiameter, innerDiameter),
                style = Stroke(width = 1.dp.toPx()),
            )
            val angle = (135f + 270f * animatedProgress) * PI.toFloat() / 180f
            val radius = arcDiameter / 2f
            val thumb = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
            drawCircle(palette.accent.copy(alpha = 0.22f), 11.dp.toPx(), thumb)
            drawCircle(Color.White.copy(alpha = 0.98f), 4.5.dp.toPx(), thumb)
        }
        AsyncImage(
            model = rememberOfflineArtworkImageRequest(artworkUrl),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize(0.78f)
                .graphicsLayer {
                    shape = CircleShape
                    clip = true
                    shadowElevation = 18.dp.toPx()
                }
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            palette.accent.copy(alpha = 0.54f),
                            Color.White.copy(alpha = 0.62f),
                        ),
                    ),
                    shape = CircleShape,
                )
                .clickable(role = Role.Button, onClick = latestOnPlayPause),
        )
    }
}

@Composable
private fun V11ProgressTimeLabels(
    currentPositionMs: Long,
    durationMs: Long,
    palette: V11Palette,
) {
    Surface(
        shape = CircleShape,
        color = palette.onField.copy(alpha = 0.055f),
        border = BorderStroke(1.dp, palette.onField.copy(alpha = 0.08f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 17.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = makeTimeString(currentPositionMs),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = palette.onField,
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(palette.accent.copy(alpha = 0.86f), CircleShape),
            )
            Text(
                text = if (durationMs > 0L) makeTimeString(durationMs) else "--:--",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.onField.copy(alpha = 0.66f),
            )
        }
    }
}

@Composable
private fun V11Header(
    queueTitle: String?,
    palette: V11Palette,
    onCollapseClick: () -> Unit,
    onLayoutClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val iconColors = IconButtonDefaults.iconButtonColors(contentColor = palette.onField)
    val iconSurfaceBorder = BorderStroke(1.dp, palette.onField.copy(alpha = 0.14f))
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = palette.onField.copy(alpha = 0.075f),
            border = iconSurfaceBorder,
        ) {
            IconButton(onClick = onCollapseClick, colors = iconColors) {
                Icon(
                    painter = painterResource(R.drawable.expand_more),
                    contentDescription = stringResource(R.string.player_collapse),
                )
            }
        }
        Box(
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = CircleShape,
                color = palette.ambient.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, palette.onField.copy(alpha = 0.13f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.now_playing),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.onField,
                        maxLines = 1,
                    )
                    if (!queueTitle.isNullOrBlank()) {
                        Text(
                            text = queueTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onField.copy(alpha = 0.68f),
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(),
                        )
                    }
                }
            }
        }
        Surface(
            shape = CircleShape,
            color = palette.onField.copy(alpha = 0.075f),
            border = iconSurfaceBorder,
        ) {
            IconButton(
                onClick = onLayoutClick,
                colors = iconColors,
                modifier = Modifier.size(42.dp),
            ) {
                V11LayoutPickerGlyph(tint = palette.onField)
            }
        }
        Surface(
            shape = CircleShape,
            color = palette.onField.copy(alpha = 0.075f),
            border = iconSurfaceBorder,
        ) {
            IconButton(onClick = onMenuClick, colors = iconColors) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = stringResource(R.string.more_label),
                )
            }
        }
    }
}

@Composable
private fun V11LayoutPickerGlyph(tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        val unit = size.width / 24f
        val stroke = Stroke(width = 1.75.dp.toPx())
        drawRoundRect(
            color = tint,
            topLeft = Offset(3f * unit, 3f * unit),
            size = Size(18f * unit, 7f * unit),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1f * unit),
            style = stroke,
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(3f * unit, 14f * unit),
            size = Size(9f * unit, 7f * unit),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1f * unit),
            style = stroke,
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(16f * unit, 14f * unit),
            size = Size(5f * unit, 7f * unit),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1f * unit),
            style = stroke,
        )
    }
}

@Composable
private fun V11ArtworkStage(
    frame: V11Frame,
    swipeState: V11SwipeState,
    canvasSource: CanvasSource?,
    canvasPrimaryUrl: String?,
    canvasFallbackUrl: String?,
    isPlaying: Boolean,
    audioSessionId: Int,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    palette: V11Palette,
    artSize: Dp,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val animationsDisabled = LocalAnimationsDisabled.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val haptic = LocalHapticFeedback.current
    val (hapticsEnabled) = rememberPreference(EnableHapticFeedbackKey, true)
    val scope = rememberCoroutineScope()

    val cardScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.9f,
        animationSpec = motion.defaultSpatialSpec(),
        label = "v11CardScale",
    )
    val coverShapeProgress = remember { Animatable(0f) }
    val coverRotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying, animationsDisabled) {
        if (!isPlaying || animationsDisabled) {
            coverShapeProgress.animateTo(0f, tween(durationMillis = 420))
        } else {
            coverShapeProgress.snapTo(0f)
            while (true) {
                // HTML reference: STEP=2.8, MOVE=1.25, speed=0.55.
                for (step in 1..7) {
                    coverShapeProgress.animateTo(
                        targetValue = step.toFloat(),
                        animationSpec = tween(durationMillis = 2_270, easing = LinearEasing),
                    )
                    kotlinx.coroutines.delay(2_820L)
                }
                coverShapeProgress.snapTo(0f)
            }
        }
    }
    LaunchedEffect(isPlaying, animationsDisabled) {
        if (!isPlaying || animationsDisabled) {
            coverRotation.snapTo(0f)
        } else {
            while (true) {
                coverRotation.animateTo(
                    targetValue = (2f * Math.PI.toFloat()),
                    animationSpec = tween(durationMillis = 52_000, easing = LinearEasing),
                )
                coverRotation.snapTo(0f)
            }
        }
    }

    val latestKey by rememberUpdatedState(frame.key)
    val latestHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val latestCanSkipNext by rememberUpdatedState(canSkipNext)
    val latestCanSkipPrevious by rememberUpdatedState(canSkipPrevious)
    val latestOnNext by rememberUpdatedState(onNext)
    val latestOnPrevious by rememberUpdatedState(onPrevious)

    val nextLabel = stringResource(R.string.next)
    val previousLabel = stringResource(R.string.player_previous)
    val playLabel = stringResource(R.string.play)
    val pauseLabel = stringResource(R.string.player_pause)
    val playStateLabel = stringResource(if (isPlaying) R.string.player_state_playing else R.string.player_state_paused)
    Box(contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = frame,
            contentKey = { it.key.id },
            transitionSpec = {
                val swipe = swipeState.direction
                val forward = if (swipe != 0) swipe > 0 else targetState.key.index >= initialState.key.index
                val sideSign = (if (forward) 1 else -1) * (if (isRtl) -1 else 1)
                val enter =
                    slideInHorizontally(motion.defaultSpatialSpec()) { full -> sideSign * full } +
                        fadeIn(motion.defaultEffectsSpec())
                val exit =
                    if (swipe != 0) {
                        fadeOut(snap())
                    } else {
                        slideOutHorizontally(motion.defaultSpatialSpec()) { full -> -sideSign * full } +
                            fadeOut(motion.fastEffectsSpec())
                    }
                enter togetherWith exit
            },
            label = "v11Artwork",
        ) { shown ->
            val shape = MorphingCoverShape(coverShapeProgress.value, coverRotation.value)
            Box(
                modifier =
                    Modifier
                        .size(artSize)
                        .graphicsLayer {
                            val drag = if (shown.key.id == swipeState.owner) swipeState.offset.value else 0f
                            translationX = drag
                            rotationZ = if (animationsDisabled) 0f else drag / artSize.toPx() * 10f
                            scaleX = cardScale
                            scaleY = cardScale
                            shadowElevation = 20.dp.toPx()
                            this.shape = shape
                            clip = true
                        }.background(palette.onField.copy(alpha = 0.12f))
                        .border(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    palette.onField.copy(alpha = 0.64f),
                                    palette.accent.copy(alpha = 0.46f),
                                    palette.onField.copy(alpha = 0.18f),
                                ),
                            ),
                            shape = shape,
                        )
                        .pointerInput(isRtl) {
                            val tracker = VelocityTracker()
                            val nextSign = if (isRtl) 1f else -1f
                            fun allowed(offset: Float): Boolean =
                                if (offset * nextSign > 0f) latestCanSkipNext else latestCanSkipPrevious
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    tracker.resetTracking()
                                    swipeState.owner = latestKey.id
                                    scope.launch { swipeState.offset.snapTo(0f) }
                                },
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    tracker.addPointerInputChange(change)
                                    val proposed = swipeState.offset.value + amount
                                    val limit = this.size.width * 0.12f
                                    val next =
                                        if (allowed(proposed)) {
                                            proposed
                                        } else {
                                            (swipeState.offset.value + amount * 0.3f).coerceIn(-limit, limit)
                                        }
                                    scope.launch { swipeState.offset.snapTo(next) }
                                },
                                onDragCancel = {
                                    scope.launch { swipeState.offset.animateTo(0f, motion.fastSpatialSpec()) }
                                },
                                onDragEnd = {
                                    val offset = swipeState.offset.value
                                    val velocity = tracker.calculateVelocity().x
                                    val width = this.size.width.toFloat()
                                    val flung = abs(velocity) > 900.dp.toPx() && sign(velocity) == sign(offset)
                                    val commit = offset != 0f && allowed(offset) && (abs(offset) > width * 0.28f || flung)
                                    scope.launch {
                                        if (!commit) {
                                            swipeState.offset.animateTo(0f, motion.fastSpatialSpec())
                                            return@launch
                                        }
                                        val startId = latestKey.id
                                        val goesNext = offset * nextSign > 0f
                                        swipeState.offset.animateTo(sign(offset) * width * 1.3f, motion.fastSpatialSpec())
                                        if (latestHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        swipeState.direction = if (goesNext) 1 else -1
                                        if (goesNext) latestOnNext() else latestOnPrevious()
                                        val changed =
                                            withTimeoutOrNull(1_500L) {
                                                snapshotFlow { latestKey.id }.first { it != startId }
                                            }
                                        swipeState.direction = 0
                                        if (changed == null) {
                                            swipeState.offset.animateTo(0f, motion.defaultSpatialSpec())
                                        } else {
                                            swipeState.offset.snapTo(0f)
                                        }
                                        swipeState.owner = null
                                    }
                                },
                            )
                        }.semantics {
                            stateDescription = playStateLabel
                            customActions =
                                buildList {
                                    if (canSkipNext) add(CustomAccessibilityAction(nextLabel) { onNext(); true })
                                    if (canSkipPrevious) add(CustomAccessibilityAction(previousLabel) { onPrevious(); true })
                                }
                        }.clickable(
                            onClickLabel = if (isPlaying) pauseLabel else playLabel,
                            role = Role.Button,
                            onClick = onPlayPause,
                        ),
            ) {
                AsyncImage(
                    model = rememberOfflineArtworkImageRequest(shown.artworkUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val drag = if (shown.key.id == swipeState.owner) swipeState.offset.value else 0f
                                translationX = -drag * 0.12f
                                scaleX = 1.12f
                                scaleY = 1.12f
                            },
                )
                if (shown.key.id == frame.key.id && (!canvasPrimaryUrl.isNullOrBlank() || !canvasFallbackUrl.isNullOrBlank())) {
                    CanvasArtworkPlayer(
                        source = canvasSource,
                        primaryUrl = canvasPrimaryUrl,
                        fallbackUrl = canvasFallbackUrl,
                        isPlaying = isPlaying,
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun V11Metadata(
    frame: V11Frame,
    swipeState: V11SwipeState,
    palette: V11Palette,
    titleStyleLevel: Int,
    onTitleClick: () -> Unit,
    onTitleLongClick: () -> Unit,
    onArtistClick: (String) -> Unit,
    onArtistLongClick: () -> Unit,
    centered: Boolean = false,
) {
    val motion = MaterialTheme.motionScheme
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val titleStyle =
        when (titleStyleLevel) {
            0 -> MaterialTheme.typography.headlineSmall
            1 -> MaterialTheme.typography.headlineMedium
            else -> MaterialTheme.typography.displaySmall
        }
    val alignedTitleStyle = titleStyle.copy(
        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
    )
    AnimatedContent(
        targetState = frame,
        contentKey = { it.key.id },
        transitionSpec = {
            val swipe = swipeState.direction
            val forward = if (swipe != 0) swipe > 0 else targetState.key.index >= initialState.key.index
            val sideSign = (if (forward) 1 else -1) * (if (isRtl) -1 else 1)
            (slideInHorizontally(motion.defaultSpatialSpec()) { full -> sideSign * full / 4 } + fadeIn(motion.defaultEffectsSpec()))
                .togetherWith(
                    slideOutHorizontally(motion.fastSpatialSpec()) { full -> -sideSign * full / 4 } + fadeOut(motion.fastEffectsSpec()),
                )
        },
        contentAlignment = Alignment.CenterStart,
        label = "v11Metadata",
        modifier = Modifier.fillMaxWidth(),
    ) { shown ->
        val mediaMetadata = shown.metadata
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            PlayerTitleText(
                title = mediaMetadata.title,
                explicit = mediaMetadata.explicit,
                color = palette.onField,
                style = alignedTitleStyle,
                fontWeight = FontWeight.Bold,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .basicMarquee()
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = tvFocusIndicationOrNull(),
                            onClick = onTitleClick,
                            onLongClick = onTitleLongClick,
                        ),
            )
            Spacer(Modifier.height(4.dp))
            ClickableArtists(
                artists = mediaMetadata.artists,
                onArtistClick = onArtistClick,
                onLongClick = onArtistLongClick,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                ),
                color = palette.onField.copy(alpha = 0.68f),
                modifier = Modifier.fillMaxWidth().basicMarquee(),
            )
        }
    }
}

@Composable
private fun V11SeekSection(
    sliderPosition: Long?,
    position: Long,
    duration: Long,
    isPlaying: Boolean,
    palette: V11Palette,
    onSliderValueChange: (Long) -> Unit,
    onSliderValueChangeFinished: () -> Unit,
) {
    val knownDuration = duration > 0L
    val (smoothFraction, displayedPosition) =
        rememberSmoothProgress(
            isPlayingProvider = { isPlaying },
            currentPositionProvider = { sliderPosition ?: position },
            totalDuration = duration.coerceAtLeast(0L),
        )
    val scrubbing = sliderPosition != null
    val timeScale by animateFloatAsState(
        targetValue = if (scrubbing) 1.18f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "v11TimeScale",
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        ZunoWaveSeekBar(
            value = smoothFraction.value,
            onValueChange = { fraction ->
                onSliderValueChange((fraction * duration.coerceAtLeast(0L)).toLong())
            },
            onValueChangeFinished = onSliderValueChangeFinished,
            enabled = knownDuration,
            isPlaying = isPlaying,
            activeColor = Color(0xFFCBD5E1),
            inactiveColor = Color.White,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (knownDuration) makeTimeString(sliderPosition ?: displayedPosition.value) else "--:--",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (scrubbing) palette.accent else palette.onField.copy(alpha = 0.78f),
                maxLines = 1,
                modifier =
                    Modifier.graphicsLayer {
                        scaleX = timeScale
                        scaleY = timeScale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    },
            )
            Text(
                text = if (knownDuration) makeTimeString(duration) else "--:--",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = palette.onField.copy(alpha = 0.78f),
                maxLines = 1,
            )
        }
    }
}


@Composable
private fun V11LinearSeekSection(
    sliderPosition: Long?,
    position: Long,
    duration: Long,
    isPlaying: Boolean,
    palette: V11Palette,
    onSliderValueChange: (Long) -> Unit,
    onSliderValueChangeFinished: () -> Unit,
) {
    val knownDuration = duration > 0L
    val (smoothFraction, displayedPosition) =
        rememberSmoothProgress(
            isPlayingProvider = { isPlaying },
            currentPositionProvider = { sliderPosition ?: position },
            totalDuration = duration.coerceAtLeast(0L),
        )
    val current = sliderPosition ?: displayedPosition.value
    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = smoothFraction.value.coerceIn(0f, 1f),
            onValueChange = { fraction ->
                if (knownDuration) onSliderValueChange((fraction * duration).toLong())
            },
            onValueChangeFinished = onSliderValueChangeFinished,
            enabled = knownDuration,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.onField.copy(alpha = 0.20f),
                disabledThumbColor = palette.onField.copy(alpha = 0.30f),
                disabledActiveTrackColor = palette.onField.copy(alpha = 0.20f),
            ),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (knownDuration) makeTimeString(current) else "--:--",
                style = MaterialTheme.typography.labelLarge,
                color = palette.onField.copy(alpha = 0.78f),
            )
            Text(
                text = if (knownDuration) makeTimeString(duration) else "--:--",
                style = MaterialTheme.typography.labelLarge,
                color = palette.onField.copy(alpha = 0.78f),
            )
        }
    }
}

@Composable
private fun V11TransportGroup(
    isPlaying: Boolean,
    isBuffering: Boolean,
    isEnded: Boolean,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    palette: V11Palette,
    height: Dp,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    val previousLabel = stringResource(R.string.player_previous)
    val nextLabel = stringResource(R.string.next)
    val playPauseLabel = stringResource(if (isPlaying) R.string.player_pause else R.string.play)
    val playStateLabel = stringResource(if (isPlaying) R.string.player_state_playing else R.string.player_state_paused)
    val tonal = palette.onField.copy(alpha = 0.09f)
    val playSurface = palette.accent
    val playContent = palette.onAccent
    val motion = MaterialTheme.motionScheme

    ButtonGroup(
        overflowIndicator = { menuState ->
            IconButton(
                onClick = { if (menuState.isShowing) menuState.dismiss() else menuState.show() },
                shapes = IconButtonDefaults.shapes(),
                colors = IconButtonDefaults.iconButtonColors(contentColor = palette.onField),
            ) {
                Icon(painterResource(R.drawable.more_horiz), contentDescription = stringResource(R.string.more_label))
            }
        },
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        customItem(
            buttonGroupContent = {
                val interaction = remember { MutableInteractionSource() }
                V11MorphButton(
                    onClick = onPrevious,
                    enabled = canSkipPrevious,
                    containerColor = tonal,
                    contentColor = palette.onField,
                    height = height,
                    restingRound = true,
                    interactionSource = interaction,
                    modifier = Modifier.weight(1f).animateWidth(interaction),
                ) {
                    Icon(painterResource(R.drawable.skip_previous), contentDescription = previousLabel, modifier = Modifier.size(height * 0.4f))
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    text = { Text(previousLabel) },
                    enabled = canSkipPrevious,
                    leadingIcon = { Icon(painterResource(R.drawable.skip_previous), contentDescription = null) },
                    onClick = {
                        onPrevious()
                        menuState.dismiss()
                    },
                )
            },
        )
        customItem(
            buttonGroupContent = {
                val interaction = remember { MutableInteractionSource() }
                V11MorphButton(
                    onClick = onPlayPause,
                    enabled = true,
                    containerColor = playSurface,
                    contentColor = playContent,
                    height = height,
                    restingRound = true,
                    interactionSource = interaction,
                    modifier =
                        Modifier
                            .weight(2.8f)
                            .animateWidth(interaction)
                            .semantics { stateDescription = playStateLabel },
                ) {
                    AnimatedContent(
                        targetState = Triple(isBuffering, isPlaying, isEnded),
                        transitionSpec = {
                            (scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()))
                                .togetherWith(scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()))
                        },
                        label = "v11PlayIcon",
                    ) { (buffering, playing, ended) ->
                        if (buffering) {
                            LoadingIndicator(
                                color = playContent,
                                modifier = Modifier.size(height * 0.56f),
                            )
                        } else {
                            Icon(
                                painter =
                                    painterResource(
                                        when {
                                            ended -> R.drawable.replay
                                            playing -> R.drawable.pause
                                            else -> R.drawable.play
                                        },
                                    ),
                                contentDescription = playPauseLabel,
                                modifier = Modifier.size(height * 0.46f),
                            )
                        }
                    }
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    text = { Text(playPauseLabel) },
                    leadingIcon = {
                        Icon(painterResource(if (isPlaying) R.drawable.pause else R.drawable.play), contentDescription = null)
                    },
                    onClick = {
                        onPlayPause()
                        menuState.dismiss()
                    },
                )
            },
        )
        customItem(
            buttonGroupContent = {
                val interaction = remember { MutableInteractionSource() }
                V11MorphButton(
                    onClick = onNext,
                    enabled = canSkipNext,
                    containerColor = tonal,
                    contentColor = palette.onField,
                    height = height,
                    restingRound = true,
                    interactionSource = interaction,
                    modifier = Modifier.weight(1f).animateWidth(interaction),
                ) {
                    Icon(painterResource(R.drawable.skip_next), contentDescription = nextLabel, modifier = Modifier.size(height * 0.4f))
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    text = { Text(nextLabel) },
                    enabled = canSkipNext,
                    leadingIcon = { Icon(painterResource(R.drawable.skip_next), contentDescription = null) },
                    onClick = {
                        onNext()
                        menuState.dismiss()
                    },
                )
            },
        )
    }
}

@Composable
private fun V11MorphButton(
    onClick: () -> Unit,
    enabled: Boolean,
    containerColor: Color,
    contentColor: Color,
    height: Dp,
    restingRound: Boolean,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue =
            when {
                pressed -> height * 0.2f
                restingRound -> height / 2
                else -> height * 0.3f
            },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "v11ButtonCorner",
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        color = if (enabled) containerColor else containerColor.copy(alpha = containerColor.alpha * 0.4f),
        contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
        interactionSource = interactionSource,
        modifier = modifier.height(height),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun V11ReferenceTransportGroup(
    layout: V11PlayerLayout,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isEnded: Boolean,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    palette: V11Palette,
    height: Dp,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    val mono = layout == V11PlayerLayout.MONO_ARC
    val soft = layout == V11PlayerLayout.SOFT_NEUMORPHIC
    val sideSize = maxOf(height * 0.78f, 48.dp)
    val playSize = maxOf(height * 1.12f, 72.dp)
    val sideColor = when {
        mono -> Color(0xFFE4E7EA)
        soft -> Color(0xFFE9DFC9)
        else -> Color.Transparent
    }
    val playColor = when {
        mono -> Color(0xFF222222)
        soft -> Color(0xFFE5D5B6)
        else -> Color(0xFFD95B68)
    }
    val sideContent = when {
        soft -> Color(0xFF6F5D3B)
        mono -> Color(0xFF171717)
        else -> palette.onField
    }
    val playContent = when {
        mono -> Color.White
        soft -> Color(0xFF6A5734)
        else -> Color.White
    }
    val borderColor = when {
        soft -> Color.White.copy(alpha = 0.78f)
        mono -> Color.White.copy(alpha = 0.94f)
        else -> palette.accent.copy(alpha = 0.24f)
    }
    val elevation = if (soft) 10.dp else if (mono) 4.dp else 5.dp
    val playElevation = if (soft) 15.dp else if (mono) 13.dp else 13.dp
    val playStateLabel = stringResource(
        if (isPlaying) R.string.player_state_playing else R.string.player_state_paused,
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (mono) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(60.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.66f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.94f)),
            ) {}
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (mono) 12.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onPrevious,
                enabled = canSkipPrevious,
                modifier = Modifier.size(sideSize),
                shape = CircleShape,
                color = sideColor,
                contentColor = sideContent,
                border = if (borderColor == Color.Transparent) null else BorderStroke(1.dp, borderColor),
                shadowElevation = elevation,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = stringResource(R.string.player_previous),
                        modifier = Modifier.size(sideSize * 0.42f),
                    )
                }
            }
            Surface(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(playSize)
                    .semantics {
                        stateDescription = playStateLabel
                    },
                shape = CircleShape,
                color = playColor,
                contentColor = playContent,
                border = BorderStroke(1.dp, borderColor.copy(alpha = if (soft) 0.95f else 0.5f)),
                shadowElevation = playElevation,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isBuffering) {
                        LoadingIndicator(
                            color = playContent,
                            modifier = Modifier.size(playSize * 0.40f),
                        )
                    } else {
                        Icon(
                            painter = painterResource(
                                when {
                                    isEnded -> R.drawable.replay
                                    isPlaying -> R.drawable.pause
                                    else -> R.drawable.play
                                },
                            ),
                            contentDescription = stringResource(
                                if (isPlaying) R.string.player_pause else R.string.play,
                            ),
                            modifier = Modifier.size(playSize * 0.42f),
                        )
                    }
                }
            }
            Surface(
                onClick = onNext,
                enabled = canSkipNext,
                modifier = Modifier.size(sideSize),
                shape = CircleShape,
                color = sideColor,
                contentColor = sideContent,
                border = if (borderColor == Color.Transparent) null else BorderStroke(1.dp, borderColor),
                shadowElevation = elevation,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = stringResource(R.string.next),
                        modifier = Modifier.size(sideSize * 0.42f),
                    )
                }
            }
        }
    }
}

@Composable
private fun V11ActionToolbar(
    palette: V11Palette,
    liked: Boolean,
    sleepTimerEnabled: Boolean,
    sleepTimerTimeLeft: Long,
    showSleepCountdown: Boolean,
    onQueueClick: () -> Unit,
    onLyricsClick: () -> Unit,
    onFlowClick: () -> Unit,
    flowEnabled: Boolean,
    onLikeClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onSleepTimerClick: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val animationsDisabled = LocalAnimationsDisabled.current
    val scope = rememberCoroutineScope()
    val likeScale = remember { Animatable(1f) }
    val countdown = makeTimeString(sleepTimerTimeLeft.coerceAtLeast(0L))
    val sleepDescription =
        if (sleepTimerEnabled) {
            stringResource(R.string.player_sleep_timer_remaining, countdown)
        } else {
            stringResource(R.string.sleep_timer)
        }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .height(54.dp),
        shape = CircleShape,
        // A translucent surface tinted by the active artwork palette, never a fixed black bar.
        color = palette.ambient.copy(alpha = 0.20f),
        contentColor = palette.onField,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    palette.onField.copy(alpha = 0.24f),
                    palette.accent.copy(alpha = 0.32f),
                    palette.onField.copy(alpha = 0.10f),
                ),
            ),
        ),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val iconColors =
                IconButtonDefaults.iconButtonColors(
                    contentColor = palette.onField.copy(alpha = 0.78f),
                )
            IconButton(onClick = onQueueClick, colors = iconColors) {
                Icon(painterResource(R.drawable.queue_music), contentDescription = stringResource(R.string.queue))
            }
            IconButton(onClick = onLyricsClick, colors = iconColors) {
                Icon(painterResource(R.drawable.lyrics), contentDescription = stringResource(R.string.lyrics))
            }
            IconButton(
                onClick = onFlowClick,
                enabled = flowEnabled,
                colors = iconColors,
            ) {
                Icon(painterResource(R.drawable.radio), contentDescription = stringResource(R.string.zuno_flow))
            }
            IconButton(
                onClick = {
                    onLikeClick()
                    if (!animationsDisabled) {
                        scope.launch {
                            likeScale.snapTo(0.6f)
                            likeScale.animateTo(1f, motion.fastSpatialSpec())
                        }
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = if (liked) palette.accent else palette.onField.copy(alpha = 0.78f),
                ),
            ) {
                Icon(
                    painter = painterResource(if (liked) R.drawable.favorite else R.drawable.favorite_border),
                    contentDescription = stringResource(if (liked) R.string.action_remove_like else R.string.action_like),
                    modifier = Modifier.graphicsLayer {
                        scaleX = likeScale.value
                        scaleY = likeScale.value
                    },
                )
            }
            IconButton(onClick = onAddToPlaylistClick, colors = iconColors) {
                Icon(painterResource(R.drawable.library_add), contentDescription = stringResource(R.string.add_to_playlist))
            }
            IconButton(
                onClick = onSleepTimerClick,
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = if (sleepTimerEnabled) palette.accent else palette.onField.copy(alpha = 0.78f),
                ),
                modifier = Modifier.semantics { this.stateDescription = sleepDescription },
            ) {
                Icon(painterResource(R.drawable.bedtime), contentDescription = sleepDescription)
            }
        }
    }
}
