package com.md3eval.skyline

import com.md3eval.skyline.data.CityCatalog
import com.md3eval.skyline.data.DefaultSavedCityIds
import com.md3eval.skyline.data.SkylineState
import com.md3eval.skyline.data.addCity
import com.md3eval.skyline.data.cancelRemove
import com.md3eval.skyline.data.confirmRemove
import com.md3eval.skyline.data.dismissRemoved
import com.md3eval.skyline.data.refresh
import com.md3eval.skyline.data.requestRemove
import com.md3eval.skyline.data.selectCity
import com.md3eval.skyline.data.undoRemove
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherStateTest {

    @Test
    fun initialStateMatchesBriefData() {
        val state = SkylineState()
        assertEquals(DefaultSavedCityIds, state.savedCityIds)
        assertEquals("hanoi", state.selectedCityId)
        assertEquals("2 min ago", state.updatedLabel)

        val hanoi = state.selectedCity
        assertEquals("Hanoi", hanoi.name)
        assertEquals(24, hanoi.tempC)
        assertEquals("Partly cloudy", hanoi.condition)
        assertEquals(26, hanoi.feelsLikeC)
        assertEquals(28, hanoi.highC)
        assertEquals(19, hanoi.lowC)
        assertEquals(68, hanoi.humidityPercent)
        assertEquals("12 km/h NE", hanoi.wind)
        assertEquals(10, hanoi.precipitationPercent)
        assertEquals(
            listOf("10:00", "11:00", "12:00", "13:00", "14:00", "15:00"),
            hanoi.hourly.map { it.time },
        )
        assertEquals(
            listOf("Partly cloudy", "Sunny", "Sunny", "Partly cloudy", "Rain 40%", "Rain 60%"),
            hanoi.hourly.map { it.condition },
        )
        assertEquals(listOf("Tue", "Wed", "Thu", "Fri", "Sat"), hanoi.daily.map { it.day })
        assertEquals(listOf(28, 26, 27, 24, 25), hanoi.daily.map { it.highC })
        assertEquals(listOf(19, 20, 18, 17, 18), hanoi.daily.map { it.lowC })
        assertEquals(listOf("Partly cloudy", "Rain 70%", "Cloudy", "Rain 60%", "Sunny"), hanoi.daily.map { it.condition })
    }

    @Test
    fun everyCatalogCityHasCompleteForecast() {
        assertEquals(listOf("hanoi", "danang", "tokyo", "london", "seoul"), CityCatalog.keys.toList())
        CityCatalog.values.forEach { city ->
            assertEquals(6, city.hourly.size)
            assertEquals(5, city.daily.size)
            assertTrue(city.condition.isNotBlank())
            assertTrue(city.wind.isNotBlank())
        }
    }

    @Test
    fun switchCityUpdatesCurrentHourlyAndDailyData() {
        val switched = SkylineState().selectCity("danang")
        assertEquals("danang", switched.selectedCityId)
        assertEquals(29, switched.selectedCity.tempC)
        assertEquals("Sunny", switched.selectedCity.condition)
        assertEquals("Da Nang", switched.selectedCity.name)
        assertTrue(switched.selectedCity.hourly != SkylineState().selectedCity.hourly)
        assertTrue(switched.selectedCity.daily != SkylineState().selectedCity.daily)
        // Selecting a city that is not saved is ignored.
        assertEquals(switched, switched.selectCity("seoul"))
    }

    @Test
    fun addCityAddsSeoulOnce() {
        val state = SkylineState()
        assertEquals(listOf("seoul"), state.addableCityIds)
        val added = state.addCity("seoul")
        assertEquals(listOf("hanoi", "danang", "tokyo", "london", "seoul"), added.savedCityIds)
        assertEquals("hanoi", added.selectedCityId)
        assertEquals(emptyList<String>(), added.addableCityIds)
        assertEquals(added, added.addCity("seoul"))
        val seoul = CityCatalog.getValue("seoul")
        assertEquals(8, seoul.tempC)
        assertEquals("Cloudy", seoul.condition)
    }

    @Test
    fun removeSelectedCityConfirmsSelectsNextAndUndoRestores() {
        val state = SkylineState()
        val requested = state.requestRemove("hanoi")
        assertEquals("hanoi", requested.pendingRemovalId)
        assertEquals(state, requested.cancelRemove())

        val removed = requested.confirmRemove()
        assertNull(removed.pendingRemovalId)
        assertEquals(listOf("danang", "tokyo", "london"), removed.savedCityIds)
        assertEquals("danang", removed.selectedCityId)
        assertNotNull(removed.removed)

        val undone = removed.undoRemove()
        assertEquals(DefaultSavedCityIds, undone.savedCityIds)
        assertEquals("hanoi", undone.selectedCityId)
        assertNull(undone.removed)
    }

    @Test
    fun removingNonSelectedCityKeepsSelection() {
        val state = SkylineState().selectCity("tokyo").requestRemove("london")
        val removed = state.confirmRemove()
        assertEquals("tokyo", removed.selectedCityId)
        assertEquals(listOf("hanoi", "danang", "tokyo"), removed.savedCityIds)
        val undone = removed.undoRemove()
        assertEquals(DefaultSavedCityIds, undone.savedCityIds)
        assertEquals("tokyo", undone.selectedCityId)
    }

    @Test
    fun lastSavedCityCannotBeRemoved() {
        var state = SkylineState().addCity("seoul")
        listOf("hanoi", "danang", "tokyo", "london").forEach { id ->
            state = state.requestRemove(id).confirmRemove().dismissRemoved()
        }
        assertEquals(listOf("seoul"), state.savedCityIds)
        val blocked = state.requestRemove("seoul").confirmRemove()
        assertEquals(listOf("seoul"), blocked.savedCityIds)
        assertFalse(blocked.pendingRemovalId != null)
        assertNull(blocked.removed)
    }

    @Test
    fun refreshUpdatesTimestamp() {
        val refreshed = SkylineState().refresh()
        assertEquals("just now", refreshed.updatedLabel)
        assertEquals("hanoi", refreshed.selectedCityId)
    }
}
