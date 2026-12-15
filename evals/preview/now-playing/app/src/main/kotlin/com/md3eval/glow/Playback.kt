package com.md3eval.glow

import androidx.compose.runtime.saveable.listSaver

data class ArtworkColors(
    val top: Long,
    val mid: Long,
    val bottom: Long,
    val accent: Long,
)

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val initials: String,
    val artwork: ArtworkColors,
)

object MockLibrary {
    val tracks = listOf(
        Track(
            id = 0,
            title = "Midnight Drive",
            artist = "Nova Lane",
            album = "Neon Hours",
            durationSeconds = 222,
            initials = "MD",
            artwork = ArtworkColors(0xFF0B1026, 0xFF3A2BB8, 0xFFFF6B4A, 0xFFFFD166),
        ),
        Track(
            id = 1,
            title = "Paper Moon",
            artist = "Tessa Vale",
            album = "Paper Skies",
            durationSeconds = 245,
            initials = "PM",
            artwork = ArtworkColors(0xFF3B1F2B, 0xFF9A4C3D, 0xFFE9A178, 0xFFFFE8C7),
        ),
        Track(
            id = 2,
            title = "Glass Cities",
            artist = "Kairo",
            album = "Refractions",
            durationSeconds = 208,
            initials = "GC",
            artwork = ArtworkColors(0xFF04222B, 0xFF0E6B7A, 0xFF38C6C9, 0xFFE0FBFA),
        ),
        Track(
            id = 3,
            title = "Slow Signal",
            artist = "Mara Jun",
            album = "Static Bloom",
            durationSeconds = 177,
            initials = "SS",
            artwork = ArtworkColors(0xFF2A0B2E, 0xFF8A2E7A, 0xFFE56B9F, 0xFFFFD6B0),
        ),
    )
    const val INITIAL_POSITION_SECONDS = 78
}

enum class RepeatMode { OFF, ALL, ONE }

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

fun formatTime(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val minutes = safe / 60
    val secs = safe % 60
    return "%d:%02d".format(minutes, secs)
}

val PlaybackStateSaver = listSaver<PlaybackState, Any>(
    save = {
        listOf(
            it.trackIndex,
            it.isPlaying,
            it.positionSeconds,
            it.shuffle,
            it.repeatMode.name,
            it.liked.joinToString(",") { liked -> if (liked) "1" else "0" },
        )
    },
    restore = {
        PlaybackState(
            trackIndex = it[0] as Int,
            isPlaying = it[1] as Boolean,
            positionSeconds = it[2] as Int,
            shuffle = it[3] as Boolean,
            repeatMode = RepeatMode.valueOf(it[4] as String),
            liked = (it[5] as String).split(",").map { flag -> flag == "1" },
        )
    },
)
