package com.md3eval.tempo

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatsTest {
    @Test
    fun stopwatchFormatsCentiseconds() {
        assertEquals("00:42.37", formatStopwatch(4237L))
        assertEquals("00:12.84", formatStopwatch(1284L))
        assertEquals("00:29.53", formatStopwatch(2953L))
        assertEquals("01:05.00", formatStopwatch(6500L))
    }

    @Test
    fun countdownFormatsMinutesAndSeconds() {
        assertEquals("05:32", formatCountdown(332))
        assertEquals("08:00", formatCountdown(480))
        assertEquals("00:00", formatCountdown(-5))
    }

    @Test
    fun daysFormatFixedSchedules() {
        assertEquals("Mon, Tue, Wed, Thu, Fri", formatDays(WEEKDAYS))
        assertEquals("Sat, Sun", formatDays(WEEKEND))
        assertEquals("Every day", formatDays(ALL_DAYS))
        assertEquals("No repeat", formatDays(emptyList()))
    }

    @Test
    fun clockFormats24Hour() {
        assertEquals("07:00", formatClockTime(7, 0))
        assertEquals("08:30", formatClockTime(8, 30))
    }
}
