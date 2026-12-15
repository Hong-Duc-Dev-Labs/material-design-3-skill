package com.md3eval.glow

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlowApp() {
    var state by rememberSaveable(stateSaver = PlaybackStateSaver) { mutableStateOf(PlaybackState()) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var likedOnly by rememberSaveable { mutableStateOf(false) }
    val selectTrack = { index: Int -> state = state.selectTrack(index) }

    GlowTheme(trackIndex = state.trackIndex, darkTheme = isSystemInDarkTheme()) {
        BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            val wide = maxWidth >= 840.dp
            val short = maxHeight < 520.dp
            Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                if (wide) {
                    QueueRail(likedOnly, onFilter = { likedOnly = it })
                }
                Player(
                    state = state,
                    onChange = { state = it },
                    short = short,
                    onOpenQueue = if (wide) null else ({ showQueue = true }),
                    modifier = Modifier.weight(1f),
                )
                if (wide) {
                    Card(
                        modifier = Modifier.weight(0.9f).align(Alignment.CenterVertically)
                            .padding(start = 8.dp, end = 24.dp, top = 24.dp, bottom = 24.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Queue(
                            state = state,
                            likedOnly = likedOnly,
                            onSelect = selectTrack,
                        )
                    }
                }
            }
            if (!wide && showQueue) {
                ModalBottomSheet(
                    onDismissRequest = { showQueue = false },
                    sheetState = rememberBottomSheetState(
                        initialValue = SheetValue.Hidden,
                        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
                    ),
                ) {
                    Queue(
                        state = state,
                        likedOnly = likedOnly,
                        onSelect = selectTrack,
                        onDismiss = { showQueue = false },
                        onFilter = { likedOnly = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueRail(likedOnly: Boolean, onFilter: (Boolean) -> Unit) {
    val showLabels = LocalDensity.current.fontScale <= 1.3f
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Spacer(Modifier.height(20.dp))
        NavigationRailItem(
            selected = !likedOnly,
            onClick = { onFilter(false) },
            modifier = Modifier.testTag("queue_button"),
            icon = { Icon(GlowIcons.QueueMusic, if (showLabels) null else "Queue") },
            label = if (showLabels) ({ Text("Queue") }) else null,
        )
        NavigationRailItem(
            selected = likedOnly,
            onClick = { onFilter(true) },
            icon = { Icon(GlowIcons.Favorite, if (showLabels) null else "Liked tracks") },
            label = if (showLabels) ({ Text("Liked") }) else null,
        )
    }
}

@Composable
private fun Player(
    state: PlaybackState,
    onChange: (PlaybackState) -> Unit,
    short: Boolean,
    onOpenQueue: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val largeText = LocalDensity.current.fontScale > 1.3f
    val controls = @Composable {
        PlaybackControls(state, onChange, reducedMotion = !ValueAnimator.areAnimatorsEnabled())
    }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Now playing",
                        style = if (largeText) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    if (onOpenQueue != null) {
                        if (largeText) {
                            IconButton(onClick = onOpenQueue, modifier = Modifier.testTag("queue_button")) {
                                Icon(GlowIcons.QueueMusic, "Open queue")
                            }
                        } else {
                            AssistChip(
                                onClick = onOpenQueue,
                                label = { Text("Queue") },
                                leadingIcon = { Icon(GlowIcons.QueueMusic, null, Modifier.size(18.dp)) },
                                shape = MaterialTheme.shapes.extraLarge,
                                modifier = Modifier.padding(end = 12.dp).testTag("queue_button")
                                    .semantics { contentDescription = "Open queue" },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!short) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { controls() }
            }
        },
    ) { insets ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.Center) {
            val narrow = maxWidth < 384.dp
            val scroll = rememberScrollState()
            if (short) {
                // Short windows need the whole player to scroll together.
                val sideBySide = maxWidth >= 560.dp
                val coverSize = minOf(maxHeight - 24.dp, maxWidth * 0.36f).coerceAtLeast(80.dp)
                Row(
                    modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (sideBySide) {
                        AlbumArt(state.track, Modifier.padding(start = 16.dp).size(coverSize))
                    }
                    Column(
                        modifier = Modifier.weight(1f, fill = false).widthIn(max = 528.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!sideBySide) {
                                AlbumArt(state.track, Modifier.padding(end = 12.dp).size(64.dp), thumbnail = true)
                            }
                            TrackHeading(state, onChange, narrow = true)
                        }
                        controls()
                    }
                }
            } else {
                val headingSpace = when {
                    largeText && maxWidth < 350.dp -> 232.dp
                    largeText -> 192.dp
                    else -> 128.dp
                }
                val coverSize = (maxHeight - headingSpace).coerceIn(96.dp, 480.dp)
                Column(
                    modifier = Modifier.widthIn(max = 528.dp).fillMaxSize().verticalScroll(scroll)
                        .padding(horizontal = if (narrow && largeText) 16.dp else 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (largeText) 16.dp else 24.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AlbumArt(state.track, Modifier.widthIn(max = coverSize).fillMaxWidth().aspectRatio(1f))
                    TrackHeading(state, onChange, narrow)
                }
            }
        }
    }
}

@Composable
private fun TrackHeading(state: PlaybackState, onChange: (PlaybackState) -> Unit, narrow: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = state.track.title,
                style = when {
                    narrow && LocalDensity.current.fontScale > 1.3f -> MaterialTheme.typography.headlineSmall
                    narrow || LocalDensity.current.fontScale > 1.1f -> MaterialTheme.typography.headlineMedium
                    else -> MaterialTheme.typography.displaySmall
                },
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("track_title").semantics { heading() },
            )
            Text(
                text = "${state.track.artist} · ${state.track.album}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("track_artist").padding(top = 4.dp),
            )
        }
        FilledIconToggleButton(
            checked = state.isLiked,
            onCheckedChange = { onChange(state.toggleLike()) },
            shapes = IconButtonDefaults.toggleableShapes(),
            colors = IconButtonDefaults.filledIconToggleButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                checkedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
            modifier = Modifier.size(52.dp).testTag("like_toggle")
                .semantics { stateDescription = if (state.isLiked) "Liked" else "Not liked" },
        ) {
            Icon(
                imageVector = if (state.isLiked) GlowIcons.Favorite else GlowIcons.FavoriteBorder,
                contentDescription = if (state.isLiked) "Unlike track" else "Like track",
            )
        }
    }
}

@Composable
private fun PlaybackControls(
    state: PlaybackState,
    onChange: (PlaybackState) -> Unit,
    reducedMotion: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val duration = state.track.durationSeconds
    val slider = remember(state.trackIndex) {
        SliderState(value = state.positionSeconds.toFloat(), trackRange = 0f..duration.toFloat())
    }
    val interactions = remember { MutableInteractionSource() }
    val elapsed = formatTime(state.positionSeconds)
    val total = formatTime(duration)
    val shuffle = if (state.shuffle) "Shuffle on" else "Shuffle off"
    val repeat = when (state.repeatMode) {
        RepeatMode.OFF -> "Repeat off"
        RepeatMode.ALL -> "Repeat all"
        RepeatMode.ONE -> "Repeat one"
    }
    Column(
        modifier = Modifier.widthIn(max = 528.dp).fillMaxWidth().padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Slider(
            state = slider,
            onValueChange = { position ->
                slider.value = position
                onChange(state.seekTo(position.roundToInt()))
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).testTag("seek_slider")
                .semantics {
                    contentDescription = "Seek"
                    stateDescription = "$elapsed of $total"
                },
            interactionSource = interactions,
            thumb = {
                SliderDefaults.Thumb(
                    interactionSource = interactions,
                    isVertical = false,
                    thumbSize = DpSize(4.dp, 48.dp),
                )
            },
            track = {
                // The slider owns range semantics and gestures, including TalkBack adjustments.
                val track = Modifier.fillMaxWidth().clearAndSetSemantics { }
                if (reducedMotion) {
                    LinearProgressIndicator(progress = { it.coercedValueAsFraction }, modifier = track)
                } else {
                    LinearWavyProgressIndicator(
                        progress = { it.coercedValueAsFraction },
                        modifier = track,
                        waveSpeed = if (state.isPlaying) 24.dp else 0.dp,
                    )
                }
            },
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(elapsed, style = MaterialTheme.typography.labelLarge, color = colors.primary)
            Text(total, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val playWidth = (maxWidth - 240.dp).coerceIn(48.dp, 104.dp)
            HorizontalFloatingToolbar(
                expanded = true,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                IconToggleButton(
                    checked = state.shuffle,
                    onCheckedChange = { onChange(state.toggleShuffle()) },
                    modifier = Modifier.testTag("shuffle_toggle").semantics { stateDescription = shuffle },
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        checkedContainerColor = colors.primaryContainer,
                        checkedContentColor = colors.onPrimaryContainer,
                    ),
                ) {
                    Icon(GlowIcons.Shuffle, shuffle)
                }
                IconButton(onClick = { onChange(state.previousTrack()) }, modifier = Modifier.testTag("previous")) {
                    Icon(GlowIcons.SkipPrevious, "Previous track", Modifier.size(32.dp))
                }
                Button(
                    onClick = { onChange(state.togglePlay()) },
                    contentPadding = PaddingValues(0.dp),
                    shape = if (state.isPlaying) MaterialTheme.shapes.large else MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.size(playWidth, 56.dp).testTag("play_toggle")
                        .semantics { stateDescription = if (state.isPlaying) "Playing" else "Paused" },
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) GlowIcons.Pause else GlowIcons.Play,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(36.dp),
                    )
                }
                IconButton(onClick = { onChange(state.nextTrack()) }, modifier = Modifier.testTag("next")) {
                    Icon(GlowIcons.SkipNext, "Next track", Modifier.size(32.dp))
                }
                IconButton(
                    onClick = { onChange(state.cycleRepeat()) },
                    modifier = Modifier.testTag("repeat_toggle").semantics { stateDescription = repeat },
                    colors = if (state.repeatMode == RepeatMode.OFF) {
                        IconButtonDefaults.iconButtonColors()
                    } else {
                        IconButtonDefaults.iconButtonColors(
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        )
                    },
                ) {
                    Icon(if (state.repeatMode == RepeatMode.ONE) GlowIcons.RepeatOne else GlowIcons.Repeat, repeat)
                }
            }
        }
    }
}

@Composable
private fun Queue(
    state: PlaybackState,
    likedOnly: Boolean,
    onSelect: (Int) -> Unit,
    onDismiss: (() -> Unit)? = null,
    onFilter: ((Boolean) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val tracks = MockLibrary.tracks.withIndex().filter { !likedOnly || state.liked[it.index] }
    val largeText = LocalDensity.current.fontScale > 1.3f
    val inSheet = onDismiss != null
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(if (inSheet) 16.dp else 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (likedOnly) "Liked tracks" else "Play queue",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                val count = if (tracks.size == 1) "1 track" else "${tracks.size} tracks"
                Text(
                    text = "$count · ${formatTime(tracks.sumOf { it.value.durationSeconds })}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            if (onDismiss != null) {
                IconButton(onClick = onDismiss) { Icon(GlowIcons.Close, "Close queue") }
            }
        }
        if (onFilter != null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !likedOnly,
                    onClick = { onFilter(false) },
                    label = { Text("All tracks") },
                    leadingIcon = { Icon(GlowIcons.QueueMusic, null, Modifier.size(18.dp)) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
                FilterChip(
                    selected = likedOnly,
                    onClick = { onFilter(true) },
                    label = { Text("Liked") },
                    leadingIcon = { Icon(GlowIcons.Favorite, null, Modifier.size(18.dp)) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
        }
        if (tracks.isEmpty()) {
            Text(
                "Tap the heart beside a song to see it here.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(8.dp),
            )
        }
        for ((index, track) in tracks) {
            val current = index == state.trackIndex
            val status = when {
                !current -> formatTime(track.durationSeconds)
                state.isPlaying -> "Playing"
                else -> "Paused"
            }
            ListItem(
                selected = current,
                onClick = { onSelect(index) },
                modifier = Modifier.testTag("queue_row_$index").semantics {
                    if (current) stateDescription = status
                },
                leadingContent = {
                    AlbumArt(track, Modifier.size(if (inSheet) 52.dp else 64.dp), thumbnail = true)
                },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = if (inSheet) 10.dp else 14.dp),
                supportingContent = {
                    Text(
                        if (largeText) "${track.artist} · $status" else track.artist,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                trailingContent = if (largeText) null else ({
                    Text(status, style = MaterialTheme.typography.labelLarge)
                }),
                colors = ListItemDefaults.colors(
                    containerColor = colors.surfaceContainer,
                    selectedContainerColor = colors.primaryContainer,
                    selectedContentColor = colors.onPrimaryContainer,
                    selectedSupportingContentColor = colors.onPrimaryContainer,
                    selectedTrailingContentColor = colors.onPrimaryContainer,
                ),
                shapes = ListItemDefaults.shapes(shape = MaterialTheme.shapes.large),
            ) {
                Text(track.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AlbumArt(track: Track, modifier: Modifier, thumbnail: Boolean = false) {
    Card(
        modifier = modifier,
        shape = if (thumbnail) MaterialTheme.shapes.medium else MaterialTheme.shapes.extraExtraLarge,
    ) {
        Canvas(
            Modifier.fillMaxSize().semantics {
                if (!thumbnail) contentDescription = "Album art for ${track.title} by ${track.artist}"
            },
        ) { drawArtwork(track) }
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
    // Two ribbons of headlights wind down from the pass into the foreground.
    val w = size.width
    val h = size.height
    for (side in listOf(-1f, 1f)) {
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.692f)
            cubicTo(
                w * 0.88f, h * 0.742f,
                w * (0.21f + side * 0.06f), h * 0.724f,
                w * (0.26f + side * 0.068f), h * 0.843f,
            )
            cubicTo(
                w * (0.29f + side * 0.07f), h * 0.918f,
                w * (0.62f + side * 0.12f), h * 0.894f,
                w * (0.70f + side * 0.15f), h * 1.04f,
            )
        }
        val light = if (side < 0) accent else bottom
        drawPath(path, light.copy(alpha = 0.14f), style = Stroke(width = w * 0.026f))
        drawPath(
            path,
            brush = Brush.verticalGradient(listOf(light.copy(alpha = 0.5f), light), h * 0.69f, h),
            style = Stroke(width = w * 0.008f, cap = StrokeCap.Round),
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
