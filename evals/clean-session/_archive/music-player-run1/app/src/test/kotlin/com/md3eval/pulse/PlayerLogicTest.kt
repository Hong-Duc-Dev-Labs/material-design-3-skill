package com.md3eval.pulse

import com.md3eval.pulse.data.PulsePlaylists
import com.md3eval.pulse.data.PulseTracks
import com.md3eval.pulse.data.RepeatMode
import com.md3eval.pulse.data.formatTime
import com.md3eval.pulse.data.isLiked
import com.md3eval.pulse.data.nextIndex
import com.md3eval.pulse.data.previousIndex
import com.md3eval.pulse.data.toggleLiked
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerLogicTest {

    @Test
    fun mockCatalogMatchesBrief() {
        assertEquals("Midnight Drive", PulseTracks[0].title)
        assertEquals("Nova Lane", PulseTracks[0].artist)
        assertEquals("Neon Hours", PulseTracks[0].album)
        assertEquals(222, PulseTracks[0].durationSeconds.toInt())
        assertEquals(
            listOf("Paper Moon", "Glass Cities", "Slow Signal", "Afterglow"),
            PulseTracks.drop(1).map { it.title },
        )
        assertEquals(listOf("Late Night", "Focus", "Commute"), PulsePlaylists.map { it.name })
        assertEquals(listOf(12, 28, 9), PulsePlaylists.map { it.trackCount })
    }

    @Test
    fun formatsClockValues() {
        assertEquals("0:00", formatTime(0f))
        assertEquals("1:18", formatTime(78f))
        assertEquals("3:42", formatTime(222f))
        assertEquals("4:12", formatTime(252f))
    }

    @Test
    fun queueNavigationWrapsAtBothEnds() {
        assertEquals(1, nextIndex(0, 5))
        assertEquals(0, nextIndex(4, 5))
        assertEquals(4, previousIndex(0, 5))
        assertEquals(3, previousIndex(4, 5))
    }

    @Test
    fun repeatCyclesThroughAllThreeModes() {
        assertEquals(RepeatMode.One, RepeatMode.All.next())
        assertEquals(RepeatMode.Off, RepeatMode.One.next())
        assertEquals(RepeatMode.All, RepeatMode.Off.next())
    }

    @Test
    fun likeMaskTracksIndependentTracks() {
        val initial = 1
        assertTrue(isLiked(initial, 0))
        assertFalse(isLiked(initial, 1))

        val afterUnlike = toggleLiked(initial, 0)
        assertFalse(isLiked(afterUnlike, 0))

        val afterLikeSecond = toggleLiked(afterUnlike, 1)
        assertTrue(isLiked(afterLikeSecond, 1))
        assertFalse(isLiked(afterLikeSecond, 0))
    }
}
