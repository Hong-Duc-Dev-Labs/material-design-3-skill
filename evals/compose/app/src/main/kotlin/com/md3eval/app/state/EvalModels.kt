package com.md3eval.app.state

/** Pure state model and reducers for the five Phase 4 reference screens. */

enum class ThemeMode(val label: String) {
    System("System"),
    Light("Light"),
    Dark("Dark"),
}

enum class AccentOption(val label: String) {
    Plum("Plum"),
    Ocean("Ocean"),
    Forest("Forest"),
}

enum class FontSizeOption(val percent: Int) {
    P100(100),
    P125(125),
    P150(150),
    ;

    val label: String get() = "$percent%"
}

enum class SortMode(val label: String) {
    Name("Name"),
    DateModified("Date modified"),
    Size("Size"),
}

enum class EntryKind { Folder, File }

// ---------------------------------------------------------------------------
// Music Player
// ---------------------------------------------------------------------------

data class Track(
    val title: String,
    val artist: String,
    val album: String,
    val durationLabel: String,
    val durationSeconds: Float,
)

val DefaultTracks: List<Track> = listOf(
    Track("Midnight Drive", "Nova Lane", "Neon Hours", "3:42", 222f),
    Track("Paper Moon", "Tessa Vale", "Paper Moon", "4:05", 245f),
    Track("Glass Cities", "Kairo", "Glass Cities", "3:28", 208f),
    Track("Slow Signal", "Mara Jun", "Slow Signal", "2:57", 177f),
    Track("Afterglow", "Nova Lane", "Neon Hours", "4:12", 252f),
)

val DefaultPlaylists: List<Pair<String, String>> = listOf(
    "Late Night" to "12 tracks",
    "Focus" to "28 tracks",
    "Commute" to "9 tracks",
)

data class MusicState(
    val tracks: List<Track> = DefaultTracks,
    val selectedIndex: Int = 0,
    val isPlaying: Boolean = false,
    val liked: Boolean = true,
    val shuffle: Boolean = false,
    val repeatAll: Boolean = true,
    val positionSeconds: Float = 78f,
) {
    val currentTrack: Track get() = tracks[selectedIndex.coerceIn(0, tracks.lastIndex)]

    fun playPause(): MusicState = copy(isPlaying = !isPlaying)

    fun next(): MusicState = copy(
        selectedIndex = (selectedIndex + 1) % tracks.size,
        positionSeconds = 0f,
    )

    fun previous(): MusicState = copy(
        selectedIndex = (selectedIndex - 1 + tracks.size) % tracks.size,
        positionSeconds = 0f,
    )

    fun selectTrack(index: Int): MusicState = copy(
        selectedIndex = index.coerceIn(0, tracks.lastIndex),
        isPlaying = true,
        positionSeconds = 0f,
    )

    fun toggleLike(): MusicState = copy(liked = !liked)

    fun toggleShuffle(): MusicState = copy(shuffle = !shuffle)

    fun toggleRepeat(): MusicState = copy(repeatAll = !repeatAll)

    fun seek(seconds: Float): MusicState =
        copy(positionSeconds = seconds.coerceIn(0f, currentTrack.durationSeconds))
}

fun formatSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "%d:%02d".format(safe / 60, safe % 60)
}

// ---------------------------------------------------------------------------
// Clock & Timer
// ---------------------------------------------------------------------------

data class Alarm(
    val id: String,
    val time: String,
    val label: String,
    val days: String,
    val enabled: Boolean,
)

data class TimerState(
    val label: String = "Pasta",
    val totalSeconds: Int = 480,
    val remainingSeconds: Int = 332,
    val running: Boolean = true,
)

data class StopwatchState(
    val elapsedCentis: Int = 4237,
    val running: Boolean = true,
    val laps: List<Int> = listOf(1284, 2953),
)

val TimerPresets: List<Int> = listOf(1, 5, 10, 25)

data class ClockState(
    val dateLabel: String = "Tuesday, 15 December 2026",
    val timeLabel: String = "09:41",
    val timer: TimerState = TimerState(),
    val stopwatch: StopwatchState = StopwatchState(),
    val alarms: List<Alarm> = listOf(
        Alarm("wake", "07:00", "Wake up", "Mon, Tue, Wed, Thu, Fri", true),
        Alarm("weekend", "08:30", "Weekend", "Sat, Sun", false),
    ),
) {
    fun toggleTimer(): ClockState = copy(timer = timer.copy(running = !timer.running))

    fun addMinute(): ClockState =
        copy(timer = timer.copy(remainingSeconds = timer.remainingSeconds + 60))

    fun resetTimer(): ClockState =
        copy(timer = timer.copy(remainingSeconds = timer.totalSeconds, running = false))

    fun setPreset(minutes: Int): ClockState {
        val seconds = minutes * 60
        return copy(timer = timer.copy(totalSeconds = seconds, remainingSeconds = seconds, running = false))
    }

    fun toggleAlarm(id: String): ClockState = copy(
        alarms = alarms.map { alarm ->
            if (alarm.id == id) alarm.copy(enabled = !alarm.enabled) else alarm
        },
    )

    fun toggleStopwatch(): ClockState =
        copy(stopwatch = stopwatch.copy(running = !stopwatch.running))

    fun addLap(): ClockState =
        copy(stopwatch = stopwatch.copy(laps = stopwatch.laps + stopwatch.elapsedCentis))
}

fun formatTimer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}

fun formatStopwatch(centis: Int): String {
    val safe = centis.coerceAtLeast(0)
    val minutes = safe / 6000
    val rem = safe % 6000
    return "%02d:%02d.%02d".format(minutes, rem / 100, rem % 100)
}

// ---------------------------------------------------------------------------
// File Manager
// ---------------------------------------------------------------------------

data class FileEntry(
    val name: String,
    val kind: EntryKind,
    val meta: String,
    val modified: String,
    val dateKey: Int,
    val sizeKb: Int = -1,
)

val DocumentEntries: List<FileEntry> = listOf(
    FileEntry("Projects", EntryKind.Folder, "12 items", "Dec 12", 20261212),
    FileEntry("Receipts", EntryKind.Folder, "8 items", "Dec 10", 20261210),
    FileEntry("Travel", EntryKind.Folder, "24 items", "Nov 28", 20261128),
    FileEntry("budget-2026.xlsx", EntryKind.File, "124 KB", "Dec 14", 20261214, 124),
    FileEntry("rental-agreement.pdf", EntryKind.File, "2.4 MB", "Dec 08", 20261208, 2458),
    FileEntry("notes.txt", EntryKind.File, "18 KB", "Dec 15", 20261215, 18),
    FileEntry("design-spec.pdf", EntryKind.File, "5.1 MB", "Dec 11", 20261211, 5222),
)

val RootEntries: List<FileEntry> = listOf(
    FileEntry("Downloads", EntryKind.Folder, "18 items", "Dec 14", 20261214),
    FileEntry("Pictures", EntryKind.Folder, "64 items", "Dec 13", 20261213),
    FileEntry("Documents", EntryKind.Folder, "12 items", "Dec 12", 20261212),
)

fun contentsForPath(segments: List<String>): List<FileEntry> = when (segments.joinToString("/")) {
    "Internal storage" -> RootEntries
    "Internal storage/Documents" -> DocumentEntries
    "Internal storage/Documents/Projects" -> listOf(
        FileEntry("roadmap.md", EntryKind.File, "12 KB", "Dec 09", 20261209, 12),
        FileEntry("spec-draft.pdf", EntryKind.File, "1.2 MB", "Dec 06", 20261206, 1229),
    )
    "Internal storage/Documents/Receipts" -> emptyList()
    "Internal storage/Documents/Travel" -> listOf(
        FileEntry("itinerary.pdf", EntryKind.File, "640 KB", "Nov 20", 20261120, 640),
        FileEntry("boarding-pass.pdf", EntryKind.File, "180 KB", "Nov 25", 20261125, 180),
    )
    else -> emptyList()
}

data class FileBrowserState(
    val segments: List<String> = listOf("Internal storage", "Documents"),
    val entries: List<FileEntry> = DocumentEntries,
    val selected: Set<String> = emptySet(),
    val sortMode: SortMode = SortMode.Name,
    val storageSummary: String = "42.6 GB used of 128 GB",
) {
    val pathLabel: String get() = "/" + segments.joinToString("/")

    fun canGoUp(): Boolean = segments.size > 1

    fun sortedEntries(): List<FileEntry> = when (sortMode) {
        SortMode.Name -> entries.sortedBy { it.name.lowercase() }
        SortMode.DateModified -> entries.sortedByDescending { it.dateKey }
        SortMode.Size -> entries.sortedWith(
            compareBy<FileEntry> { if (it.kind == EntryKind.Folder) 0 else 1 }
                .thenByDescending { it.sizeKb },
        )
    }

    fun toggleSelection(name: String): FileBrowserState = copy(
        selected = if (name in selected) selected - name else selected + name,
    )

    fun clearSelection(): FileBrowserState = copy(selected = emptySet())

    fun open(entry: FileEntry): FileBrowserState? {
        if (entry.kind != EntryKind.Folder) return null
        val nextSegments = segments + entry.name
        return copy(
            segments = nextSegments,
            entries = contentsForPath(nextSegments),
            selected = emptySet(),
            sortMode = SortMode.Name,
        )
    }

    fun goUp(): FileBrowserState {
        if (!canGoUp()) return this
        val nextSegments = segments.dropLast(1)
        return copy(
            segments = nextSegments,
            entries = contentsForPath(nextSegments),
            selected = emptySet(),
            sortMode = SortMode.Name,
        )
    }

    fun changeSort(mode: SortMode): FileBrowserState = copy(sortMode = mode)

    fun deleteSelected(): Pair<FileBrowserState, List<FileEntry>> {
        val removed = entries.filter { it.name in selected }
        if (removed.isEmpty()) return this to emptyList()
        return copy(entries = entries.filterNot { it.name in selected }, selected = emptySet()) to removed
    }

    fun createFolder(rawName: String): Pair<FileBrowserState, String?> {
        val name = rawName.trim()
        if (name.isEmpty()) return this to "Folder name is required"
        if (entries.any { it.name.equals(name, ignoreCase = true) }) {
            return this to "A folder with this name already exists"
        }
        val created = FileEntry(name, EntryKind.Folder, "0 items", "Dec 15", 20261215)
        return copy(entries = entries + created, selected = emptySet()) to null
    }
}

// ---------------------------------------------------------------------------
// Weather
// ---------------------------------------------------------------------------

data class HourlyForecast(
    val time: String,
    val temp: Int,
    val condition: String,
    val precipitation: String? = null,
)

data class DailyForecast(
    val day: String,
    val high: Int,
    val low: Int,
    val condition: String,
)

data class CityWeather(
    val name: String,
    val temp: Int,
    val condition: String,
    val feelsLike: Int,
    val high: Int,
    val low: Int,
    val humidity: Int,
    val wind: String,
    val precipitation: Int,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
)

val HanoiWeather = CityWeather(
    name = "Hanoi",
    temp = 24,
    condition = "Partly cloudy",
    feelsLike = 26,
    high = 28,
    low = 19,
    humidity = 68,
    wind = "12 km/h NE",
    precipitation = 10,
    hourly = listOf(
        HourlyForecast("10:00", 24, "Partly cloudy"),
        HourlyForecast("11:00", 26, "Sunny"),
        HourlyForecast("12:00", 27, "Sunny"),
        HourlyForecast("13:00", 28, "Partly cloudy"),
        HourlyForecast("14:00", 27, "Rain", "40%"),
        HourlyForecast("15:00", 25, "Rain", "60%"),
    ),
    daily = listOf(
        DailyForecast("Tue", 28, 19, "Partly cloudy"),
        DailyForecast("Wed", 26, 20, "Rain 70%"),
        DailyForecast("Thu", 27, 18, "Cloudy"),
        DailyForecast("Fri", 24, 17, "Rain 60%"),
        DailyForecast("Sat", 25, 18, "Sunny"),
    ),
)

val DaNangWeather = CityWeather(
    name = "Da Nang",
    temp = 29,
    condition = "Sunny",
    feelsLike = 31,
    high = 31,
    low = 24,
    humidity = 60,
    wind = "9 km/h E",
    precipitation = 5,
    hourly = listOf(
        HourlyForecast("10:00", 29, "Sunny"),
        HourlyForecast("11:00", 30, "Sunny"),
        HourlyForecast("12:00", 31, "Sunny"),
        HourlyForecast("13:00", 31, "Sunny"),
        HourlyForecast("14:00", 30, "Partly cloudy"),
        HourlyForecast("15:00", 29, "Partly cloudy"),
    ),
    daily = listOf(
        DailyForecast("Tue", 31, 24, "Sunny"),
        DailyForecast("Wed", 30, 24, "Sunny"),
        DailyForecast("Thu", 29, 23, "Partly cloudy"),
        DailyForecast("Fri", 28, 23, "Rain 50%"),
        DailyForecast("Sat", 30, 24, "Sunny"),
    ),
)

val TokyoWeather = CityWeather(
    name = "Tokyo",
    temp = 11,
    condition = "Clear",
    feelsLike = 9,
    high = 13,
    low = 6,
    humidity = 55,
    wind = "14 km/h NW",
    precipitation = 0,
    hourly = listOf(
        HourlyForecast("10:00", 11, "Clear"),
        HourlyForecast("11:00", 12, "Clear"),
        HourlyForecast("12:00", 13, "Sunny"),
        HourlyForecast("13:00", 13, "Sunny"),
        HourlyForecast("14:00", 12, "Partly cloudy"),
        HourlyForecast("15:00", 11, "Partly cloudy"),
    ),
    daily = listOf(
        DailyForecast("Tue", 13, 6, "Clear"),
        DailyForecast("Wed", 12, 5, "Sunny"),
        DailyForecast("Thu", 11, 4, "Cloudy"),
        DailyForecast("Fri", 10, 4, "Rain 40%"),
        DailyForecast("Sat", 12, 5, "Sunny"),
    ),
)

val LondonWeather = CityWeather(
    name = "London",
    temp = 6,
    condition = "Rain",
    feelsLike = 3,
    high = 8,
    low = 2,
    humidity = 82,
    wind = "18 km/h SW",
    precipitation = 70,
    hourly = listOf(
        HourlyForecast("10:00", 6, "Rain", "70%"),
        HourlyForecast("11:00", 6, "Rain", "65%"),
        HourlyForecast("12:00", 7, "Cloudy"),
        HourlyForecast("13:00", 8, "Cloudy"),
        HourlyForecast("14:00", 7, "Rain", "55%"),
        HourlyForecast("15:00", 6, "Rain", "60%"),
    ),
    daily = listOf(
        DailyForecast("Tue", 8, 2, "Rain 70%"),
        DailyForecast("Wed", 9, 3, "Cloudy"),
        DailyForecast("Thu", 7, 2, "Rain 60%"),
        DailyForecast("Fri", 8, 1, "Cloudy"),
        DailyForecast("Sat", 9, 3, "Partly cloudy"),
    ),
)

val SeoulWeather = CityWeather(
    name = "Seoul",
    temp = 8,
    condition = "Cloudy",
    feelsLike = 6,
    high = 10,
    low = 3,
    humidity = 65,
    wind = "10 km/h N",
    precipitation = 20,
    hourly = listOf(
        HourlyForecast("10:00", 8, "Cloudy"),
        HourlyForecast("11:00", 9, "Cloudy"),
        HourlyForecast("12:00", 10, "Partly cloudy"),
        HourlyForecast("13:00", 10, "Partly cloudy"),
        HourlyForecast("14:00", 9, "Cloudy"),
        HourlyForecast("15:00", 8, "Cloudy"),
    ),
    daily = listOf(
        DailyForecast("Tue", 10, 3, "Cloudy"),
        DailyForecast("Wed", 11, 4, "Partly cloudy"),
        DailyForecast("Thu", 9, 2, "Cloudy"),
        DailyForecast("Fri", 8, 1, "Rain 40%"),
        DailyForecast("Sat", 10, 3, "Sunny"),
    ),
)

val DefaultCities: List<CityWeather> = listOf(HanoiWeather, DaNangWeather, TokyoWeather, LondonWeather)

data class WeatherState(
    val cities: List<CityWeather> = DefaultCities,
    val selectedCity: String = "Hanoi",
    val updatedLabel: String = "2 min ago",
) {
    val current: CityWeather
        get() = cities.firstOrNull { it.name == selectedCity } ?: cities.first()

    fun selectCity(name: String): WeatherState =
        if (cities.any { it.name == name }) copy(selectedCity = name) else this

    fun refresh(): WeatherState = copy(updatedLabel = "just now")

    fun removeCity(name: String): WeatherState {
        if (cities.size <= 1) return this
        val remaining = cities.filterNot { it.name == name }
        val nextSelected = if (selectedCity == name) remaining.first().name else selectedCity
        return copy(cities = remaining, selectedCity = nextSelected)
    }

    fun addCity(city: CityWeather = SeoulWeather): WeatherState =
        if (cities.any { it.name == city.name }) this else copy(cities = cities + city)
}

// ---------------------------------------------------------------------------
// Settings
// ---------------------------------------------------------------------------

data class ProfileValidation(
    val nameError: String? = null,
    val emailError: String? = null,
) {
    val isValid: Boolean get() = nameError == null && emailError == null
}

fun validateProfile(name: String, email: String): ProfileValidation {
    val nameError = if (name.isBlank()) "Name is required" else null
    val emailError = if (email.isBlank() || !email.contains("@")) "Enter a valid email" else null
    return ProfileValidation(nameError, emailError)
}

data class SettingsState(
    val name: String = "Hong Duc",
    val email: String = "hongduc@example.com",
    val profilePreset: String = "Work",
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val accent: AccentOption = AccentOption.Plum,
    val fontSize: FontSizeOption = FontSizeOption.P100,
    val notifications: Boolean = true,
    val practiceReminders: Boolean = true,
    val weeklySummary: Boolean = false,
    val cacheMb: Int = 84,
) {
    val versionLabel: String = "1.4.2 (build 260)"

    fun cacheLabel(): String = if (cacheMb == 0) "0 MB" else "$cacheMb MB"
}

val ProfilePresets: List<String> = listOf("Work", "Personal", "Travel")
