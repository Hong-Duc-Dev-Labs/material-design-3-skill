package com.md3eval.glow

import android.provider.Settings
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlowApp() {
    val darkTheme = isSystemInDarkTheme()
    val reducedMotion = rememberReducedMotion()
    var state by rememberSaveable(stateSaver = PlaybackStateSaver) { mutableStateOf(PlaybackState()) }
    var showQueue by rememberSaveable { mutableStateOf(false) }

    GlowTheme(trackIndex = state.trackIndex, darkTheme = darkTheme) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            val wide = maxWidth >= 840.dp
            if (wide) {
                WideNowPlaying(
                    state = state,
                    reducedMotion = reducedMotion,
                    onPlayToggle = { state = state.togglePlay() },
                    onNext = { state = state.nextTrack() },
                    onPrevious = { state = state.previousTrack() },
                    onSeek = { state = state.seekTo(it) },
                    onLike = { state = state.toggleLike() },
                    onShuffle = { state = state.toggleShuffle() },
                    onRepeat = { state = state.cycleRepeat() },
                    onSelectTrack = { state = state.selectTrack(it) },
                )
            } else {
                CompactNowPlaying(
                    state = state,
                    reducedMotion = reducedMotion,
                    onPlayToggle = { state = state.togglePlay() },
                    onNext = { state = state.nextTrack() },
                    onPrevious = { state = state.previousTrack() },
                    onSeek = { state = state.seekTo(it) },
                    onLike = { state = state.toggleLike() },
                    onShuffle = { state = state.toggleShuffle() },
                    onRepeat = { state = state.cycleRepeat() },
                    onOpenQueue = { showQueue = true },
                )
            }
            if (showQueue) {
                QueueSheet(
                    state = state,
                    onSelectTrack = {
                        state = state.selectTrack(it)
                        showQueue = false
                    },
                    onDismiss = { showQueue = false },
                )
            }
        }
    }
}

@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
private fun CompactNowPlaying(
    state: PlaybackState,
    reducedMotion: Boolean,
    onPlayToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Int) -> Unit,
    onLike: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    val track = state.track
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { GlowTopBar(onOpenQueue = onOpenQueue) },
        bottomBar = {
            TransportDock(
                state = state,
                reducedMotion = reducedMotion,
                onPlayToggle = onPlayToggle,
                onNext = onNext,
                onPrevious = onPrevious,
                onSeek = onSeek,
                onShuffle = onShuffle,
                onRepeat = onRepeat,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                AlbumArt(
                    track = track,
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .aspectRatio(1f)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(32.dp),
                            ambientColor = Color(track.artwork.mid).copy(alpha = 0.55f),
                            spotColor = Color(track.artwork.mid).copy(alpha = 0.55f),
                        ),
                )
            }
            Spacer(Modifier.height(18.dp))
            TrackHeading(
                track = track,
                isLiked = state.isLiked,
                onLike = onLike,
                titleStyle = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill("LOSSLESS", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                InfoPill("SPATIAL AUDIO", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Track ${track.id + 1} of ${MockLibrary.tracks.size} · ${track.album}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WideNowPlaying(
    state: PlaybackState,
    reducedMotion: Boolean,
    onPlayToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Int) -> Unit,
    onLike: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onSelectTrack: (Int) -> Unit,
) {
    val track = state.track
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("G", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(12.dp))
            NavigationRailItem(selected = true, onClick = {}, icon = { Icon(GlowIcons.Home, contentDescription = "Home") }, label = { Text("Home") })
            NavigationRailItem(selected = false, onClick = {}, icon = { Icon(GlowIcons.Search, contentDescription = "Search") }, label = { Text("Search") })
            NavigationRailItem(selected = false, onClick = {}, icon = { Icon(GlowIcons.Library, contentDescription = "Library") }, label = { Text("Library") })
            NavigationRailItem(selected = false, onClick = {}, icon = { Icon(GlowIcons.Person, contentDescription = "Profile") }, label = { Text("Profile") })
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AlbumArt(
                    track = track,
                    modifier = Modifier
                        .widthIn(max = 448.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(36.dp),
                            ambientColor = Color(track.artwork.mid).copy(alpha = 0.55f),
                            spotColor = Color(track.artwork.mid).copy(alpha = 0.55f),
                        ),
                    corner = 36.dp,
                )
                Spacer(Modifier.height(22.dp))
                Column(modifier = Modifier.widthIn(max = 448.dp).fillMaxWidth()) {
                    TrackHeading(
                        track = track,
                        isLiked = state.isLiked,
                        onLike = onLike,
                        titleStyle = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoPill("LOSSLESS", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        InfoPill("SPATIAL AUDIO", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .widthIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "NOW PLAYING · ${track.album.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(16.dp))
                        SeekControl(
                            state = state,
                            onSeek = onSeek,
                        )
                        Spacer(Modifier.height(10.dp))
                        TransportRow(
                            state = state,
                            reducedMotion = reducedMotion,
                            onPlayToggle = onPlayToggle,
                            onNext = onNext,
                            onPrevious = onPrevious,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilterChip(
                                selected = state.shuffle,
                                onClick = onShuffle,
                                label = { Text("Shuffle") },
                                leadingIcon = {
                                    Icon(GlowIcons.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier
                                    .testTag("shuffle_toggle")
                                    .semantics { stateDescription = if (state.shuffle) "Shuffle on" else "Shuffle off" },
                            )
                            FilterChip(
                                selected = state.repeatMode != RepeatMode.OFF,
                                onClick = onRepeat,
                                label = {
                                    Text(
                                        when (state.repeatMode) {
                                            RepeatMode.OFF -> "Repeat off"
                                            RepeatMode.ALL -> "Repeat all"
                                            RepeatMode.ONE -> "Repeat one"
                                        },
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (state.repeatMode == RepeatMode.ONE) GlowIcons.RepeatOne else GlowIcons.Repeat,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                modifier = Modifier
                                    .testTag("repeat_toggle")
                                    .semantics {
                                        stateDescription = when (state.repeatMode) {
                                            RepeatMode.OFF -> "Repeat off"
                                            RepeatMode.ALL -> "Repeat all"
                                            RepeatMode.ONE -> "Repeat one"
                                        }
                                    },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Up next",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${MockLibrary.tracks.size} tracks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MockLibrary.tracks.forEachIndexed { index, item ->
                        QueueRow(
                            track = item,
                            index = index,
                            current = index == state.trackIndex,
                            isPlaying = state.isPlaying,
                            onSelect = { onSelectTrack(index) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlowTopBar(onOpenQueue: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("G", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.size(10.dp))
        Text(
            text = "Glow",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = {}) {
            Icon(GlowIcons.Cast, contentDescription = "Cast to device", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(
            onClick = onOpenQueue,
            modifier = Modifier.testTag("queue_button"),
        ) {
            Icon(GlowIcons.QueueMusic, contentDescription = "Open queue", tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun TrackHeading(
    track: Track,
    isLiked: Boolean,
    onLike: () -> Unit,
    titleStyle: androidx.compose.ui.text.TextStyle,
) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "NOW PLAYING · ${track.album.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = track.title,
                style = titleStyle,
                fontWeight = FontWeight.Black,
                lineHeight = 46.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("track_title"),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${track.artist} · ${track.album}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("track_artist"),
            )
        }
        IconButton(
            onClick = onLike,
            modifier = Modifier
                .testTag("like_toggle")
                .semantics { stateDescription = if (isLiked) "Liked" else "Not liked" },
        ) {
            Icon(
                imageVector = if (isLiked) GlowIcons.Favorite else GlowIcons.FavoriteBorder,
                contentDescription = if (isLiked) "Unlike track" else "Like track",
                tint = if (isLiked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoPill(label: String, container: Color, content: Color) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun TransportDock(
    state: PlaybackState,
    reducedMotion: Boolean,
    onPlayToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Int) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            SeekControl(state = state, onSeek = onSeek)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onShuffle,
                    modifier = Modifier
                        .testTag("shuffle_toggle")
                        .semantics { stateDescription = if (state.shuffle) "Shuffle on" else "Shuffle off" },
                ) {
                    Icon(
                        GlowIcons.Shuffle,
                        contentDescription = if (state.shuffle) "Shuffle on" else "Shuffle off",
                        tint = if (state.shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onPrevious) {
                    Icon(GlowIcons.SkipPrevious, contentDescription = "Previous track", tint = MaterialTheme.colorScheme.onSurface)
                }
                PlayToggleButton(
                    isPlaying = state.isPlaying,
                    reducedMotion = reducedMotion,
                    onToggle = onPlayToggle,
                )
                IconButton(onClick = onNext) {
                    Icon(GlowIcons.SkipNext, contentDescription = "Next track", tint = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(
                    onClick = onRepeat,
                    modifier = Modifier
                        .testTag("repeat_toggle")
                        .semantics {
                            stateDescription = when (state.repeatMode) {
                                RepeatMode.OFF -> "Repeat off"
                                RepeatMode.ALL -> "Repeat all"
                                RepeatMode.ONE -> "Repeat one"
                            }
                        },
                ) {
                    Icon(
                        imageVector = if (state.repeatMode == RepeatMode.ONE) GlowIcons.RepeatOne else GlowIcons.Repeat,
                        contentDescription = when (state.repeatMode) {
                            RepeatMode.OFF -> "Repeat off"
                            RepeatMode.ALL -> "Repeat all"
                            RepeatMode.ONE -> "Repeat one"
                        },
                        tint = if (state.repeatMode != RepeatMode.OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SeekControl(state: PlaybackState, onSeek: (Int) -> Unit) {
    val duration = state.track.durationSeconds
    val progress = (state.positionSeconds.toFloat() / duration).coerceIn(0f, 1f)
    val sliderState = remember { SliderState(value = progress) }
    LaunchedEffect(progress) { sliderState.value = progress }
    Column {
        Slider(
            state = sliderState,
            onValueChange = { onSeek((it * duration).toInt()) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("seek_slider")
                .semantics { stateDescription = "${formatTime(state.positionSeconds)} of ${formatTime(duration)}" },
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = formatTime(state.positionSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatTime(duration),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TransportRow(
    state: PlaybackState,
    reducedMotion: Boolean,
    onPlayToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(GlowIcons.SkipPrevious, contentDescription = "Previous track", tint = MaterialTheme.colorScheme.onSurface)
        }
        PlayToggleButton(
            isPlaying = state.isPlaying,
            reducedMotion = reducedMotion,
            onToggle = onPlayToggle,
        )
        IconButton(onClick = onNext) {
            Icon(GlowIcons.SkipNext, contentDescription = "Next track", tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun PlayToggleButton(isPlaying: Boolean, reducedMotion: Boolean, onToggle: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val diameter by animateDpAsState(
        targetValue = if (isPlaying) 78.dp else 72.dp,
        animationSpec = if (reducedMotion) snap() else motion.fastSpatialSpec(),
        label = "play_diameter",
    )
    Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Surface(
            onClick = onToggle,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 6.dp,
            modifier = Modifier
                .size(diameter)
                .testTag("play_toggle")
                .semantics { stateDescription = if (isPlaying) "Playing" else "Paused" },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) GlowIcons.Pause else GlowIcons.Play,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(34.dp),
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    track: Track,
    index: Int,
    current: Boolean,
    isPlaying: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val content = if (current) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(22.dp),
        color = container,
        contentColor = content,
        modifier = modifier
            .testTag("queue_row_$index")
            .semantics(mergeDescendants = true) {
                contentDescription = "${track.title} by ${track.artist}, ${if (current) (if (isPlaying) "now playing" else "paused") else formatTime(track.durationSeconds)}"
            },
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlbumArt(
                track = track,
                modifier = Modifier.size(52.dp),
                corner = 14.dp,
                showInitials = false,
            )
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (current) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.size(8.dp))
            if (current) {
                Text(
                    text = if (isPlaying) "Playing" else "Paused",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Text(
                    text = formatTime(track.durationSeconds),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QueueSheet(
    state: PlaybackState,
    onSelectTrack: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Queue",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${state.track.album} · ${MockLibrary.tracks.size} tracks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(GlowIcons.Close, contentDescription = "Close queue", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MockLibrary.tracks.forEachIndexed { index, track ->
                    QueueRow(
                        track = track,
                        index = index,
                        current = index == state.trackIndex,
                        isPlaying = state.isPlaying,
                        onSelect = { onSelectTrack(index) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumArt(
    track: Track,
    modifier: Modifier = Modifier,
    corner: Dp = 32.dp,
    showInitials: Boolean = true,
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(track.artwork.top))
            .semantics { contentDescription = "Album art for ${track.title} by ${track.artist}" },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArtwork(track)
        }
        if (showInitials) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.60f))
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = track.initials,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                    color = Color.White,
                )
            }
        }
    }
}

private fun DrawScope.drawArtwork(track: Track) {
    val art = track.artwork
    val top = Color(art.top)
    val mid = Color(art.mid)
    val bottom = Color(art.bottom)
    val accent = Color(art.accent)
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(top, mid, bottom),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
        ),
    )
    when (track.id % 4) {
        0 -> {
            val center = Offset(size.width * 0.70f, size.height * 0.34f)
            val glow = size.minDimension * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0f)),
                    center = center,
                    radius = glow,
                ),
                radius = glow,
                center = center,
            )
            drawCircle(color = accent, radius = size.minDimension * 0.18f, center = center)
            drawCircle(
                color = Color.White.copy(alpha = 0.42f),
                radius = size.minDimension * 0.27f,
                center = center,
                style = Stroke(width = size.minDimension * 0.012f),
            )
            for (index in 0..4) {
                val y = size.height * (0.70f + index * 0.06f)
                drawLine(
                    color = Color.White.copy(alpha = 0.08f + index * 0.03f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = size.minDimension * 0.013f,
                )
            }
        }
        1 -> {
            val center = Offset(size.width * 0.68f, size.height * 0.30f)
            drawCircle(color = accent, radius = size.minDimension * 0.30f, center = center)
            drawCircle(
                color = top.copy(alpha = 0.40f),
                radius = size.minDimension * 0.29f,
                center = Offset(size.width * 0.77f, size.height * 0.235f),
            )
            drawArc(
                color = Color.White.copy(alpha = 0.38f),
                startAngle = 150f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(size.width * 0.12f, size.height * 0.50f),
                size = Size(size.width * 0.76f, size.width * 0.76f),
                style = Stroke(width = size.minDimension * 0.016f, cap = StrokeCap.Round),
            )
        }
        2 -> {
            drawCircle(
                color = accent.copy(alpha = 0.22f),
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.28f, size.height * 0.26f),
            )
            val barWidth = size.width * 0.13f
            for (index in 0..4) {
                val heightFraction = 0.30f + ((index * 3 + 2) % 5) * 0.075f
                val heightPx = size.height * heightFraction
                val x = size.width * (0.12f + index * 0.16f)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.10f + (index % 3) * 0.055f),
                    topLeft = Offset(x, size.height * 0.80f - heightPx),
                    size = Size(barWidth, heightPx),
                    cornerRadius = CornerRadius(size.minDimension * 0.03f),
                )
            }
            drawCircle(color = accent, radius = size.minDimension * 0.10f, center = Offset(size.width * 0.76f, size.height * 0.22f))
        }
        else -> {
            val center = Offset(size.width * 0.36f, size.height * 0.36f)
            for (ring in 1..4) {
                drawCircle(
                    color = accent.copy(alpha = 0.14f + ring * 0.075f),
                    radius = size.minDimension * (0.10f * ring),
                    center = center,
                    style = Stroke(width = size.minDimension * 0.02f),
                )
            }
            drawCircle(color = accent, radius = size.minDimension * 0.08f, center = center)
            drawLine(
                color = Color.White.copy(alpha = 0.5f),
                start = Offset(size.width * 0.10f, size.height * 0.78f),
                end = Offset(size.width * 0.90f, size.height * 0.62f),
                strokeWidth = size.minDimension * 0.012f,
                cap = StrokeCap.Round,
            )
        }
    }
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.34f)),
            startY = size.height * 0.52f,
            endY = size.height,
        ),
    )
}
