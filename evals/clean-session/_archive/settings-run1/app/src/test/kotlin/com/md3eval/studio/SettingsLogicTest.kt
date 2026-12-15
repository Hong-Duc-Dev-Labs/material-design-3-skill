package com.md3eval.studio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsLogicTest {

    @Test
    fun validateProfileFlagsEmptyNameAndEmailWithoutAt() {
        val result = validateProfile("   ", "hongduc.example.com")
        assertNotNull(result.nameError)
        assertNotNull(result.emailError)
        assertFalse(result.isValid)
        assertTrue(result.emailError!!.contains("@"))
    }

    @Test
    fun validateProfileFlagsBlankEmail() {
        val result = validateProfile("Hong Duc", "  ")
        assertNull(result.nameError)
        assertNotNull(result.emailError)
        assertFalse(result.isValid)
    }

    @Test
    fun validateProfileAcceptsValidTrimmedInput() {
        val result = validateProfile("  Hong Duc  ", "  hongduc@example.com ")
        assertNull(result.nameError)
        assertNull(result.emailError)
        assertTrue(result.isValid)
    }

    @Test
    fun themeModeSystemFollowsDeviceAndOverridesWork() {
        assertTrue(resolveDarkTheme(ThemeMode.SYSTEM, systemDark = true))
        assertFalse(resolveDarkTheme(ThemeMode.SYSTEM, systemDark = false))
        assertTrue(resolveDarkTheme(ThemeMode.DARK, systemDark = false))
        assertFalse(resolveDarkTheme(ThemeMode.LIGHT, systemDark = true))
    }

    @Test
    fun dynamicColorRequiresBothSettingAndPlatformSupport() {
        assertTrue(shouldUseDynamicColor(dynamicColor = true, supportsDynamicColor = true))
        assertFalse(shouldUseDynamicColor(dynamicColor = false, supportsDynamicColor = true))
        assertFalse(shouldUseDynamicColor(dynamicColor = true, supportsDynamicColor = false))
    }

    @Test
    fun fontPresetsExposeExpectedScales() {
        assertEquals(1f, FontSize.PERCENT_100.scale)
        assertEquals(1.25f, FontSize.PERCENT_125.scale)
        assertEquals(1.5f, FontSize.PERCENT_150.scale)
        assertEquals(1.5f, scaledTypography(FontSize.PERCENT_150.scale).bodyLarge.fontSize.value /
            scaledTypography(1f).bodyLarge.fontSize.value, 0.001f)
    }

    @Test
    fun cacheSizeFormatsFixedMegabytesWithoutNegatives() {
        assertEquals("84 MB", formatCacheSize(84))
        assertEquals("0 MB", formatCacheSize(0))
        assertEquals("0 MB", formatCacheSize(-5))
    }

    @Test
    fun defaultStateMatchesBriefMockData() {
        val state = SettingsUiState()
        assertEquals("Hong Duc", state.accountName)
        assertEquals("hongduc@example.com", state.accountEmail)
        assertEquals(ProfilePreset.WORK, state.preset)
        assertEquals(ThemeMode.SYSTEM, state.themeMode)
        assertTrue(state.dynamicColor)
        assertEquals(Accent.PLUM, state.accent)
        assertEquals(FontSize.PERCENT_100, state.fontSize)
        assertTrue(state.notifications)
        assertTrue(state.practiceReminders)
        assertFalse(state.weeklySummary)
        assertEquals(84, state.cacheMb)
    }
}
