package com.md3eval.pulse.ui

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.md3eval.pulse.data.INITIAL_LIKED_MASK
import com.md3eval.pulse.data.INITIAL_POSITION_SECONDS
import com.md3eval.pulse.data.INITIAL_TRACK_INDEX
import com.md3eval.pulse.data.Playlist
import com.md3eval.pulse.data.PulsePlaylists
import com.md3eval.pulse.data.PulseTracks
import com.md3eval.pulse.data.RepeatMode
import com.md3eval.pulse.data.Track
import com.md3eval.pulse.data.formatTime
import com.md3eval.pulse.data.isLiked
import com.md3eval.pulse.data.nextIndex
import com.md3eval.pulse.data.previousIndex
import com.md3eval.pulse.data.toggleLiked
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** True when the system animator duration scale is 0 ("Remove animations"). */
val LocalReducedMotion = compositionLocalOf { false }

private enum class PulseScreen { NowPlaying, Queue }

@Composable
fun PulseApp(reducedMotionOverride: Boolean? = null) {
    val systemReducedMotion = rememberReducedMotion()
    val reducedMotion = reducedMotionOverride ?: systemReducedMotion

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        PulseRoot()
    }
}

@Composable
private fun PulseRoot() {
    val cs = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentIndex by rememberSaveable { mutableStateOf(INITIAL_TRACK_INDEX) }
    var positionSeconds by rememberSaveable { mutableStateOf(INITIAL_POSITION_SECONDS) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var likedMask by rememberSaveable { mutableStateOf(INITIAL_LIKED_MASK) }
    var shuffleOn by rememberSaveable { mutableStateOf(false) }
    var repeatName by rememberSaveable { mutableStateOf(RepeatMode.All.name) }
    var selectedPlaylist by rememberSaveable { mutableStateOf(-1) }
    var screenName by rememberSaveable { mutableStateOf(PulseScreen.NowPlaying.name) }

    val repeatMode = RepeatMode.valueOf(repeatName)
    val currentTrack = PulseTracks[currentIndex]

    // Simulated progress while playing; the initial position is fixed by the brief.
    LaunchedEffect(isPlaying, currentIndex) {
        if (isPlaying) {
            val duration = PulseTracks[currentIndex].durationSeconds
            while (true) {
                delay(1_000)
                val next = (positionSeconds + 1f).coerceAtMost(duration)
                if (next != positionSeconds) {
                    positionSeconds = next
                }
            }
        }
    }

    Scaffold(
        containerColor = cs.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 840.dp
                val motion = MaterialTheme.motionScheme
                val reduced = LocalReducedMotion.current
                val currentScreenName = if (isWide) PulseScreen.NowPlaying.name else screenName

                val selectTrack: (Int) -> Unit = { index ->
                    if (index != currentIndex) {
                        currentIndex = index
                        positionSeconds = 0f
                    }
                    if (!isWide) {
                        screenName = PulseScreen.NowPlaying.name
                    }
                }

                val toggleLike: () -> Unit = {
                    likedMask = toggleLiked(likedMask, currentIndex)
                }

                val toggleShuffle: () -> Unit = { shuffleOn = !shuffleOn }
                val cycleRepeat: () -> Unit = { repeatName = repeatMode.next().name }

                val selectPlaylist: (Int) -> Unit = { index ->
                    selectedPlaylist = index
                    val played = PulsePlaylists[index]
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            "\"${played.name}\" playlist selected · ${played.trackCount} tracks",
                        )
                    }
                }

                BackHandler(enabled = !isWide && screenName == PulseScreen.Queue.name) {
                    screenName = PulseScreen.NowPlaying.name
                }

                if (isWide) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NowPlayingPane(
                            track = currentTrack,
                            isPlaying = isPlaying,
                            positionSeconds = positionSeconds,
                            liked = isLiked(likedMask, currentIndex),
                            shuffleOn = shuffleOn,
                            repeatMode = repeatMode,
                            onPlayPause = { isPlaying = !isPlaying },
                            onPrevious = {
                                val index = previousIndex(currentIndex, PulseTracks.size)
                                currentIndex = index
                                positionSeconds = 0f
                            },
                            onNext = {
                                val index = nextIndex(currentIndex, PulseTracks.size)
                                currentIndex = index
                                positionSeconds = 0f
                            },
                            onSeek = { positionSeconds = it.coerceIn(0f, currentTrack.durationSeconds) },
                            onToggleLike = toggleLike,
                            onToggleShuffle = toggleShuffle,
                            onCycleRepeat = cycleRepeat,
                            onOpenQueue = null,
                            wide = true,
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight(),
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            color = cs.outlineVariant,
                        )
                        QueuePane(
                            tracks = PulseTracks,
                            currentIndex = currentIndex,
                            isPlaying = isPlaying,
                            playlists = PulsePlaylists,
                            selectedPlaylist = selectedPlaylist,
                            onSelectTrack = selectTrack,
                            onSelectPlaylist = selectPlaylist,
                            onBack = null,
                            showBack = false,
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight(),
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = currentScreenName,
                        transitionSpec = {
                            if (reduced) {
                                fadeIn(snap<Float>()) togetherWith fadeOut(snap<Float>())
                            } else if (targetState == PulseScreen.Queue.name) {
                                (
                                    slideInHorizontally(motion.defaultSpatialSpec<IntOffset>()) { it / 4 } +
                                        fadeIn(motion.defaultEffectsSpec<Float>())
                                    ) togetherWith fadeOut(motion.fastEffectsSpec<Float>())
                            } else {
                                (
                                    slideInHorizontally(motion.defaultSpatialSpec<IntOffset>()) { -it / 4 } +
                                        fadeIn(motion.defaultEffectsSpec<Float>())
                                    ) togetherWith fadeOut(motion.fastEffectsSpec<Float>())
                            }
                        },
                        label = "screen",
                    ) { screen ->
                        if (screen == PulseScreen.Queue.name) {
                            QueuePane(
                                tracks = PulseTracks,
                                currentIndex = currentIndex,
                                isPlaying = isPlaying,
                                playlists = PulsePlaylists,
                                selectedPlaylist = selectedPlaylist,
                                onSelectTrack = selectTrack,
                                onSelectPlaylist = selectPlaylist,
                                onBack = { screenName = PulseScreen.NowPlaying.name },
                                showBack = true,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            NowPlayingPane(
                                track = currentTrack,
                                isPlaying = isPlaying,
                                positionSeconds = positionSeconds,
                                liked = isLiked(likedMask, currentIndex),
                                shuffleOn = shuffleOn,
                                repeatMode = repeatMode,
                                onPlayPause = { isPlaying = !isPlaying },
                                onPrevious = {
                                    val index = previousIndex(currentIndex, PulseTracks.size)
                                    currentIndex = index
                                    positionSeconds = 0f
                                },
                                onNext = {
                                    val index = nextIndex(currentIndex, PulseTracks.size)
                                    currentIndex = index
                                    positionSeconds = 0f
                                },
                                onSeek = { positionSeconds = it.coerceIn(0f, currentTrack.durationSeconds) },
                                onToggleLike = toggleLike,
                                onToggleShuffle = toggleShuffle,
                                onCycleRepeat = cycleRepeat,
                                onOpenQueue = { screenName = PulseScreen.Queue.name },
                                wide = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val reduced = remember { mutableStateOf(!ValueAnimator.areAnimatorsEnabled()) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced.value = !ValueAnimator.areAnimatorsEnabled()
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose {
            context.contentResolver.unregisterContentObserver(observer)
        }
    }
    return reduced.value
}

@Composable
private fun NowPlayingPane(
    track: Track,
    isPlaying: Boolean,
    positionSeconds: Float,
    liked: Boolean,
    shuffleOn: Boolean,
    repeatMode: RepeatMode,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenQueue: (() -> Unit)?,
    wide: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NowPlayingHeader()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Artwork(
                track = track,
                maxSize = if (wide) 264.dp else 300.dp,
            )
            Spacer(Modifier.height(20.dp))
            TrackInfo(track = track)
        }
        TransportDock(
            track = track,
            isPlaying = isPlaying,
            positionSeconds = positionSeconds,
            liked = liked,
            shuffleOn = shuffleOn,
            repeatMode = repeatMode,
            onPlayPause = onPlayPause,
            onPrevious = onPrevious,
            onNext = onNext,
            onSeek = onSeek,
            onToggleLike = onToggleLike,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onOpenQueue = onOpenQueue,
        )
    }
}

@Composable
private fun NowPlayingHeader(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PULSE",
                style = MaterialTheme.typography.labelMedium,
                color = cs.primary,
                letterSpacing = 2.sp,
                maxLines = 1,
            )
            Text(
                text = "Now Playing",
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Artwork(
    track: Track,
    maxSize: Dp,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalReducedMotion.current
    val motion = MaterialTheme.motionScheme
    val colorSpec = if (reduced) snap<Color>() else motion.defaultEffectsSpec<Color>()
    val startColor by animateColorAsState(track.artStart, colorSpec, label = "artStart")
    val endColor by animateColorAsState(track.artEnd, colorSpec, label = "artEnd")

    Box(
        modifier = modifier
            .widthIn(max = maxSize)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .clearAndSetSemantics { contentDescription = "Album artwork for ${track.album}" },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .border(1.5.dp, Color.White.copy(alpha = 0.30f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(132.dp)
                .background(Color.Black.copy(alpha = 0.22f), CircleShape),
        )
        Text(
            text = track.initials,
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            ),
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun TrackInfo(track: Track, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val reduced = LocalReducedMotion.current

    AnimatedContent(
        targetState = track,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = {
            val base = if (reduced) {
                fadeIn(snap<Float>()) togetherWith fadeOut(snap<Float>())
            } else {
                (fadeIn(motion.fastEffectsSpec<Float>()) +
                    slideInVertically(motion.fastSpatialSpec<IntOffset>()) { it / 10 }) togetherWith
                    (fadeOut(motion.fastEffectsSpec<Float>()) +
                        slideOutVertically(motion.fastSpatialSpec<IntOffset>()) { -it / 10 })
            }
            base.using(
                SizeTransform(
                    clip = false,
                    sizeAnimationSpec = { _, _ ->
                        if (reduced) snap<IntSize>() else motion.fastSpatialSpec<IntSize>()
                    },
                ),
            )
        },
        contentAlignment = Alignment.TopCenter,
        label = "trackInfo",
    ) { shown ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = shown.title,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                color = cs.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = shown.artist,
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = shown.album,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransportDock(
    track: Track,
    isPlaying: Boolean,
    positionSeconds: Float,
    liked: Boolean,
    shuffleOn: Boolean,
    repeatMode: RepeatMode,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenQueue: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val reduced = LocalReducedMotion.current
    val dockColor by animateColorAsState(
        targetValue = lerp(cs.surfaceContainer, track.artStart, 0.22f),
        animationSpec = if (reduced) snap<Color>() else motion.defaultEffectsSpec<Color>(),
        label = "dockTint",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = dockColor,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusRow(
                    isPlaying = isPlaying,
                    shuffleOn = shuffleOn,
                    repeatMode = repeatMode,
                )
                TimeRow(
                    positionSeconds = positionSeconds,
                    durationSeconds = track.durationSeconds,
                )
                SeekSlider(
                    positionSeconds = positionSeconds,
                    durationSeconds = track.durationSeconds,
                    onSeek = onSeek,
                )
                TransportRow(
                    isPlaying = isPlaying,
                    shuffleOn = shuffleOn,
                    repeatMode = repeatMode,
                    onPlayPause = onPlayPause,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                )
                SecondaryActionsRow(
                    trackTitle = track.title,
                    liked = liked,
                    onToggleLike = onToggleLike,
                    onOpenQueue = onOpenQueue,
                )
            }
        }
    }
}

@Composable
private fun StatusRow(
    isPlaying: Boolean,
    shuffleOn: Boolean,
    repeatMode: RepeatMode,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = if (isPlaying) cs.primary else cs.inverseSurface,
            contentColor = if (isPlaying) cs.onPrimary else cs.inverseOnSurface,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = if (isPlaying) PulseIcons.Pause else PulseIcons.Play,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (isPlaying) "Playing" else "Paused",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
        Text(
            text = "Shuffle ${if (shuffleOn) "on" else "off"} · Repeat ${repeatMode.label}",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TimeRow(
    positionSeconds: Float,
    durationSeconds: Float,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatTime(positionSeconds),
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSurface,
            maxLines = 1,
        )
        Text(
            text = formatTime(durationSeconds),
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SeekSlider(
    positionSeconds: Float,
    durationSeconds: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Slider(
        value = positionSeconds.coerceIn(0f, durationSeconds),
        onValueChange = onSeek,
        valueRange = 0f..durationSeconds,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics {
                contentDescription = "Playback position"
                stateDescription = "${formatTime(positionSeconds)} of ${formatTime(durationSeconds)}"
            },
        colors = SliderDefaults.colors(
            thumbColor = cs.primary,
            activeTrackColor = cs.primary,
            inactiveTrackColor = cs.onSurfaceVariant.copy(alpha = 0.28f),
            activeTickColor = cs.onPrimary,
            inactiveTickColor = cs.onSurfaceVariant,
        ),
    )
}

@Composable
private fun TransportRow(
    isPlaying: Boolean,
    shuffleOn: Boolean,
    repeatMode: RepeatMode,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconToggleButton(
            checked = shuffleOn,
            onCheckedChange = { onToggleShuffle() },
            modifier = Modifier
                .size(48.dp)
                .semantics { stateDescription = if (shuffleOn) "Shuffle on" else "Shuffle off" },
        ) {
            Icon(
                imageVector = PulseIcons.Shuffle,
                contentDescription = "Shuffle",
                modifier = Modifier.size(24.dp),
                tint = if (shuffleOn) cs.primary else cs.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(52.dp),
        ) {
            Icon(
                imageVector = PulseIcons.SkipPrevious,
                contentDescription = "Previous track",
                modifier = Modifier.size(30.dp),
                tint = cs.onSurface,
            )
        }
        PlayPauseButton(
            isPlaying = isPlaying,
            onClick = onPlayPause,
            modifier = Modifier.size(80.dp),
        )
        IconButton(
            onClick = onNext,
            modifier = Modifier.size(52.dp),
        ) {
            Icon(
                imageVector = PulseIcons.SkipNext,
                contentDescription = "Next track",
                modifier = Modifier.size(30.dp),
                tint = cs.onSurface,
            )
        }
        IconToggleButton(
            checked = repeatMode != RepeatMode.Off,
            onCheckedChange = { onCycleRepeat() },
            modifier = Modifier
                .size(48.dp)
                .semantics { stateDescription = "Repeat ${repeatMode.label}" },
        ) {
            Icon(
                imageVector = when (repeatMode) {
                    RepeatMode.Off -> PulseIcons.RepeatOff
                    RepeatMode.All -> PulseIcons.Repeat
                    RepeatMode.One -> PulseIcons.RepeatOne
                },
                contentDescription = "Repeat",
                modifier = Modifier.size(24.dp),
                tint = if (repeatMode != RepeatMode.Off) cs.primary else cs.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val reduced = LocalReducedMotion.current
    val corner by animateDpAsState(
        targetValue = if (isPlaying) 24.dp else 40.dp,
        animationSpec = if (reduced) snap<Dp>() else motion.fastSpatialSpec<Dp>(),
        label = "playPauseShape",
    )

    Surface(
        onClick = onClick,
        modifier = modifier.semantics {
            contentDescription = if (isPlaying) "Pause" else "Play"
            stateDescription = if (isPlaying) "Playing" else "Paused"
        },
        shape = RoundedCornerShape(corner),
        color = cs.primary,
        contentColor = cs.onPrimary,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    val fade = if (reduced) snap<Float>() else motion.fastEffectsSpec<Float>()
                    val scale = if (reduced) snap<Float>() else motion.fastSpatialSpec<Float>()
                    (fadeIn(fade) + scaleIn(scale, initialScale = 0.6f)) togetherWith
                        (fadeOut(fade) + scaleOut(scale, targetScale = 0.6f))
                },
                label = "playPauseIcon",
            ) { playing ->
                Icon(
                    imageVector = if (playing) PulseIcons.Pause else PulseIcons.Play,
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                    tint = cs.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun SecondaryActionsRow(
    trackTitle: String,
    liked: Boolean,
    onToggleLike: () -> Unit,
    onOpenQueue: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LikeToggle(
            liked = liked,
            trackTitle = trackTitle,
            onToggle = onToggleLike,
            modifier = if (onOpenQueue != null) {
                Modifier.weight(1f)
            } else {
                Modifier.widthIn(min = 160.dp, max = 220.dp)
            },
        )
        if (onOpenQueue != null) {
            PillButton(
                text = "Queue",
                icon = PulseIcons.QueueMusic,
                onClick = onOpenQueue,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LikeToggle(
    liked: Boolean,
    trackTitle: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val reduced = LocalReducedMotion.current
    val container by animateColorAsState(
        targetValue = if (liked) cs.primary else cs.inverseSurface,
        animationSpec = if (reduced) snap<Color>() else motion.fastEffectsSpec<Color>(),
        label = "likeContainer",
    )
    val contentColor = if (liked) cs.onPrimary else cs.inverseOnSurface

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(container)
            .toggleable(
                value = liked,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .semantics {
                contentDescription = if (liked) "Unlike $trackTitle" else "Like $trackTitle"
                stateDescription = if (liked) "Liked" else "Not liked"
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (liked) PulseIcons.Favorite else PulseIcons.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = contentColor,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (liked) "Liked" else "Like",
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PillButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(cs.secondary)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = cs.onSecondary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QueuePane(
    tracks: List<Track>,
    currentIndex: Int,
    isPlaying: Boolean,
    playlists: List<Playlist>,
    selectedPlaylist: Int,
    onSelectTrack: (Int) -> Unit,
    onSelectPlaylist: (Int) -> Unit,
    onBack: (() -> Unit)?,
    showBack: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxSize()) {
        QueueHeader(
            showBack = showBack,
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        ) {
            item(key = "queue-header") {
                SectionHeader(
                    title = "Up next",
                    subtitle = "${tracks.size} tracks · in queue order",
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            item(key = "queue-list") {
                Surface(
                    color = cs.surfaceContainerLow,
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        tracks.forEachIndexed { index, track ->
                            QueueRow(
                                track = track,
                                isCurrent = index == currentIndex,
                                isPlaying = isPlaying,
                                onClick = { onSelectTrack(index) },
                            )
                            if (index != tracks.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = cs.outlineVariant.copy(alpha = 0.6f),
                                )
                            }
                        }
                    }
                }
            }
            item(key = "playlists-header") {
                Column {
                    Spacer(Modifier.height(20.dp))
                    SectionHeader(
                        title = "Playlists",
                        subtitle = "${playlists.size} saved collections",
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
            item(key = "playlists-list") {
                Surface(
                    color = cs.surfaceContainerLow,
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        playlists.forEachIndexed { index, playlist ->
                            PlaylistRow(
                                playlist = playlist,
                                selected = index == selectedPlaylist,
                                onClick = { onSelectPlaylist(index) },
                            )
                            if (index != playlists.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = cs.outlineVariant.copy(alpha = 0.6f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueHeader(
    showBack: Boolean,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (showBack) 8.dp else 20.dp, vertical = 8.dp)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack && onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = PulseIcons.ArrowBack,
                    contentDescription = "Back to Now Playing",
                    tint = cs.onSurface,
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = if (showBack) 4.dp else 0.dp),
        ) {
            Text(
                text = "QUEUE",
                style = MaterialTheme.typography.labelMedium,
                color = cs.primary,
                letterSpacing = 2.sp,
                maxLines = 1,
            )
            Text(
                text = "Queue & Library",
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = cs.onSurface,
            modifier = Modifier.semantics { heading() },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QueueRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val reduced = LocalReducedMotion.current
    val background by animateColorAsState(
        targetValue = if (isCurrent) cs.secondaryContainer else Color.Transparent,
        animationSpec = if (reduced) snap<Color>() else motion.fastEffectsSpec<Color>(),
        label = "queueRowBackground",
    )
    val titleColor = if (isCurrent) cs.onSecondaryContainer else cs.onSurface
    val metaColor = if (isCurrent) cs.onSecondaryContainer else cs.onSurfaceVariant
    val duration = formatTime(track.durationSeconds)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "${track.title} by ${track.artist}, $duration"
                stateDescription = when {
                    isCurrent && isPlaying -> "Current track, playing"
                    isCurrent -> "Current track, paused"
                    else -> "In queue"
                }
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QueueArtwork(
            track = track,
            isCurrent = isCurrent,
            isPlaying = isPlaying,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodySmall,
                color = metaColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (isCurrent) {
                Text(
                    text = if (isPlaying) "Playing now" else "Paused · current track",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = duration,
            style = MaterialTheme.typography.labelLarge,
            color = metaColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun QueueArtwork(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Box(modifier = modifier.size(48.dp)) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(track.artStart, track.artEnd)))
                .clearAndSetSemantics { },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = track.initials,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
            )
        }
        if (isCurrent) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) PulseIcons.Pause else PulseIcons.Play,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = cs.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun PlaylistRow(
    playlist: Playlist,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val reduced = LocalReducedMotion.current
    val background by animateColorAsState(
        targetValue = if (selected) cs.secondaryContainer else Color.Transparent,
        animationSpec = if (reduced) snap<Color>() else motion.fastEffectsSpec<Color>(),
        label = "playlistRowBackground",
    )
    val titleColor = if (selected) cs.onSecondaryContainer else cs.onSurface
    val metaColor = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant
    val badgeContainer = if (selected) cs.onSecondaryContainer.copy(alpha = 0.14f) else cs.surfaceContainerHighest
    val badgeContent = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "${playlist.name} playlist, ${playlist.trackCount} tracks"
                stateDescription = if (selected) "Selected" else "Not selected"
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(badgeContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = PulseIcons.PlaylistPlay,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = badgeContent,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${playlist.trackCount} tracks",
                style = MaterialTheme.typography.bodySmall,
                color = metaColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Text(
                    text = "Selected",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = PulseIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = titleColor,
            )
        }
    }
}
