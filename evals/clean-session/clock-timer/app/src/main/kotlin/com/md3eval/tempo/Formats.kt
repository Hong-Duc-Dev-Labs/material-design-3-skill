package com.md3eval.tempo

import java.util.Locale

val ALL_DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
val WEEKDAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
val WEEKEND = listOf("Sat", "Sun")

fun formatClockTime(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour, minute)

fun formatCountdown(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
}

fun formatStopwatch(centis: Long): String {
    val value = centis.coerceAtLeast(0L)
    val minutes = value / 6000L
    val seconds = (value / 100L) % 60L
    val hundredths = value % 100L
    return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, hundredths)
}

fun formatDays(days: List<String>): String {
    val ordered = ALL_DAYS.filter { it in days }
    return when {
        ordered.isEmpty() -> "No repeat"
        ordered == ALL_DAYS -> "Every day"
        else -> ordered.joinToString(", ")
    }
}
