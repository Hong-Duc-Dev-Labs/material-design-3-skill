package com.md3eval.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.md3eval.app.motionDefaultEffects
import com.md3eval.app.state.CityWeather
import com.md3eval.app.state.DailyForecast
import com.md3eval.app.state.HourlyForecast
import com.md3eval.app.state.SeoulWeather
import com.md3eval.app.state.WeatherState

fun conditionGlyph(condition: String): String = when {
    condition.contains("Rain", ignoreCase = true) -> "🌧"
    condition.contains("Partly", ignoreCase = true) -> "⛅"
    condition.contains("Cloudy", ignoreCase = true) -> "☁"
    condition.contains("Sunny", ignoreCase = true) -> "☀"
    condition.contains("Clear", ignoreCase = true) -> "☀"
    else -> "◌"
}

@Composable
fun WeatherScreen(snackbar: SnackbarController, modifier: Modifier = Modifier) {
    var weather by remember { mutableStateOf(WeatherState()) }
    var showCities by remember { mutableStateOf(false) }
    var removeCandidate by remember { mutableStateOf<String?>(null) }
    var dayDetail by remember { mutableStateOf<DailyForecast?>(null) }
    val reduced = LocalReducedMotion.current
    val wide = LocalWideLayout.current

    if (wide) {
        Row(Modifier.fillMaxSize().padding(16.dp)) {
            Column(
                Modifier
                    .width(280.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(end = 16.dp),
            ) {
                Text("Saved cities", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                weather.cities.forEach { city ->
                    CityRow(
                        city = city,
                        selected = city.name == weather.selectedCity,
                        onClick = { weather = weather.selectCity(city.name) },
                        onRemove = { removeCandidate = city.name },
                        showRemove = weather.cities.size > 1,
                    )
                }
                if (weather.cities.none { it.name == SeoulWeather.name }) {
                    OutlinedButton(
                        onClick = {
                            weather = weather.addCity()
                            snackbar.show("Added Seoul")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("weather_add_city"),
                    ) {
                        Text("Add Seoul — 8° — Cloudy")
                    }
                }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 8.dp),
                ) {
                    WeatherForecastContent(
                        weather = weather,
                        reduced = reduced,
                        showCitiesButton = false,
                        onOpenCities = { showCities = true },
                        onRefresh = { weather = weather.refresh() },
                        onDayClick = { dayDetail = it },
                    )
                }
            }
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            WeatherForecastContent(
                weather = weather,
                reduced = reduced,
                showCitiesButton = true,
                onOpenCities = { showCities = true },
                onRefresh = { weather = weather.refresh() },
                onDayClick = { dayDetail = it },
            )
        }
    }

    val candidate = removeCandidate
    if (candidate != null) {
        AlertDialog(
            onDismissRequest = { removeCandidate = null },
            title = { Text("Remove city?") },
            text = { Text("Remove $candidate from saved cities?") },
            confirmButton = {
                Button(
                    onClick = {
                        val previous = weather
                        weather = weather.removeCity(candidate)
                        removeCandidate = null
                        showCities = false
                        snackbar.show("Removed $candidate", actionLabel = "Undo") {
                            weather = previous
                        }
                    },
                    modifier = Modifier.testTag("confirm_remove_city"),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { removeCandidate = null }) { Text("Cancel") }
            },
        )
    } else if (showCities) {
        AlertDialog(
            onDismissRequest = { showCities = false },
            title = { Text("Cities") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    weather.cities.forEach { city ->
                        CityRow(
                            city = city,
                            selected = city.name == weather.selectedCity,
                            onClick = {
                                weather = weather.selectCity(city.name)
                                showCities = false
                            },
                            onRemove = { removeCandidate = city.name },
                            showRemove = weather.cities.size > 1,
                        )
                    }
                    if (weather.cities.none { it.name == SeoulWeather.name }) {
                        TextButton(
                            onClick = {
                                weather = weather.addCity()
                                snackbar.show("Added Seoul")
                            },
                            modifier = Modifier.testTag("weather_add_city"),
                        ) {
                            Text("Add Seoul — 8° — Cloudy")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCities = false }) { Text("Close") }
            },
        )
    }

    val selectedDay = dayDetail
    if (selectedDay != null) {
        AlertDialog(
            onDismissRequest = { dayDetail = null },
            title = { Text(selectedDay.day) },
            text = {
                Text("${conditionGlyph(selectedDay.condition)} ${selectedDay.condition} · High ${selectedDay.high}° / Low ${selectedDay.low}°")
            },
            confirmButton = {
                TextButton(onClick = { dayDetail = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun CityRow(
    city: CityWeather,
    selected: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    showRemove: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onClick() }
            .testTag("city_row_${city.name}")
            .semantics { contentDescription = "Select city ${city.name}" }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            Text(city.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${city.temp}° — ${city.condition}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showRemove) {
            TextButton(
                onClick = onRemove,
                modifier = Modifier
                    .testTag("city_remove_${city.name}")
                    .semantics { contentDescription = "Remove ${city.name}" },
            ) {
                Text("Remove")
            }
        }
    }
}

@Composable
private fun WeatherForecastContent(
    weather: WeatherState,
    reduced: Boolean,
    showCitiesButton: Boolean,
    onOpenCities: () -> Unit,
    onRefresh: () -> Unit,
    onDayClick: (DailyForecast) -> Unit,
) {
    Text(
        text = "Skyline",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(bottom = 6.dp),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showCitiesButton) {
            OutlinedButton(
                onClick = onOpenCities,
                modifier = Modifier.testTag("weather_city_button"),
            ) {
                Text("Cities: ${weather.current.name}")
            }
        }
        OutlinedButton(
            onClick = onRefresh,
            modifier = Modifier.testTag("weather_refresh"),
        ) {
            Text("Refresh")
        }
        Text(
            text = "Updated ${weather.updatedLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("weather_updated"),
        )
    }
    Spacer(Modifier.height(10.dp))

    val fadeSpec = motionDefaultEffects<Float>(reduced)
    AnimatedContent(
        targetState = weather.current,
        transitionSpec = {
            fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec)
        },
        label = "cityChange",
    ) { city: CityWeather ->
        WeatherHero(city)
    }

    SectionHeader("Hourly")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("weather_hourly"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        weather.current.hourly.forEach { hour ->
            HourlyItem(hour)
        }
    }

    SectionHeader("Daily")
    weather.current.daily.forEach { day ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable { onDayClick(day) }
                .testTag("day_row_${day.day}")
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = day.day,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${conditionGlyph(day.condition)} ${day.condition}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1.6f),
            )
            Text(
                text = "${day.high}°/${day.low}°",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        HorizontalDivider()
    }
}

@Composable
private fun WeatherHero(city: CityWeather) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(city.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${city.temp}°C",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.testTag("weather_temp"),
            )
            Text(
                text = "${conditionGlyph(city.condition)} ${city.condition}",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag("weather_condition"),
            )
            Text(
                text = "H ${city.high}° / L ${city.low}°",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(10.dp))
            MetricRow("Feels like", "${city.feelsLike}°")
            MetricRow("Humidity", "${city.humidity}%")
            MetricRow("Wind", city.wind)
            MetricRow("Precipitation", "${city.precipitation}%")
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    val content = LocalContentColor.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = content.copy(alpha = 0.8f),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = content,
        )
    }
}

@Composable
private fun HourlyItem(hour: HourlyForecast) {
    Card(
        modifier = Modifier.widthIn(min = 96.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(hour.time, style = MaterialTheme.typography.labelMedium)
            Text(
                text = conditionGlyph(hour.condition),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 2.dp),
            )
            Text("${hour.temp}°", style = MaterialTheme.typography.titleMedium)
            Text(
                text = hour.condition,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (hour.precipitation != null) {
                Text(
                    text = "Rain ${hour.precipitation}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
