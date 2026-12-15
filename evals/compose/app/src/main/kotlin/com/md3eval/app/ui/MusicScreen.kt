package com.md3eval.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.md3eval.app.motionFastEffects
import com.md3eval.app.state.DefaultPlaylists
import com.md3eval.app.state.MusicState
import com.md3eval.app.state.Track
import com.md3eval.app.state.formatSeconds

@Composable
fun MusicScreen(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(MusicState()) }
    var showQueue by remember { mutableStateOf(false) }
    val reduced = LocalReducedMotion.current
    val wide = LocalWideLayout.current

    if (wide) {
        Row(Modifier.fillMaxSize().padding(16.dp)) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(end = 16.dp),
            ) {
                NowPlayingContent(
                    state = state,
                    reduced = reduced,
                    compact = false,
                    onPlayPause = { state = state.playPause() },
                    onPrevious = { state = state.previous() },
                    onNext = { state = state.next() },
                    onSeek = { state = state.seek(it) },
                    onLike = { state = state.toggleLike() },
                    onShuffle = { state = state.toggleShuffle() },
                    onRepeat = { state = state.toggleRepeat() },
                    onOpenQueue = { showQueue = true },
                )
            }
            Column(
                Modifier
                    .width(320.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                QueueContent(state = state, onSelect = { state = state.selectTrack(it) })
            }
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            NowPlayingContent(
                state = state,
                reduced = reduced,
                compact = true,
                onPlayPause = { state = state.playPause() },
                onPrevious = { state = state.previous() },
                onNext = { state = state.next() },
                onSeek = { state = state.seek(it) },
                onLike = { state = state.toggleLike() },
                onShuffle = { state = state.toggleShuffle() },
                onRepeat = { state = state.toggleRepeat() },
                onOpenQueue = { showQueue = true },
            )
        }
    }

    if (showQueue && !wide) {
        AlertDialog(
            onDismissRequest = { showQueue = false },
            title = { Text("Queue / Library") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    QueueContent(
                        state = state,
                        onSelect = {
                            state = state.selectTrack(it)
                            showQueue = false
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQueue = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun NowPlayingContent(
    state: MusicState,
    reduced: Boolean,
    compact: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onLike: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    val track = state.currentTrack
    Text(
        text = "Pulse",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(bottom = 8.dp),
    )

    // Deterministic artwork placeholder (no bundled copyrighted images).
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 200.dp else 260.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ),
            )
            .semantics { contentDescription = "Album artwork for ${track.album}" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = track.title.take(2).uppercase(),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

    Spacer(Modifier.height(12.dp))

    val fadeSpec = motionFastEffects<Float>(reduced)
    AnimatedContent(
        targetState = track,
        transitionSpec = {
            fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec)
        },
        label = "trackChange",
    ) { current: Track ->
        Column {
            Text(
                text = current.title,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("music_title"),
            )
            Text(
                text = "${current.artist} · ${current.album}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    Text(
        text = if (state.isPlaying) "Playing" else "Paused",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(top = 6.dp)
            .testTag("music_playback_state"),
    )

    Spacer(Modifier.height(8.dp))

    Slider(
        value = state.positionSeconds,
        onValueChange = onSeek,
        valueRange = 0f..track.durationSeconds,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("music_progress_slider")
            .semantics { contentDescription = "Playback position" },
    )
    Row(Modifier.fillMaxWidth()) {
        Text(
            text = formatSeconds(state.positionSeconds.toInt()),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.testTag("music_position"),
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = track.durationLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier
                .size(56.dp)
                .testTag("music_prev")
                .semantics { contentDescription = "Previous track" },
        ) {
            Text("⏮", fontSize = 22.sp)
        }
        Spacer(Modifier.width(12.dp))
        FloatingActionButton(
            onClick = onPlayPause,
            modifier = Modifier
                .size(72.dp)
                .testTag("music_play_pause")
                .semantics {
                    contentDescription = if (state.isPlaying) "Pause" else "Play"
                    stateDescription = if (state.isPlaying) "Playing" else "Paused"
                },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Text(
                text = if (state.isPlaying) "⏸" else "▶",
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.width(12.dp))
        IconButton(
            onClick = onNext,
            modifier = Modifier
                .size(56.dp)
                .testTag("music_next")
                .semantics { contentDescription = "Next track" },
        ) {
            Text("⏭", fontSize = 22.sp)
        }
    }

    Spacer(Modifier.height(4.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onLike,
            modifier = Modifier
                .size(48.dp)
                .testTag("music_like")
                .semantics { contentDescription = if (state.liked) "Unlike" else "Like" },
        ) {
            Text(if (state.liked) "♥" else "♡", fontSize = 22.sp)
        }
        IconButton(
            onClick = onShuffle,
            modifier = Modifier
                .size(48.dp)
                .testTag("music_shuffle")
                .semantics {
                    contentDescription = "Shuffle"
                    stateDescription = if (state.shuffle) "On" else "Off"
                },
        ) {
            Text("⤨", fontSize = 22.sp)
        }
        IconButton(
            onClick = onRepeat,
            modifier = Modifier
                .size(48.dp)
                .testTag("music_repeat")
                .semantics {
                    contentDescription = "Repeat"
                    stateDescription = if (state.repeatAll) "All" else "Off"
                },
        ) {
            Text("↻", fontSize = 22.sp)
        }
    }

    if (compact) {
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onOpenQueue,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("music_open_queue"),
        ) {
            Text("Queue / Library")
        }
    }
}

@Composable
private fun QueueContent(state: MusicState, onSelect: (Int) -> Unit) {
    Text(
        text = "Queue",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 4.dp),
    )
    state.tracks.forEachIndexed { index, track ->
        val current = index == state.selectedIndex
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable { onSelect(index) }
                .testTag("queue_item_$index")
                .semantics { contentDescription = "Play ${track.title}" }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (current) "▶" else "•",
                modifier = Modifier.width(24.dp),
                color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${track.artist} · ${track.durationLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider()
    }
    Spacer(Modifier.height(12.dp))
    Text(
        text = "Playlists",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 4.dp),
    )
    DefaultPlaylists.forEach { (name, count) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(
                text = count,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
