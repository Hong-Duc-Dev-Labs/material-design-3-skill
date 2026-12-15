package com.md3eval.skyline.data

enum class WeatherKind { PARTLY_CLOUDY, SUNNY, CLEAR, RAIN, CLOUDY }

data class HourlyForecast(
    val time: String,
    val tempC: Int,
    val condition: String,
    val kind: WeatherKind,
)

data class DailyForecast(
    val day: String,
    val fullDay: String,
    val highC: Int,
    val lowC: Int,
    val condition: String,
    val kind: WeatherKind,
)

data class CityWeather(
    val id: String,
    val name: String,
    val tempC: Int,
    val condition: String,
    val kind: WeatherKind,
    val feelsLikeC: Int,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val wind: String,
    val precipitationPercent: Int,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
)

val DefaultSavedCityIds: List<String> = listOf("hanoi", "danang", "tokyo", "london")

val AllCityIds: List<String> = listOf("hanoi", "danang", "tokyo", "london", "seoul")

val CityCatalog: Map<String, CityWeather> = listOf(
    CityWeather(
        id = "hanoi",
        name = "Hanoi",
        tempC = 24,
        condition = "Partly cloudy",
        kind = WeatherKind.PARTLY_CLOUDY,
        feelsLikeC = 26,
        highC = 28,
        lowC = 19,
        humidityPercent = 68,
        wind = "12 km/h NE",
        precipitationPercent = 10,
        hourly = listOf(
            HourlyForecast("10:00", 24, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            HourlyForecast("11:00", 26, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("12:00", 27, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("13:00", 28, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            HourlyForecast("14:00", 27, "Rain 40%", WeatherKind.RAIN),
            HourlyForecast("15:00", 25, "Rain 60%", WeatherKind.RAIN),
        ),
        daily = listOf(
            DailyForecast("Tue", "Tuesday", 28, 19, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            DailyForecast("Wed", "Wednesday", 26, 20, "Rain 70%", WeatherKind.RAIN),
            DailyForecast("Thu", "Thursday", 27, 18, "Cloudy", WeatherKind.CLOUDY),
            DailyForecast("Fri", "Friday", 24, 17, "Rain 60%", WeatherKind.RAIN),
            DailyForecast("Sat", "Saturday", 25, 18, "Sunny", WeatherKind.SUNNY),
        ),
    ),
    CityWeather(
        id = "danang",
        name = "Da Nang",
        tempC = 29,
        condition = "Sunny",
        kind = WeatherKind.SUNNY,
        feelsLikeC = 32,
        highC = 31,
        lowC = 24,
        humidityPercent = 55,
        wind = "14 km/h E",
        precipitationPercent = 5,
        hourly = listOf(
            HourlyForecast("10:00", 28, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("11:00", 29, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("12:00", 30, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("13:00", 31, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("14:00", 30, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            HourlyForecast("15:00", 29, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
        ),
        daily = listOf(
            DailyForecast("Tue", "Tuesday", 32, 25, "Sunny", WeatherKind.SUNNY),
            DailyForecast("Wed", "Wednesday", 31, 25, "Sunny", WeatherKind.SUNNY),
            DailyForecast("Thu", "Thursday", 30, 24, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            DailyForecast("Fri", "Friday", 29, 24, "Rain 40%", WeatherKind.RAIN),
            DailyForecast("Sat", "Saturday", 30, 24, "Sunny", WeatherKind.SUNNY),
        ),
    ),
    CityWeather(
        id = "tokyo",
        name = "Tokyo",
        tempC = 11,
        condition = "Clear",
        kind = WeatherKind.CLEAR,
        feelsLikeC = 9,
        highC = 14,
        lowC = 6,
        humidityPercent = 48,
        wind = "9 km/h N",
        precipitationPercent = 0,
        hourly = listOf(
            HourlyForecast("10:00", 10, "Clear", WeatherKind.CLEAR),
            HourlyForecast("11:00", 11, "Clear", WeatherKind.CLEAR),
            HourlyForecast("12:00", 12, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("13:00", 13, "Sunny", WeatherKind.SUNNY),
            HourlyForecast("14:00", 12, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            HourlyForecast("15:00", 10, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
        ),
        daily = listOf(
            DailyForecast("Tue", "Tuesday", 14, 6, "Clear", WeatherKind.CLEAR),
            DailyForecast("Wed", "Wednesday", 13, 7, "Sunny", WeatherKind.SUNNY),
            DailyForecast("Thu", "Thursday", 12, 6, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            DailyForecast("Fri", "Friday", 10, 5, "Cloudy", WeatherKind.CLOUDY),
            DailyForecast("Sat", "Saturday", 11, 6, "Clear", WeatherKind.CLEAR),
        ),
    ),
    CityWeather(
        id = "london",
        name = "London",
        tempC = 6,
        condition = "Rain",
        kind = WeatherKind.RAIN,
        feelsLikeC = 4,
        highC = 8,
        lowC = 3,
        humidityPercent = 82,
        wind = "18 km/h W",
        precipitationPercent = 80,
        hourly = listOf(
            HourlyForecast("10:00", 6, "Rain 70%", WeatherKind.RAIN),
            HourlyForecast("11:00", 6, "Rain 80%", WeatherKind.RAIN),
            HourlyForecast("12:00", 7, "Rain 60%", WeatherKind.RAIN),
            HourlyForecast("13:00", 8, "Cloudy", WeatherKind.CLOUDY),
            HourlyForecast("14:00", 8, "Cloudy", WeatherKind.CLOUDY),
            HourlyForecast("15:00", 7, "Rain 50%", WeatherKind.RAIN),
        ),
        daily = listOf(
            DailyForecast("Tue", "Tuesday", 8, 3, "Rain 80%", WeatherKind.RAIN),
            DailyForecast("Wed", "Wednesday", 9, 4, "Cloudy", WeatherKind.CLOUDY),
            DailyForecast("Thu", "Thursday", 8, 3, "Rain 60%", WeatherKind.RAIN),
            DailyForecast("Fri", "Friday", 7, 2, "Cloudy", WeatherKind.CLOUDY),
            DailyForecast("Sat", "Saturday", 9, 4, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
        ),
    ),
    CityWeather(
        id = "seoul",
        name = "Seoul",
        tempC = 8,
        condition = "Cloudy",
        kind = WeatherKind.CLOUDY,
        feelsLikeC = 6,
        highC = 11,
        lowC = 4,
        humidityPercent = 72,
        wind = "10 km/h NW",
        precipitationPercent = 20,
        hourly = listOf(
            HourlyForecast("10:00", 7, "Cloudy", WeatherKind.CLOUDY),
            HourlyForecast("11:00", 8, "Cloudy", WeatherKind.CLOUDY),
            HourlyForecast("12:00", 9, "Cloudy", WeatherKind.CLOUDY),
            HourlyForecast("13:00", 10, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            HourlyForecast("14:00", 9, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            HourlyForecast("15:00", 8, "Cloudy", WeatherKind.CLOUDY),
        ),
        daily = listOf(
            DailyForecast("Tue", "Tuesday", 11, 4, "Cloudy", WeatherKind.CLOUDY),
            DailyForecast("Wed", "Wednesday", 12, 5, "Partly cloudy", WeatherKind.PARTLY_CLOUDY),
            DailyForecast("Thu", "Thursday", 10, 3, "Rain 40%", WeatherKind.RAIN),
            DailyForecast("Fri", "Friday", 9, 2, "Cloudy", WeatherKind.CLOUDY),
            DailyForecast("Sat", "Saturday", 11, 4, "Sunny", WeatherKind.SUNNY),
        ),
    ),
).associateBy { it.id }

data class RemovedCity(val id: String, val index: Int, val wasSelected: Boolean)

data class SkylineState(
    val savedCityIds: List<String> = DefaultSavedCityIds,
    val selectedCityId: String = "hanoi",
    val updatedLabel: String = "2 min ago",
    val pendingRemovalId: String? = null,
    val removed: RemovedCity? = null,
) {
    val selectedCity: CityWeather get() = CityCatalog.getValue(selectedCityId)
    val addableCityIds: List<String> get() = AllCityIds.filterNot { it in savedCityIds }
}

fun SkylineState.selectCity(id: String): SkylineState =
    if (id in savedCityIds) copy(selectedCityId = id) else this

fun SkylineState.addCity(id: String): SkylineState =
    if (id in CityCatalog && id !in savedCityIds) copy(savedCityIds = savedCityIds + id) else this

fun SkylineState.requestRemove(id: String): SkylineState =
    if (id in savedCityIds && savedCityIds.size > 1) copy(pendingRemovalId = id) else this

fun SkylineState.cancelRemove(): SkylineState = copy(pendingRemovalId = null)

fun SkylineState.confirmRemove(): SkylineState {
    val id = pendingRemovalId ?: return this
    val index = savedCityIds.indexOf(id)
    if (index < 0 || savedCityIds.size <= 1) return copy(pendingRemovalId = null)
    val remaining = savedCityIds - id
    val wasSelected = selectedCityId == id
    val nextSelected = if (wasSelected) remaining[index.coerceAtMost(remaining.lastIndex)] else selectedCityId
    return copy(
        savedCityIds = remaining,
        selectedCityId = nextSelected,
        pendingRemovalId = null,
        removed = RemovedCity(id, index, wasSelected),
    )
}

fun SkylineState.undoRemove(): SkylineState {
    val removedCity = removed ?: return this
    if (removedCity.id in savedCityIds) return copy(removed = null)
    val restored = savedCityIds.toMutableList().apply {
        add(removedCity.index.coerceIn(0, size), removedCity.id)
    }
    return copy(
        savedCityIds = restored,
        selectedCityId = if (removedCity.wasSelected) removedCity.id else selectedCityId,
        removed = null,
    )
}

fun SkylineState.dismissRemoved(): SkylineState = copy(removed = null)

fun SkylineState.refresh(): SkylineState = copy(updatedLabel = "just now")
