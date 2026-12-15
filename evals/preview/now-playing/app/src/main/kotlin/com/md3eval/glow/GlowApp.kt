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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceContainerLow,
                            MaterialTheme.colorScheme.surface,
                        ),
                    ),
                ),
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
                    onSelectTrack = { state = state.selectTrack(it) },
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
        containerColor = Color.Transparent,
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
                .padding(bottom = 14.dp),
        ) {
            HeroAlbumArt(
                track = track,
                shape = RoundedCornerShape(
                    topStart = 46.dp,
                    topEnd = 18.dp,
                    bottomEnd = 46.dp,
                    bottomStart = 18.dp,
                ),
                modifier = Modifier.fillMaxWidth().aspectRatio(0.98f),
            )
            Spacer(Modifier.height(16.dp))
            TrackHeading(
                track = track,
                isLiked = state.isLiked,
                onLike = onLike,
                titleStyle = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    lineHeight = 42.sp,
                ),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InfoPill("LOSSLESS", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                Spacer(Modifier.width(8.dp))
                InfoPill("SPATIAL AUDIO", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "0${track.id + 1} / 0${MockLibrary.tracks.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)) {
            Spacer(Modifier.height(14.dp))
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary) {
                Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "g",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 30.sp,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            val itemColors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            NavigationRailItem(selected = true, onClick = {}, icon = { Icon(GlowIcons.Home, contentDescription = "Home") }, label = { Text("Home") }, colors = itemColors)
            NavigationRailItem(selected = false, onClick = {}, icon = { Icon(GlowIcons.Search, contentDescription = "Search") }, label = { Text("Search") }, colors = itemColors)
            NavigationRailItem(selected = false, onClick = {}, icon = { Icon(GlowIcons.Library, contentDescription = "Library") }, label = { Text("Library") }, colors = itemColors)
            NavigationRailItem(selected = false, onClick = {}, icon = { Icon(GlowIcons.Person, contentDescription = "Profile") }, label = { Text("Profile") }, colors = itemColors)
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 448.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            text = "0${track.id + 1} / 0${MockLibrary.tracks.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                HeroAlbumArt(
                    track = track,
                    shape = RoundedCornerShape(
                        topStart = 48.dp,
                        topEnd = 20.dp,
                        bottomEnd = 48.dp,
                        bottomStart = 20.dp,
                    ),
                    modifier = Modifier.widthIn(max = 436.dp).fillMaxWidth().aspectRatio(0.92f),
                )
                Spacer(Modifier.height(18.dp))
                Column(modifier = Modifier.widthIn(max = 448.dp).fillMaxWidth()) {
                    TrackHeading(
                        track = track,
                        isLiked = state.isLiked,
                        onLike = onLike,
                        titleStyle = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 46.sp,
                            lineHeight = 48.sp,
                        ),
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
                    .weight(1.05f)
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                TransportCard(
                    state = state,
                    reducedMotion = reducedMotion,
                    onPlayToggle = onPlayToggle,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeek = onSeek,
                    onShuffle = onShuffle,
                    onRepeat = onRepeat,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    ) {
                        Text(
                            text = "Up next",
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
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
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                            Text(
                                text = "FROM ${track.album.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Streetlights blur into a golden line,\nyour laugh keeps the midnight alive.",
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                            )
                        }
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
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "glow",
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold,
                fontSize = 31.sp,
                letterSpacing = (-0.6).sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Box(
                modifier = Modifier
                    .padding(start = 5.dp, top = 9.dp)
                    .size(7.dp)
                    .background(MaterialTheme.colorScheme.secondary, CircleShape),
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = {}) {
            Icon(GlowIcons.Cast, contentDescription = "Cast to device", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            IconButton(
                onClick = onOpenQueue,
                modifier = Modifier.testTag("queue_button"),
            ) {
                Icon(GlowIcons.QueueMusic, contentDescription = "Open queue")
            }
        }
    }
}

@Composable
private fun TrackHeading(
    track: Track,
    isLiked: Boolean,
    onLike: () -> Unit,
    titleStyle: TextStyle,
) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "NOW PLAYING · 0${track.id + 1}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = track.title,
                style = titleStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("track_title"),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${track.artist} · ${track.album}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("track_artist"),
            )
        }
        Surface(
            onClick = onLike,
            shape = CircleShape,
            color = if (isLiked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (isLiked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .testTag("like_toggle")
                .semantics { stateDescription = if (isLiked) "Liked" else "Not liked" },
        ) {
            Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isLiked) GlowIcons.Favorite else GlowIcons.FavoriteBorder,
                    contentDescription = if (isLiked) "Unlike track" else "Like track",
                )
            }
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
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

private data class DockPalette(
    val container: Color,
    val content: Color,
    val accent: Color,
    val onAccent: Color,
)

@Composable
private fun rememberDockPalette(): DockPalette {
    val dark = isSystemInDarkTheme()
    return DockPalette(
        container = MaterialTheme.colorScheme.inverseSurface,
        content = MaterialTheme.colorScheme.inverseOnSurface,
        accent = if (dark) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.tertiaryContainer,
        onAccent = if (dark) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onTertiaryContainer,
    )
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
    val palette = rememberDockPalette()
    Surface(
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        color = palette.container,
        contentColor = palette.content,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 36.dp, height = 4.dp)
                    .background(palette.content.copy(alpha = 0.24f), CircleShape),
            )
            Spacer(Modifier.height(4.dp))
            SeekControl(state = state, onSeek = onSeek, palette = palette)
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DockIconButton(
                    icon = GlowIcons.Shuffle,
                    description = if (state.shuffle) "Shuffle on" else "Shuffle off",
                    active = state.shuffle,
                    palette = palette,
                    onClick = onShuffle,
                    modifier = Modifier
                        .testTag("shuffle_toggle")
                        .semantics { stateDescription = if (state.shuffle) "Shuffle on" else "Shuffle off" },
                )
                IconButton(onClick = onPrevious) {
                    Icon(GlowIcons.SkipPrevious, contentDescription = "Previous track", tint = palette.content)
                }
                PlayToggleButton(
                    isPlaying = state.isPlaying,
                    reducedMotion = reducedMotion,
                    onToggle = onPlayToggle,
                    palette = palette,
                )
                IconButton(onClick = onNext) {
                    Icon(GlowIcons.SkipNext, contentDescription = "Next track", tint = palette.content)
                }
                DockIconButton(
                    icon = if (state.repeatMode == RepeatMode.ONE) GlowIcons.RepeatOne else GlowIcons.Repeat,
                    description = when (state.repeatMode) {
                        RepeatMode.OFF -> "Repeat off"
                        RepeatMode.ALL -> "Repeat all"
                        RepeatMode.ONE -> "Repeat one"
                    },
                    active = state.repeatMode != RepeatMode.OFF,
                    palette = palette,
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
                )
            }
        }
    }
}

@Composable
private fun DockIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean,
    palette: DockPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) palette.accent else palette.content.copy(alpha = 0.68f),
        )
    }
}

@Composable
private fun TransportCard(
    state: PlaybackState,
    reducedMotion: Boolean,
    onPlayToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Int) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
) {
    val track = state.track
    val palette = rememberDockPalette()
    val progress = (state.positionSeconds.toFloat() / track.durationSeconds).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(36.dp),
        color = palette.container,
        contentColor = palette.content,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Track ${track.id + 1} of ${MockLibrary.tracks.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.content.copy(alpha = 0.68f),
                    )
                }
                Waveform(
                    progress = progress,
                    active = palette.accent,
                    inactive = palette.content.copy(alpha = 0.2f),
                    modifier = Modifier.width(132.dp).height(30.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            SeekControl(state = state, onSeek = onSeek, palette = palette)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DockIconButton(
                    icon = GlowIcons.Shuffle,
                    description = if (state.shuffle) "Shuffle on" else "Shuffle off",
                    active = state.shuffle,
                    palette = palette,
                    onClick = onShuffle,
                    modifier = Modifier
                        .testTag("shuffle_toggle")
                        .semantics { stateDescription = if (state.shuffle) "Shuffle on" else "Shuffle off" },
                )
                IconButton(onClick = onPrevious) {
                    Icon(GlowIcons.SkipPrevious, contentDescription = "Previous track", tint = palette.content)
                }
                PlayPillButton(
                    isPlaying = state.isPlaying,
                    reducedMotion = reducedMotion,
                    onToggle = onPlayToggle,
                    palette = palette,
                )
                IconButton(onClick = onNext) {
                    Icon(GlowIcons.SkipNext, contentDescription = "Next track", tint = palette.content)
                }
                DockIconButton(
                    icon = if (state.repeatMode == RepeatMode.ONE) GlowIcons.RepeatOne else GlowIcons.Repeat,
                    description = when (state.repeatMode) {
                        RepeatMode.OFF -> "Repeat off"
                        RepeatMode.ALL -> "Repeat all"
                        RepeatMode.ONE -> "Repeat one"
                    },
                    active = state.repeatMode != RepeatMode.OFF,
                    palette = palette,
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
                )
            }
        }
    }
}

@Composable
private fun Waveform(
    progress: Float,
    active: Color,
    inactive: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val count = 34
        val slot = size.width / count
        val barWidth = (slot * 0.56f).coerceAtLeast(2f)
        for (i in 0 until count) {
            val t = (i + 0.5f) / count
            val envelope = (0.35f + 0.65f * sin(t * PI).toFloat()).coerceIn(0f, 1f)
            val wave = (0.55f + 0.3f * sin(i * 0.72f + 0.4).toFloat() + 0.15f * cos(i * 1.9f).toFloat()).coerceIn(0f, 1f)
            val height = (size.height * (0.18f + 0.82f * envelope * wave)).coerceIn(4f, size.height)
            drawRoundRect(
                color = if (t <= progress) active else inactive,
                topLeft = Offset(i * slot + (slot - barWidth) / 2f, (size.height - height) / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

@Composable
private fun SeekControl(state: PlaybackState, onSeek: (Int) -> Unit, palette: DockPalette) {
    val duration = state.track.durationSeconds
    val progress = (state.positionSeconds.toFloat() / duration).coerceIn(0f, 1f)
    val sliderState = remember { SliderState(value = progress) }
    LaunchedEffect(progress) { sliderState.value = progress }
    val sliderColors = SliderDefaults.colors(
        thumbColor = palette.accent,
        activeTrackColor = palette.accent,
        inactiveTrackColor = palette.content.copy(alpha = 0.22f),
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )
    Column {
        Slider(
            state = sliderState,
            onValueChange = { onSeek((it * duration).toInt()) },
            colors = sliderColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("seek_slider")
                .semantics { stateDescription = "${formatTime(state.positionSeconds)} of ${formatTime(duration)}" },
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = formatTime(state.positionSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = palette.content.copy(alpha = 0.72f),
            )
            Text(
                text = formatTime(duration),
                style = MaterialTheme.typography.labelMedium,
                color = palette.content.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun PlayToggleButton(
    isPlaying: Boolean,
    reducedMotion: Boolean,
    onToggle: () -> Unit,
    palette: DockPalette,
) {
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
            color = palette.accent,
            contentColor = palette.onAccent,
            shadowElevation = 6.dp,
            modifier = Modifier
                .size(diameter)
                .testTag("play_toggle")
                .semantics { stateDescription = if (isPlaying) "Playing" else "Paused" },
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) GlowIcons.Pause else GlowIcons.Play,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

@Composable
private fun PlayPillButton(
    isPlaying: Boolean,
    reducedMotion: Boolean,
    onToggle: () -> Unit,
    palette: DockPalette,
) {
    val motion = MaterialTheme.motionScheme
    val width by animateDpAsState(
        targetValue = if (isPlaying) 168.dp else 148.dp,
        animationSpec = if (reducedMotion) snap() else motion.fastSpatialSpec(),
        label = "play_pill_width",
    )
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = palette.accent,
        contentColor = palette.onAccent,
        shadowElevation = 5.dp,
        modifier = Modifier
            .height(62.dp)
            .width(width)
            .testTag("play_toggle")
            .semantics { stateDescription = if (isPlaying) "Playing" else "Paused" },
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (isPlaying) GlowIcons.Pause else GlowIcons.Play,
                contentDescription = if (isPlaying) "Pause" else "Play",
                modifier = Modifier.size(25.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isPlaying) "PAUSE" else "PLAY",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
            )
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
    val container = if (current) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f)
    val content = if (current) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(24.dp),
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
                modifier = Modifier.size(54.dp),
                shape = RoundedCornerShape(17.dp),
                showTitle = false,
            )
            Spacer(Modifier.width(12.dp))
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
                    color = if (current) MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (current) {
                Text(
                    text = if (isPlaying) "Playing" else "Paused",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.78f),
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
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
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
                        text = "Up next",
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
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
private fun HeroAlbumArt(
    track: Track,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 16.dp, start = 14.dp, end = 2.dp)
                .graphicsLayer { rotationZ = -3f }
                .clip(shape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
        )
        AlbumArt(
            track = track,
            shape = shape,
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    ambientColor = Color(track.artwork.mid).copy(alpha = 0.5f),
                    spotColor = Color(track.artwork.mid).copy(alpha = 0.5f),
                ),
        )
    }
}

@Composable
private fun AlbumArt(
    track: Track,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    showTitle: Boolean = true,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(track.artwork.top))
            .semantics { contentDescription = "Album art for ${track.title} by ${track.artist}" },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArtwork(track)
        }
        if (showTitle) {
            Text(
                text = track.artist.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.align(Alignment.TopStart).padding(20.dp),
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Text(
                    text = track.album,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 34.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "SIDE A · 33 RPM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = Color.White.copy(alpha = 0.78f),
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
            start = Offset(size.width * 0.1f, 0f),
            end = Offset(size.width, size.height),
        ),
    )
    when (track.id % 4) {
        0 -> drawMidnightDrive(top, mid, bottom, accent)
        1 -> drawPaperMoon(top, mid, bottom, accent)
        2 -> drawGlassCities(top, mid, bottom, accent)
        else -> drawSlowSignal(top, mid, bottom, accent)
    }
    grain(track.id * 7919 + 17)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Black.copy(alpha = 0.18f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.24f,
        ),
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.66f)),
            startY = size.height * 0.50f,
            endY = size.height,
        ),
    )
}

private fun DrawScope.drawMidnightDrive(top: Color, mid: Color, bottom: Color, accent: Color) {
    val sunCenter = Offset(size.width * 0.68f, size.height * 0.34f)
    val sunRadius = size.minDimension * 0.255f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.62f), Color.Transparent),
            center = sunCenter,
            radius = sunRadius * 2.1f,
        ),
        radius = sunRadius * 2.1f,
        center = sunCenter,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF4C8), accent, Color(0xFFFF8F4E)),
            center = Offset(sunCenter.x - sunRadius * 0.26f, sunCenter.y - sunRadius * 0.3f),
            radius = sunRadius * 1.5f,
        ),
        radius = sunRadius,
        center = sunCenter,
    )
    val sunClip = Path().apply {
        addOval(Rect(sunCenter.x - sunRadius, sunCenter.y - sunRadius, sunCenter.x + sunRadius, sunCenter.y + sunRadius))
    }
    clipPath(sunClip) {
        for (index in 0..2) {
            val stripeY = sunCenter.y + sunRadius * (0.16f + index * 0.24f)
            val stripeHeight = sunRadius * (0.10f - index * 0.022f)
            drawRect(
                color = mid.copy(alpha = 0.86f),
                topLeft = Offset(sunCenter.x - sunRadius, stripeY),
                size = Size(sunRadius * 2f, stripeHeight),
            )
        }
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = sunRadius * 1.34f,
        center = sunCenter,
        style = Stroke(width = size.minDimension * 0.006f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.26f),
        radius = sunRadius * 1.72f,
        center = sunCenter,
        style = Stroke(width = size.minDimension * 0.004f),
    )
    for (star in 0..14) {
        val sx = size.width * (0.06f + ((star * 37) % 47) * 0.011f)
        val sy = size.height * (0.07f + ((star * 53) % 29) * 0.012f)
        drawCircle(
            color = Color.White.copy(alpha = 0.24f + (star % 4) * 0.08f),
            radius = size.minDimension * (0.0022f + (star % 3) * 0.0012f),
            center = Offset(sx, sy),
        )
    }
    duneBand(base = 0.60f, amp = 0.055f, color = mid.copy(alpha = 0.72f))
    duneBand(base = 0.69f, amp = 0.048f, color = top.copy(alpha = 0.92f))
    duneBand(base = 0.80f, amp = 0.04f, color = Color(0xFF090B1F))
    for (line in 0..4) {
        val y = size.height * (0.665f + line * 0.024f)
        drawLine(
            color = Color.White.copy(alpha = 0.22f - line * 0.035f),
            start = Offset(size.width * (0.08f + line * 0.035f), y),
            end = Offset(size.width * (0.58f + line * 0.065f), y),
            strokeWidth = size.minDimension * 0.005f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.duneBand(base: Float, amp: Float, color: Color) {
    val path = Path().apply {
        moveTo(0f, size.height * base)
        cubicTo(
            size.width * 0.24f, size.height * (base - amp),
            size.width * 0.43f, size.height * (base + amp * 0.72f),
            size.width * 0.62f, size.height * (base - amp * 0.45f),
        )
        cubicTo(
            size.width * 0.78f, size.height * (base - amp * 1.15f),
            size.width * 0.9f, size.height * (base + amp * 0.35f),
            size.width, size.height * (base - amp * 0.32f),
        )
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawPaperMoon(top: Color, mid: Color, bottom: Color, accent: Color) {
    val moon = Offset(size.width * 0.66f, size.height * 0.32f)
    val radius = size.minDimension * 0.27f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.55f), Color.Transparent),
            center = moon,
            radius = radius * 2f,
        ),
        radius = radius * 2f,
        center = moon,
    )
    drawCircle(color = accent, radius = radius, center = moon)
    drawCircle(color = top.copy(alpha = 0.30f), radius = radius * 0.82f, center = Offset(moon.x + radius * 0.18f, moon.y - radius * 0.15f))
    drawCircle(
        color = Color.White.copy(alpha = 0.48f),
        radius = radius * 1.3f,
        center = moon,
        style = Stroke(width = size.minDimension * 0.006f),
    )
    duneBand(base = 0.60f, amp = 0.05f, color = mid.copy(alpha = 0.58f))
    duneBand(base = 0.72f, amp = 0.045f, color = bottom.copy(alpha = 0.82f))
    duneBand(base = 0.84f, amp = 0.038f, color = Color(0xFF3B1F2B))
    drawArc(
        color = Color.White.copy(alpha = 0.34f),
        startAngle = 196f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(size.width * 0.10f, size.height * 0.06f),
        size = Size(size.width * 0.42f, size.height * 0.42f),
        style = Stroke(width = size.minDimension * 0.008f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGlassCities(top: Color, mid: Color, bottom: Color, accent: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
            center = Offset(size.width * 0.28f, size.height * 0.22f),
            radius = size.minDimension * 0.7f,
        ),
        radius = size.minDimension * 0.7f,
        center = Offset(size.width * 0.28f, size.height * 0.22f),
    )
    val heights = listOf(0.36f, 0.56f, 0.44f, 0.68f, 0.50f)
    val gap = size.width * 0.035f
    val paneWidth = (size.width - gap * 9f) / 5f
    for ((index, heightFraction) in heights.withIndex()) {
        val left = gap * 2f + index * (paneWidth + gap)
        val paneTop = size.height * (0.78f - heightFraction)
        val paneHeight = size.height * heightFraction
        drawRoundRect(
            color = Color.White.copy(alpha = 0.08f + (index % 3) * 0.04f),
            topLeft = Offset(left, paneTop),
            size = Size(paneWidth, paneHeight),
            cornerRadius = CornerRadius(size.minDimension * 0.028f),
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.20f + (index % 2) * 0.12f),
            topLeft = Offset(left, paneTop),
            size = Size(paneWidth, paneHeight),
            cornerRadius = CornerRadius(size.minDimension * 0.028f),
            style = Stroke(width = size.minDimension * 0.008f),
        )
        drawLine(
            color = Color.White.copy(alpha = 0.30f),
            start = Offset(left + paneWidth * 0.28f, paneTop + paneHeight * 0.10f),
            end = Offset(left + paneWidth * 0.28f, paneTop + paneHeight * 0.62f),
            strokeWidth = size.minDimension * 0.005f,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(color = accent, radius = size.minDimension * 0.055f, center = Offset(size.width * 0.76f, size.height * 0.20f))
    duneBand(base = 0.84f, amp = 0.03f, color = top.copy(alpha = 0.86f))
}

private fun DrawScope.drawSlowSignal(top: Color, mid: Color, bottom: Color, accent: Color) {
    val center = Offset(size.width * 0.36f, size.height * 0.36f)
    for (ring in 1..5) {
        drawCircle(
            color = accent.copy(alpha = 0.16f + ring * 0.07f),
            radius = size.minDimension * (0.065f * ring),
            center = center,
            style = Stroke(width = size.minDimension * 0.012f),
        )
    }
    drawCircle(color = accent, radius = size.minDimension * 0.09f, center = center)
    val signal = Path().apply {
        moveTo(size.width * 0.06f, size.height * 0.76f)
        cubicTo(
            size.width * 0.24f, size.height * 0.60f,
            size.width * 0.34f, size.height * 0.86f,
            size.width * 0.52f, size.height * 0.68f,
        )
        cubicTo(
            size.width * 0.68f, size.height * 0.52f,
            size.width * 0.78f, size.height * 0.74f,
            size.width * 0.94f, size.height * 0.58f,
        )
    }
    drawPath(
        path = signal,
        color = Color.White.copy(alpha = 0.72f),
        style = Stroke(width = size.minDimension * 0.016f, cap = StrokeCap.Round),
    )
    val signalGlow = Path().apply {
        moveTo(size.width * 0.06f, size.height * 0.78f)
        cubicTo(
            size.width * 0.24f, size.height * 0.63f,
            size.width * 0.34f, size.height * 0.87f,
            size.width * 0.52f, size.height * 0.71f,
        )
        cubicTo(
            size.width * 0.68f, size.height * 0.56f,
            size.width * 0.78f, size.height * 0.77f,
            size.width * 0.94f, size.height * 0.62f,
        )
    }
    drawPath(
        path = signalGlow,
        color = accent.copy(alpha = 0.40f),
        style = Stroke(width = size.minDimension * 0.032f, cap = StrokeCap.Round),
    )
    drawCircle(color = accent, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.52f, size.height * 0.68f))
}

private fun DrawScope.grain(seed: Int) {
    var state = seed.toLong().coerceAtLeast(1L)
    fun next(): Float {
        state = (state * 1103515245L + 12345L) and 0x7FFFFFFFL
        return (state % 100000L) / 100000f
    }
    val count = 420
    val minSide = size.minDimension
    repeat(count) {
        val radius = minSide * (0.0009f + next() * 0.0021f)
        drawCircle(
            color = if (it % 3 == 0) Color.White.copy(alpha = 0.055f) else Color.Black.copy(alpha = 0.035f),
            radius = radius,
            center = Offset(next() * size.width, next() * size.height),
        )
    }
}
