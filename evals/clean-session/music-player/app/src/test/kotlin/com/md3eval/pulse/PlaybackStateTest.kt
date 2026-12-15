package com.md3eval.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStateTest {
    @Test
    fun initialStateMatchesBriefMockData() {
        val state = PlaybackState()
        assertEquals("Midnight Drive", state.track.title)
        assertEquals("Nova Lane", state.track.artist)
        assertEquals("Neon Hours", state.track.album)
        assertEquals(222, state.track.durationSeconds)
        assertEquals(78, state.positionSeconds)
        assertTrue(state.isLiked)
        assertFalse(state.shuffle)
        assertEquals(RepeatMode.ALL, state.repeatMode)
        assertFalse(state.isPlaying)
        assertEquals(
            listOf(
                "Midnight Drive" to 222,
                "Paper Moon" to 245,
                "Glass Cities" to 208,
                "Slow Signal" to 177,
                "Afterglow" to 252,
            ),
            MockLibrary.tracks.map { it.title to it.durationSeconds },
        )
        assertEquals(listOf("Late Night" to 12, "Focus" to 28, "Commute" to 9),
            MockLibrary.playlists.map { it.name to it.trackCount })
    }

    @Test
    fun playPauseAndLikeToggle() {
        val playing = PlaybackState().togglePlay()
        assertTrue(playing.isPlaying)
        assertFalse(playing.togglePlay().isPlaying)

        val unliked = PlaybackState().toggleLike()
        assertFalse(unliked.isLiked)
        assertTrue(unliked.toggleLike().isLiked)
        // Liking one track leaves other tracks untouched.
        assertFalse(unliked.liked[1])
    }

    @Test
    fun nextAndPreviousChangeTrackWithinQueue() {
        val next = PlaybackState().nextTrack()
        assertEquals(1, next.trackIndex)
        assertEquals(0, next.positionSeconds)
        assertEquals(0, PlaybackState(trackIndex = 4).nextTrack().trackIndex)
        assertEquals(4, PlaybackState().previousTrack().trackIndex)
        assertEquals(3, PlaybackState(trackIndex = 4).previousTrack().trackIndex)
    }

    @Test
    fun shuffleChangesNextSelectionAndToggles() {
        val shuffled = PlaybackState().toggleShuffle()
        assertTrue(shuffled.shuffle)
        assertEquals(2, shuffled.nextTrack().trackIndex)
        assertFalse(shuffled.toggleShuffle().shuffle)
    }

    @Test
    fun selectTrackResetsPositionAndSameTrackKeepsProgress() {
        val selected = PlaybackState().selectTrack(3)
        assertEquals(3, selected.trackIndex)
        assertEquals(0, selected.positionSeconds)
        assertFalse(selected.isPlaying)

        val same = PlaybackState().selectTrack(0)
        assertEquals(78, same.positionSeconds)
    }

    @Test
    fun seekClampsToTrackBounds() {
        assertEquals(0, PlaybackState().seekTo(-10).positionSeconds)
        assertEquals(222, PlaybackState().seekTo(9_999).positionSeconds)
        assertEquals(120, PlaybackState().seekTo(120).positionSeconds)
    }

    @Test
    fun repeatCyclesOffAllOne() {
        val all = PlaybackState()
        val one = all.cycleRepeat()
        assertEquals(RepeatMode.ONE, one.repeatMode)
        val off = one.cycleRepeat()
        assertEquals(RepeatMode.OFF, off.repeatMode)
        assertEquals(RepeatMode.ALL, off.cycleRepeat().repeatMode)
    }

    @Test
    fun tickAdvancesAndHandlesRepeatModes() {
        val playing = PlaybackState(positionSeconds = 221).togglePlay()
        val wrapped = playing.tick()
        assertEquals(1, wrapped.trackIndex)
        assertEquals(0, wrapped.positionSeconds)
        assertTrue(wrapped.isPlaying)

        val repeatOne = playing.copy(repeatMode = RepeatMode.ONE).tick()
        assertEquals(0, repeatOne.trackIndex)
        assertEquals(0, repeatOne.positionSeconds)
        assertTrue(repeatOne.isPlaying)

        val lastOff = PlaybackState(trackIndex = 4, isPlaying = true, positionSeconds = 251, repeatMode = RepeatMode.OFF)
        val stopped = lastOff.tick()
        assertEquals(4, stopped.trackIndex)
        assertEquals(252, stopped.positionSeconds)
        assertFalse(stopped.isPlaying)
    }

    @Test
    fun formatTimeShowsMinutesAndPaddedSeconds() {
        assertEquals("1:18", formatTime(78))
        assertEquals("3:42", formatTime(222))
        assertEquals("0:05", formatTime(5))
        assertEquals("0:00", formatTime(-3))
    }
}
