package com.md3eval.studio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsLogicTest {

    @Test
    fun defaultStateMatchesBriefMockData() {
        val state = SettingsState()
        assertEquals("Hong Duc", state.profile.name)
        assertEquals("hongduc@example.com", state.profile.email)
        assertEquals(ProfilePreset.Work, state.preset)
        assertEquals(ThemeMode.System, state.themeMode)
        assertTrue(state.dynamicColor)
        assertEquals(AccentOption.Plum, state.accent)
        assertEquals(FontSizeOption.Default, state.fontSize)
        assertTrue(state.notifications)
        assertTrue(state.practiceReminders)
        assertFalse(state.weeklySummary)
        assertEquals("84 MB", state.cacheLabel)
    }

    @Test
    fun profileValidationRequiresNameAndAtSign() {
        val errors = validateProfile("   ", "hongduc.example.com")
        assertNotNull(errors.name)
        assertNotNull(errors.email)
        assertTrue(errors.hasErrors)

        val valid = validateProfile(" Hong Duc ", " hongduc@example.com ")
        assertNull(valid.name)
        assertNull(valid.email)
        assertFalse(valid.hasErrors)
    }

    @Test
    fun saveProfileUpdatesTrimmedValuesOnlyWhenValid() {
        val state = SettingsState()
        val saved = state.saveProfile("  Minh Anh ", " minh@example.com ")
        assertEquals("Minh Anh", saved.profile.name)
        assertEquals("minh@example.com", saved.profile.email)

        val rejected = state.saveProfile("", "no-at-sign")
        assertEquals(state, rejected)
    }

    @Test
    fun selectingPresetUpdatesProfileAndSelectedPreset() {
        val travel = SettingsState().withPreset(ProfilePreset.Travel)
        assertEquals(ProfilePreset.Travel, travel.preset)
        assertEquals("Hong Duc", travel.profile.name)
        assertEquals("hongduc.travel@example.com", travel.profile.email)
    }

    @Test
    fun clearCacheResetsValueToZero() {
        assertEquals(0, SettingsState().clearCache().cacheSizeMb)
        assertEquals("0 MB", SettingsState().clearCache().cacheLabel)
    }

    @Test
    fun appearanceSummaryReflectsThemeFontAndDynamicColor() {
        val state = SettingsState(
            themeMode = ThemeMode.Dark,
            dynamicColor = false,
            accent = AccentOption.Forest,
            fontSize = FontSizeOption.Larger,
        )
        assertEquals("Dark · Forest · 150%", state.appearanceSummary)
    }
}
