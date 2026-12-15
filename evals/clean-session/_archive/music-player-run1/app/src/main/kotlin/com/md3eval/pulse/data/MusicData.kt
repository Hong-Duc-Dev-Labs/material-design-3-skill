package com.md3eval.pulse.data

import androidx.compose.ui.graphics.Color

/** Fixed, deterministic mock catalog for Pulse. No network, no audio files. */
data class Track(
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Float,
    val initials: String,
    val artStart: Color,
    val artEnd: Color,
)

data class Playlist(
    val name: String,
    val trackCount: Int,
)

enum class RepeatMode {
    Off, All, One;

    fun next(): RepeatMode = when (this) {
        Off -> All
        All -> One
        One -> Off
    }

    val label: String
        get() = when (this) {
            Off -> "off"
            All -> "all"
            One -> "one"
        }
}

/** The 5-track queue, in order. */
val PulseTracks: List<Track> = listOf(
    Track(
        title = "Midnight Drive",
        artist = "Nova Lane",
        album = "Neon Hours",
        durationSeconds = 222f,
        initials = "MD",
        artStart = Color(0xFF2B1A5E),
        artEnd = Color(0xFF7A2D6B),
    ),
    Track(
        title = "Paper Moon",
        artist = "Tessa Vale",
        album = "Silver Static",
        durationSeconds = 245f,
        initials = "PM",
        artStart = Color(0xFF1E3A5F),
        artEnd = Color(0xFF3F6E8C),
    ),
    Track(
        title = "Glass Cities",
        artist = "Kairo",
        album = "Night Transit",
        durationSeconds = 208f,
        initials = "GC",
        artStart = Color(0xFF0E3B43),
        artEnd = Color(0xFF1F6F6B),
    ),
    Track(
        title = "Slow Signal",
        artist = "Mara Jun",
        album = "Low Frequency",
        durationSeconds = 177f,
        initials = "SS",
        artStart = Color(0xFF3B1F3F),
        artEnd = Color(0xFF7A3B5E),
    ),
    Track(
        title = "Afterglow",
        artist = "Nova Lane",
        album = "Neon Hours",
        durationSeconds = 252f,
        initials = "AG",
        artStart = Color(0xFF5A2238),
        artEnd = Color(0xFF8E3B2F),
    ),
)

val PulsePlaylists: List<Playlist> = listOf(
    Playlist(name = "Late Night", trackCount = 12),
    Playlist(name = "Focus", trackCount = 28),
    Playlist(name = "Commute", trackCount = 9),
)

/** Initial playback state required by the brief. */
const val INITIAL_TRACK_INDEX = 0
const val INITIAL_POSITION_SECONDS = 78f // 1:18
const val INITIAL_LIKED_MASK = 1 // track 0 liked

fun formatTime(seconds: Float): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val minutes = total / 60
    val secs = total % 60
    return "$minutes:${secs.toString().padStart(2, '0')}"
}

fun nextIndex(current: Int, size: Int): Int = (current + 1) % size

fun previousIndex(current: Int, size: Int): Int = (current - 1 + size) % size

fun isLiked(mask: Int, index: Int): Boolean = ((mask shr index) and 1) == 1

fun toggleLiked(mask: Int, index: Int): Int = mask xor (1 shl index)
