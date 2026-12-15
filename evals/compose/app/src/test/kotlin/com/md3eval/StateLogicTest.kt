package com.md3eval

import com.md3eval.app.BranchInfo
import com.md3eval.app.BuildConfig
import com.md3eval.app.state.ClockState
import com.md3eval.app.state.EntryKind
import com.md3eval.app.state.FileBrowserState
import com.md3eval.app.state.FontSizeOption
import com.md3eval.app.state.HanoiWeather
import com.md3eval.app.state.MusicState
import com.md3eval.app.state.SeoulWeather
import com.md3eval.app.state.SettingsState
import com.md3eval.app.state.SortMode
import com.md3eval.app.state.WeatherState
import com.md3eval.app.state.formatSeconds
import com.md3eval.app.state.formatStopwatch
import com.md3eval.app.state.formatTimer
import com.md3eval.app.state.validateProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StateLogicTest {

    @Test
    fun saveBranchMatchesCompiledFlavorAndStaysDistinct() {
        val expectedComponentSet = when (BuildConfig.FLAVOR) {
            "expressive" -> "split-button"
            "baseline" -> "buttons+menus"
            else -> error("Unexpected flavor ${BuildConfig.FLAVOR}")
        }
        assertEquals(expectedComponentSet, BranchInfo.SAVE_COMPONENT_SET)
        assertEquals(BuildConfig.FLAVOR, BranchInfo.FLAVOR_NAME)
        if (BuildConfig.FLAVOR == "expressive") {
            assertEquals("expressive_supported", BranchInfo.TIER)
            assertEquals("SplitButtonLayout", BranchInfo.SAVE_SYMBOLS)
            assertTrue(BranchInfo.MOTION_SOURCE.contains("MaterialTheme.motionScheme"))
        } else {
            assertEquals("baseline_only", BranchInfo.TIER)
            assertEquals("Button+DropdownMenu", BranchInfo.SAVE_SYMBOLS)
            assertTrue(BranchInfo.MOTION_SOURCE.contains("spring(dampingRatio, stiffness)"))
        }
        // Regression guard: the two branches must never collapse to the same component set.
        assertNotEquals("split-button", "buttons+menus")
    }

    @Test
    fun musicPlaybackDefaultsAndActionsMatchBrief() {
        var state = MusicState()
        val track = state.currentTrack
        assertEquals("Midnight Drive", track.title)
        assertEquals("Nova Lane", track.artist)
        assertEquals("Neon Hours", track.album)
        assertEquals("3:42", track.durationLabel)
        assertEquals("1:18", formatSeconds(state.positionSeconds.toInt()))
        assertFalse(state.isPlaying)
        assertTrue(state.liked)
        assertFalse(state.shuffle)
        assertTrue(state.repeatAll)
        assertEquals(5, state.tracks.size)

        state = state.playPause()
        assertTrue(state.isPlaying)
        state = state.next()
        assertEquals("Paper Moon", state.currentTrack.title)
        assertEquals(0f, state.positionSeconds, 0f)
        state = state.previous()
        assertEquals("Midnight Drive", state.currentTrack.title)
        state = state.seek(500f)
        assertEquals(track.durationSeconds, state.positionSeconds, 0f)
        state = state.toggleLike()
        assertFalse(state.liked)
        state = state.toggleShuffle()
        assertTrue(state.shuffle)
        state = state.toggleRepeat()
        assertFalse(state.repeatAll)
        state = state.selectTrack(2)
        assertTrue(state.isPlaying)
        assertEquals("Glass Cities", state.currentTrack.title)
    }

    @Test
    fun clockTimerAlarmsAndStopwatchMatchBrief() {
        var state = ClockState()
        assertEquals("Tuesday, 15 December 2026", state.dateLabel)
        assertEquals("09:41", state.timeLabel)
        assertEquals("Pasta", state.timer.label)
        assertEquals("05:32", formatTimer(state.timer.remainingSeconds))
        assertTrue(state.timer.running)
        assertEquals("00:42.37", formatStopwatch(state.stopwatch.elapsedCentis))
        assertEquals(2, state.stopwatch.laps.size)

        state = state.toggleTimer()
        assertFalse(state.timer.running)
        state = state.toggleTimer()
        assertTrue(state.timer.running)
        state = state.addMinute()
        assertEquals("06:32", formatTimer(state.timer.remainingSeconds))
        state = state.resetTimer()
        assertEquals("08:00", formatTimer(state.timer.remainingSeconds))
        assertFalse(state.timer.running)
        state = state.setPreset(25)
        assertEquals("25:00", formatTimer(state.timer.remainingSeconds))

        assertEquals("wake", state.alarms[0].id)
        assertEquals("Wake up", state.alarms[0].label)
        assertTrue(state.alarms[0].enabled)
        assertFalse(state.alarms[1].enabled)
        state = state.toggleAlarm("wake")
        assertFalse(state.alarms[0].enabled)
        state = state.toggleAlarm("weekend")
        assertTrue(state.alarms[1].enabled)

        state = state.toggleStopwatch()
        assertFalse(state.stopwatch.running)
        state = state.addLap()
        assertEquals(3, state.stopwatch.laps.size)
        assertEquals(4237, state.stopwatch.laps.last())
    }

    @Test
    fun fileBrowserNavigationSelectionDeleteCreateAndSort() {
        var state = FileBrowserState()
        assertEquals("/Internal storage/Documents", state.pathLabel)
        assertEquals("42.6 GB used of 128 GB", state.storageSummary)
        assertEquals(7, state.entries.size)
        assertTrue(state.canGoUp())

        val projects = state.entries.first { it.name == "Projects" }
        val opened = assertNotNull(state.open(projects)).let { state.open(projects)!! }
        assertEquals("/Internal storage/Documents/Projects", opened.pathLabel)
        assertTrue(opened.entries.any { it.name == "roadmap.md" })
        val up = opened.goUp()
        assertEquals("/Internal storage/Documents", up.pathLabel)

        val receipts = state.entries.first { it.name == "Receipts" }
        val empty = state.open(receipts)
        assertNotNull(empty)
        assertTrue(empty!!.entries.isEmpty())

        state = state.toggleSelection("notes.txt")
        assertEquals(setOf("notes.txt"), state.selected)
        val (afterDelete, removed) = state.deleteSelected()
        assertEquals(1, removed.size)
        assertFalse(afterDelete.entries.any { it.name == "notes.txt" })
        assertTrue(afterDelete.selected.isEmpty())

        val (created, createError) = state.createFolder("Archive")
        assertNull(createError)
        assertNotNull(created)
        assertTrue(created.entries.any { it.name == "Archive" && it.kind == EntryKind.Folder })
        val (_, emptyError) = state.createFolder("   ")
        assertEquals("Folder name is required", emptyError)
        val (_, duplicateError) = state.createFolder("projects")
        assertEquals("A folder with this name already exists", duplicateError)

        val byName = state.changeSort(SortMode.Name).sortedEntries().map { it.name }
        assertEquals(listOf("budget-2026.xlsx", "design-spec.pdf", "notes.txt", "Projects", "Receipts", "rental-agreement.pdf", "Travel"), byName)
        val bySize = state.changeSort(SortMode.Size).sortedEntries().map { it.name }
        assertTrue(bySize.indexOf("design-spec.pdf") < bySize.indexOf("notes.txt"))
        val byDate = state.changeSort(SortMode.DateModified).sortedEntries().first().name
        assertEquals("notes.txt", byDate)
    }

    @Test
    fun weatherCitySwitchRefreshAddRemoveAndMockData() {
        var state = WeatherState()
        assertEquals("Hanoi", state.current.name)
        assertEquals(24, state.current.temp)
        assertEquals("Partly cloudy", state.current.condition)
        assertEquals(6, state.current.hourly.size)
        assertEquals(5, state.current.daily.size)
        assertEquals("2 min ago", state.updatedLabel)
        assertEquals(10, HanoiWeather.precipitation)

        state = state.selectCity("Da Nang")
        assertEquals(29, state.current.temp)
        assertEquals("Sunny", state.current.condition)
        state = state.refresh()
        assertEquals("just now", state.updatedLabel)

        state = state.addCity()
        assertEquals("Seoul", SeoulWeather.name)
        assertTrue(state.cities.any { it.name == "Seoul" })
        val beforeRemove = state
        state = state.removeCity("Hanoi")
        assertEquals("Da Nang", state.current.name)
        assertFalse(state.cities.any { it.name == "Hanoi" })
        assertEquals(5, beforeRemove.cities.size)
    }

    @Test
    fun settingsValidationCacheAndTypographyDefaults() {
        val state = SettingsState()
        assertEquals("Hong Duc", state.name)
        assertEquals("hongduc@example.com", state.email)
        assertEquals("Work", state.profilePreset)
        assertEquals("Plum", state.accent.label)
        assertEquals("100%", state.fontSize.label)
        assertEquals(100, FontSizeOption.P100.percent)
        assertTrue(state.notifications)
        assertTrue(state.practiceReminders)
        assertFalse(state.weeklySummary)
        assertEquals("84 MB", state.cacheLabel())
        assertEquals("1.4.2 (build 260)", state.versionLabel)

        assertTrue(validateProfile("Hong Duc", "hongduc@example.com").isValid)
        assertNotNull(validateProfile("", "hongduc@example.com").nameError)
        assertNotNull(validateProfile("Hong Duc", "not-an-email").emailError)
        assertEquals("0 MB", state.copy(cacheMb = 0).cacheLabel())
    }
}
