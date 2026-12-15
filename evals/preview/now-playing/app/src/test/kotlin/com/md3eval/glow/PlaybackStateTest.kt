package com.md3eval.glow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStateTest {
    @Test
    fun playLikeAndSeekClamp() {
        var state = PlaybackState()
        assertFalse(state.isPlaying)
        assertTrue(state.isLiked)
        state = state.togglePlay().toggleLike().seekTo(9999)
        assertTrue(state.isPlaying)
        assertFalse(state.isLiked)
        assertEquals(state.track.durationSeconds, state.positionSeconds)
    }

    @Test
    fun trackNavigationAndRepeatCycleWrap() {
        var state = PlaybackState().previousTrack()
        assertEquals(MockLibrary.tracks.lastIndex, state.trackIndex)
        state = state.nextTrack()
        assertEquals(0, state.trackIndex)
        assertEquals(RepeatMode.ONE, state.cycleRepeat().repeatMode)
        assertEquals(RepeatMode.OFF, state.cycleRepeat().cycleRepeat().repeatMode)
    }

    @Test
    fun selectingTrackResetsPosition() {
        val state = PlaybackState().seekTo(90).selectTrack(2)
        assertEquals(2, state.trackIndex)
        assertEquals(0, state.positionSeconds)
        assertNotEquals(MockLibrary.tracks[0].title, state.track.title)
    }
}
