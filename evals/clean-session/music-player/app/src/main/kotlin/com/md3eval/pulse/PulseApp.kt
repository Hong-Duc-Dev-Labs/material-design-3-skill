package com.md3eval.pulse

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PulseDestination { NowPlaying, Queue }

val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun PulseApp(
    reducedMotionOverride: Boolean? = null,
    simulateProgress: Boolean = true,
) {
    val context = LocalContext.current
    val systemReducedMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    val reducedMotion = reducedMotionOverride ?: systemReducedMotion

    var state by rememberSaveable(stateSaver = PlaybackStateSaver) { mutableStateOf(PlaybackState()) }
    var destination by rememberSaveable { mutableStateOf(PulseDestination.NowPlaying) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.isPlaying, simulateProgress) {
        if (!simulateProgress) return@LaunchedEffect
        while (state.isPlaying) {
            delay(1_000L)
            state = state.tick()
        }
    }

    val openQueue: () -> Unit = { destination = PulseDestination.Queue }
    val closeQueue: () -> Unit = { destination = PulseDestination.NowPlaying }
    val onSelectTrack: (Int) -> Unit = { index ->
        state = state.selectTrack(index)
        destination = PulseDestination.NowPlaying
    }
    val onPlaylistClick: (Playlist) -> Unit = { playlist ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("${playlist.name} · ${playlist.trackCount} tracks")
        }
    }

    val onTogglePlay: () -> Unit = { state = state.togglePlay() }
    val onNext: () -> Unit = { state = state.nextTrack() }
    val onPrevious: () -> Unit = { state = state.previousTrack() }
    val onSeek: (Int) -> Unit = { state = state.seekTo(it) }
    val onToggleLike: () -> Unit = { state = state.toggleLike() }
    val onToggleShuffle: () -> Unit = { state = state.toggleShuffle() }
    val onCycleRepeat: () -> Unit = { state = state.cycleRepeat() }

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            val twoPane = maxWidth >= 840.dp
            if (twoPane) {
                Row(Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(Modifier.widthIn(max = 620.dp).fillMaxWidth().fillMaxHeight()) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = MaterialTheme.colorScheme.surface,
                                topBar = { PulseTopBar(title = "Pulse") },
                                bottomBar = {
                                    TransportDock(
                                        state = state,
                                        onTogglePlay = onTogglePlay,
                                        onNext = onNext,
                                        onPrevious = onPrevious,
                                        onSeek = onSeek,
                                        onToggleShuffle = onToggleShuffle,
                                        onCycleRepeat = onCycleRepeat,
                                    )
                                },
                            ) { padding ->
                                NowPlayingContent(
                                    state = state,
                                    onToggleLike = onToggleLike,
                                    contentPadding = padding,
                                )
                            }
                        }
                    }
                    Box(
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight()) {
                            QueuePane(
                                state = state,
                                onSelectTrack = { state = state.selectTrack(it) },
                                onPlaylistClick = onPlaylistClick,
                            )
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(16.dp),
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    topBar = {
                        if (destination == PulseDestination.NowPlaying) {
                            PulseTopBar(
                                title = "Pulse",
                                actions = {
                                    IconButton(
                                        onClick = openQueue,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .semantics { contentDescription = "Open queue and library" },
                                    ) {
                                        Icon(
                                            imageVector = PulseIcons.QueueMusic,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                },
                            )
                        } else {
                            PulseTopBar(
                                title = "Queue & library",
                                navigationIcon = {
                                    IconButton(
                                        onClick = closeQueue,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .semantics { contentDescription = "Back to now playing" },
                                    ) {
                                        Icon(
                                            imageVector = PulseIcons.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                },
                            )
                        }
                    },
                    bottomBar = {
                        if (destination == PulseDestination.NowPlaying) {
                            TransportDock(
                                state = state,
                                onTogglePlay = onTogglePlay,
                                onNext = onNext,
                                onPrevious = onPrevious,
                                onSeek = onSeek,
                                onToggleShuffle = onToggleShuffle,
                                onCycleRepeat = onCycleRepeat,
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                ) { padding ->
                    Crossfade(
                        targetState = destination,
                        animationSpec = if (reducedMotion) {
                            snap()
                        } else {
                            MaterialTheme.motionScheme.fastEffectsSpec()
                        },
                        label = "destination",
                    ) { dest ->
                        if (dest == PulseDestination.NowPlaying) {
                            NowPlayingContent(
                                state = state,
                                onToggleLike = onToggleLike,
                                contentPadding = padding,
                            )
                        } else {
                            QueueList(
                                state = state,
                                onSelectTrack = onSelectTrack,
                                onPlaylistClick = onPlaylistClick,
                                modifier = Modifier.fillMaxSize().padding(padding),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseTopBar(
    title: String,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = navigationIcon,
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun NowPlayingContent(
    state: PlaybackState,
    onToggleLike: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val track = state.track
    val reducedMotion = LocalReducedMotion.current
    val motion = MaterialTheme.motionScheme
    val animationSpec: FiniteAnimationSpec<Float> =
        if (reducedMotion) snap() else motion.fastEffectsSpec()
    val artworkScale = remember { Animatable(1f) }

    LaunchedEffect(track.id, reducedMotion) {
        if (reducedMotion) {
            artworkScale.snapTo(1f)
        } else {
            artworkScale.snapTo(0.94f)
            artworkScale.animateTo(1f, animationSpec = motion.defaultSpatialSpec())
        }
    }

    Box(modifier = modifier.fillMaxSize().padding(contentPadding)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Artwork(
                track = track,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = artworkScale.value
                        scaleY = artworkScale.value
                    }
                    .widthIn(max = 300.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f),
            )
            Spacer(Modifier.height(20.dp))
            Crossfade(
                targetState = track,
                animationSpec = animationSpec,
                label = "trackInfo",
            ) { shownTrack ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shownTrack.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${shownTrack.artist} · ${shownTrack.album}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        PulseToggleButton(
                            checked = state.liked[shownTrack.id],
                            onCheckedChange = { onToggleLike() },
                            contentDescription = "Like ${shownTrack.title}",
                            stateDescription = if (state.liked[shownTrack.id]) "Liked" else "Not liked",
                            modifier = Modifier.padding(start = 8.dp),
                        ) {
                            Icon(
                                imageVector = if (state.liked[shownTrack.id]) {
                                    PulseIcons.Favorite
                                } else {
                                    PulseIcons.FavoriteBorder
                                },
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PlaybackStatusBadge(isPlaying = state.isPlaying)
                }
            }
        }
    }
}

@Composable
private fun Artwork(
    track: Track,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = when (track.id % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        else -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
    val reducedMotion = LocalReducedMotion.current
    val colorSpec: FiniteAnimationSpec<Color> =
        if (reducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec()
    val container by animateColorAsState(
        targetValue = palette.first,
        animationSpec = colorSpec,
        label = "artworkContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = palette.second,
        animationSpec = colorSpec,
        label = "artworkContent",
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(container)
            .semantics { contentDescription = "Album artwork for ${track.album}" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.34f
            drawCircle(
                color = contentColor.copy(alpha = 0.12f),
                radius = radius,
                center = Offset(size.width * 0.82f, size.height * 0.18f),
            )
            drawCircle(
                color = contentColor.copy(alpha = 0.10f),
                radius = radius * 0.8f,
                center = Offset(size.width * 0.15f, size.height * 0.86f),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = track.initials,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = track.album.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun PlaybackStatusBadge(isPlaying: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (isPlaying) scheme.primaryContainer else scheme.surfaceContainerHighest,
        contentColor = if (isPlaying) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isPlaying) PulseIcons.Pause else PulseIcons.Play,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isPlaying) "Playing" else "Paused",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TransportDock(
    state: PlaybackState,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val positionLabel = formatTime(state.positionSeconds)
    val durationLabel = formatTime(state.track.durationSeconds)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = positionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
                // Slider 1.5.0 writes its own raw-numeric stateDescription inside the
                // component, so the seek control is wrapped with explicit progress
                // semantics to expose formatted value, range and adjustable action.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 8.dp)
                        .clearAndSetSemantics {
                            contentDescription = "Playback position"
                            stateDescription = "$positionLabel of $durationLabel"
                            progressBarRangeInfo = ProgressBarRangeInfo(
                                current = state.positionSeconds.toFloat(),
                                range = 0f..state.track.durationSeconds.toFloat(),
                                steps = 0,
                            )
                            setProgress { targetValue ->
                                onSeek(targetValue.roundToInt())
                                true
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Slider(
                        value = state.positionSeconds.toFloat()
                            .coerceIn(0f, state.track.durationSeconds.toFloat()),
                        onValueChange = { onSeek(it.roundToInt()) },
                        valueRange = 0f..state.track.durationSeconds.toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = durationLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PulseToggleButton(
                    checked = state.shuffle,
                    onCheckedChange = { onToggleShuffle() },
                    contentDescription = "Shuffle",
                    stateDescription = if (state.shuffle) "On" else "Off",
                ) {
                    Icon(
                        imageVector = PulseIcons.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(56.dp)
                        .semantics { contentDescription = "Previous track" },
                ) {
                    Icon(
                        imageVector = PulseIcons.SkipPrevious,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp),
                    )
                }
                PlayPauseButton(isPlaying = state.isPlaying, onClick = onTogglePlay)
                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(56.dp)
                        .semantics { contentDescription = "Next track" },
                ) {
                    Icon(
                        imageVector = PulseIcons.SkipNext,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp),
                    )
                }
                RepeatButton(
                    mode = state.repeatMode,
                    onClick = onCycleRepeat,
                )
            }
        }
    }
}

@Composable
private fun PlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val motion = MaterialTheme.motionScheme
    val colorSpec: FiniteAnimationSpec<Color> =
        if (reducedMotion) snap() else motion.fastEffectsSpec()
    val alphaSpec: FiniteAnimationSpec<Float> =
        if (reducedMotion) snap() else motion.fastEffectsSpec()
    val scaleSpec: FiniteAnimationSpec<Float> =
        if (reducedMotion) snap() else motion.fastSpatialSpec()
    val containerColor by animateColorAsState(
        targetValue = if (isPlaying) scheme.primary else scheme.primaryContainer,
        animationSpec = colorSpec,
        label = "playPauseContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isPlaying) scheme.onPrimary else scheme.onPrimaryContainer,
        animationSpec = colorSpec,
        label = "playPauseContent",
    )

    FloatingActionButton(
        onClick = onClick,
        modifier = Modifier
            .size(72.dp)
            .semantics {
                contentDescription = if (isPlaying) "Pause" else "Play"
                stateDescription = if (isPlaying) "Playing" else "Paused"
            },
        shape = CircleShape,
        containerColor = containerColor,
        contentColor = contentColor,
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = {
                (fadeIn(animationSpec = alphaSpec) + scaleIn(
                    animationSpec = scaleSpec,
                    initialScale = 0.6f,
                )) togetherWith (fadeOut(animationSpec = alphaSpec) + scaleOut(
                    animationSpec = scaleSpec,
                    targetScale = 0.6f,
                ))
            },
            label = "playPauseIcon",
        ) { playing ->
            Icon(
                imageVector = if (playing) PulseIcons.Pause else PulseIcons.Play,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

@Composable
private fun PulseToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    stateDescription: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val colorSpec: FiniteAnimationSpec<Color> =
        if (reducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec()
    val container by animateColorAsState(
        targetValue = if (checked) scheme.primaryContainer else Color.Transparent,
        animationSpec = colorSpec,
        label = "toggleContainer",
    )
    val content by animateColorAsState(
        targetValue = if (checked) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        animationSpec = colorSpec,
        label = "toggleContent",
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(container)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics {
                this.contentDescription = contentDescription
                this.stateDescription = stateDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides content,
        ) {
            icon()
        }
    }
}

@Composable
private fun RepeatButton(
    mode: RepeatMode,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val colorSpec: FiniteAnimationSpec<Color> =
        if (reducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec()
    val active = mode != RepeatMode.OFF
    val container by animateColorAsState(
        targetValue = if (active) scheme.primaryContainer else Color.Transparent,
        animationSpec = colorSpec,
        label = "repeatContainer",
    )
    val content by animateColorAsState(
        targetValue = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        animationSpec = colorSpec,
        label = "repeatContent",
    )
    val modeLabel = when (mode) {
        RepeatMode.OFF -> "Off"
        RepeatMode.ALL -> "All"
        RepeatMode.ONE -> "One"
    }

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(container)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "Repeat mode"
                stateDescription = modeLabel
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (mode == RepeatMode.ONE) PulseIcons.RepeatOne else PulseIcons.Repeat,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(22.dp),
            )
            if (mode == RepeatMode.OFF) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = content,
                        start = Offset(3.dp.toPx(), 3.dp.toPx()),
                        end = Offset(size.width - 3.dp.toPx(), size.height - 3.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun QueuePane(
    state: PlaybackState,
    onSelectTrack: (Int) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            Text(
                text = "Queue & library",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            )
            QueueList(
                state = state,
                onSelectTrack = onSelectTrack,
                onPlaylistClick = onPlaylistClick,
                modifier = Modifier.fillMaxSize(),
                bottomInset = 96.dp,
            )
        }
    }
}

@Composable
private fun QueueList(
    state: PlaybackState,
    onSelectTrack: (Int) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 24.dp,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomInset,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "queue-header") {
            SectionHeader(title = "Queue", meta = "${MockLibrary.tracks.size} tracks")
        }
        itemsIndexed(
            items = MockLibrary.tracks,
            key = { _, track -> track.id },
        ) { index, track ->
            QueueRow(
                index = index,
                track = track,
                selected = state.trackIndex == track.id,
                isPlaying = state.isPlaying,
                onSelect = { onSelectTrack(index) },
            )
        }
        item(key = "playlist-header") {
            Spacer(Modifier.height(16.dp))
            SectionHeader(title = "Playlists", meta = "${MockLibrary.playlists.size} playlists")
        }
        items(
            items = MockLibrary.playlists,
            key = { it.name },
        ) { playlist ->
            PlaylistRow(
                playlist = playlist,
                onClick = { onPlaylistClick(playlist) },
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, meta: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = meta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun QueueRow(
    index: Int,
    track: Track,
    selected: Boolean,
    isPlaying: Boolean,
    onSelect: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val colorSpec: FiniteAnimationSpec<Color> =
        if (reducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec()
    val container by animateColorAsState(
        targetValue = if (selected) scheme.surfaceContainerHigh else Color.Transparent,
        animationSpec = colorSpec,
        label = "queueRowContainer",
    )
    val durationLabel = formatTime(track.durationSeconds)
    val supporting = if (selected) {
        "${track.artist} · Now playing"
    } else {
        track.artist
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .selectable(
                selected = selected,
                role = Role.Button,
                onClick = onSelect,
            )
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = "${track.title} by ${track.artist}, $durationLabel"
                stateDescription = if (selected) "Now playing" else "In queue"
                this.selected = selected
                onClick(label = "Play ${track.title}") {
                    onSelect()
                    true
                }
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrackThumbnail(track = track, isPlaying = selected && isPlaying)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, end = 8.dp),
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) scheme.primary else scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = durationLabel,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun PlaylistRow(
    playlist: Playlist,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = "Playlist ${playlist.name}, ${playlist.trackCount} tracks"
                onClick(label = "Open playlist ${playlist.name}") {
                    onClick()
                    true
                }
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(scheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = PulseIcons.PlaylistPlay,
                contentDescription = null,
                tint = scheme.onSecondaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, end = 8.dp),
        ) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${playlist.trackCount} tracks",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "Open",
            style = MaterialTheme.typography.labelLarge,
            color = scheme.primary,
            maxLines = 1,
        )
    }
}

@Composable
private fun TrackThumbnail(
    track: Track,
    isPlaying: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (track.id % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        else -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        if (isPlaying) {
            Icon(
                imageVector = PulseIcons.Pause,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(
                text = track.initials,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = content,
                maxLines = 1,
            )
        }
    }
}
