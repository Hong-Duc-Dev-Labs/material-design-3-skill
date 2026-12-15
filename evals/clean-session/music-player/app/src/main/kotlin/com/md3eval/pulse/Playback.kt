package com.md3eval.pulse

import androidx.compose.runtime.saveable.listSaver

enum class RepeatMode { OFF, ALL, ONE }

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val initials: String,
)

data class Playlist(
    val name: String,
    val trackCount: Int,
)

object MockLibrary {
    val tracks = listOf(
        Track(0, "Midnight Drive", "Nova Lane", "Neon Hours", 222, "MD"),
        Track(1, "Paper Moon", "Tessa Vale", "Paper Skies", 245, "PM"),
        Track(2, "Glass Cities", "Kairo", "Refractions", 208, "GC"),
        Track(3, "Slow Signal", "Mara Jun", "Static Bloom", 177, "SS"),
        Track(4, "Afterglow", "Nova Lane", "Neon Hours", 252, "AG"),
    )

    val playlists = listOf(
        Playlist("Late Night", 12),
        Playlist("Focus", 28),
        Playlist("Commute", 9),
    )

    const val INITIAL_POSITION_SECONDS = 78
}

data class PlaybackState(
    val trackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionSeconds: Int = MockLibrary.INITIAL_POSITION_SECONDS,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val liked: List<Boolean> = List(MockLibrary.tracks.size) { it == 0 },
) {
    val track: Track get() = MockLibrary.tracks[trackIndex]
    val isLiked: Boolean get() = liked[trackIndex]
}

fun PlaybackState.togglePlay(): PlaybackState = copy(isPlaying = !isPlaying)

fun PlaybackState.toggleLike(): PlaybackState =
    copy(liked = liked.toMutableList().also { it[trackIndex] = !it[trackIndex] })

fun PlaybackState.toggleShuffle(): PlaybackState = copy(shuffle = !shuffle)

fun PlaybackState.cycleRepeat(): PlaybackState = when (repeatMode) {
    RepeatMode.ALL -> RepeatMode.ONE
    RepeatMode.ONE -> RepeatMode.OFF
    RepeatMode.OFF -> RepeatMode.ALL
}.let { copy(repeatMode = it) }

fun PlaybackState.seekTo(seconds: Int): PlaybackState =
    copy(positionSeconds = seconds.coerceIn(0, track.durationSeconds))

fun PlaybackState.selectTrack(index: Int): PlaybackState {
    val safeIndex = index.coerceIn(0, MockLibrary.tracks.lastIndex)
    if (safeIndex == trackIndex) return this
    return copy(trackIndex = safeIndex, positionSeconds = 0)
}

fun PlaybackState.nextTrack(): PlaybackState {
    val count = MockLibrary.tracks.size
    val step = if (shuffle) 2 else 1
    return copy(trackIndex = (trackIndex + step) % count, positionSeconds = 0)
}

fun PlaybackState.previousTrack(): PlaybackState {
    val count = MockLibrary.tracks.size
    val step = if (shuffle) 2 else 1
    return copy(trackIndex = (trackIndex - step + count) % count, positionSeconds = 0)
}

fun PlaybackState.tick(): PlaybackState {
    if (!isPlaying) return this
    if (positionSeconds + 1 < track.durationSeconds) {
        return copy(positionSeconds = positionSeconds + 1)
    }
    return when (repeatMode) {
        RepeatMode.ONE -> copy(positionSeconds = 0)
        RepeatMode.ALL -> copy(
            trackIndex = (trackIndex + if (shuffle) 2 else 1) % MockLibrary.tracks.size,
            positionSeconds = 0,
        )
        RepeatMode.OFF -> if (trackIndex == MockLibrary.tracks.lastIndex) {
            copy(positionSeconds = track.durationSeconds, isPlaying = false)
        } else {
            copy(trackIndex = trackIndex + 1, positionSeconds = 0)
        }
    }
}

fun formatTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "%d:%02d".format(safe / 60, safe % 60)
}

val PlaybackStateSaver = listSaver<PlaybackState, Any>(
    save = { state ->
        listOf(
            state.trackIndex,
            state.isPlaying,
            state.positionSeconds,
            state.shuffle,
            state.repeatMode.ordinal,
            state.liked.map { if (it) 1 else 0 },
        )
    },
    restore = { values ->
        @Suppress("UNCHECKED_CAST")
        val likedRaw = values[5] as List<Int>
        PlaybackState(
            trackIndex = values[0] as Int,
            isPlaying = values[1] as Boolean,
            positionSeconds = values[2] as Int,
            shuffle = values[3] as Boolean,
            repeatMode = RepeatMode.entries[values[4] as Int],
            liked = likedRaw.map { it == 1 },
        )
    },
)
