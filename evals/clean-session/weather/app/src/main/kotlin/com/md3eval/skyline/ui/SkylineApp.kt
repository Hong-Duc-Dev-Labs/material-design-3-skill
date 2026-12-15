package com.md3eval.skyline.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.md3eval.skyline.data.AllCityIds
import com.md3eval.skyline.data.CityCatalog
import com.md3eval.skyline.data.CityWeather
import com.md3eval.skyline.data.DailyForecast
import com.md3eval.skyline.data.DefaultSavedCityIds
import com.md3eval.skyline.data.HourlyForecast
import com.md3eval.skyline.data.RemovedCity
import com.md3eval.skyline.data.SkylineState
import com.md3eval.skyline.data.addCity
import com.md3eval.skyline.data.cancelRemove
import com.md3eval.skyline.data.confirmRemove
import com.md3eval.skyline.data.dismissRemoved
import com.md3eval.skyline.data.refresh
import com.md3eval.skyline.data.requestRemove
import com.md3eval.skyline.data.selectCity
import com.md3eval.skyline.data.undoRemove

private val SkylineStateSaver = mapSaver(
    save = { s ->
        mapOf(
            "saved" to ArrayList(s.savedCityIds),
            "selected" to s.selectedCityId,
            "updated" to s.updatedLabel,
            "pending" to (s.pendingRemovalId ?: ""),
            "removedId" to (s.removed?.id ?: ""),
            "removedIndex" to (s.removed?.index ?: -1),
            "removedWasSelected" to (s.removed?.wasSelected ?: false),
        )
    },
    restore = { m ->
        val saved = (m["saved"] as? List<*>)?.mapNotNull { it as? String }?.takeIf { it.isNotEmpty() }
            ?: DefaultSavedCityIds
        val removedId = m["removedId"] as? String
        val removed = if (!removedId.isNullOrEmpty()) {
            RemovedCity(
                id = removedId,
                index = (m["removedIndex"] as? Int) ?: 0,
                wasSelected = (m["removedWasSelected"] as? Boolean) ?: false,
            )
        } else {
            null
        }
        SkylineState(
            savedCityIds = saved,
            selectedCityId = (m["selected"] as? String)?.takeIf { it in saved } ?: saved.first(),
            updatedLabel = (m["updated"] as? String) ?: "2 min ago",
            pendingRemovalId = (m["pending"] as? String)?.takeIf { it.isNotEmpty() },
            removed = removed,
        )
    },
)

@Composable
fun SkylineApp(
    reducedMotionOverride: Boolean? = null,
    dynamicColor: Boolean = true,
) {
    SkylineTheme(dynamicColor = dynamicColor) {
        val systemReducedMotion = rememberReducedMotion()
        val reducedMotion = reducedMotionOverride ?: systemReducedMotion
        SkylineScreen(reducedMotion = reducedMotion)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkylineScreen(reducedMotion: Boolean) {
    var state by rememberSaveable(stateSaver = SkylineStateSaver) { mutableStateOf(SkylineState()) }
    var showCities by rememberSaveable { mutableStateOf(false) }
    var selectedDayLabel by rememberSaveable { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var dayFocusIndex by remember { mutableStateOf<Int?>(null) }
    val dayFocusRequesters = remember { List(5) { FocusRequester() } }
    val citiesTrigger = remember { FocusRequester() }
    var returnFocusToCities by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val motion = MaterialTheme.motionScheme

    val refreshAngle by animateFloatAsState(
        targetValue = refreshTick * 360f,
        animationSpec = if (reducedMotion) snap() else motion.defaultSpatialSpec<Float>(),
        label = "refreshRotation",
    )

    val pulse = remember { Animatable(1f) }
    val firstCityComposition = remember { mutableStateOf(true) }
    LaunchedEffect(state.selectedCityId, reducedMotion) {
        if (firstCityComposition.value) {
            firstCityComposition.value = false
            pulse.snapTo(1f)
        } else if (reducedMotion) {
            pulse.snapTo(1f)
        } else {
            pulse.snapTo(0.96f)
            pulse.animateTo(1f, motion.defaultSpatialSpec())
        }
    }

    LaunchedEffect(showCities) {
        if (showCities) {
            returnFocusToCities = true
        } else if (returnFocusToCities) {
            returnFocusToCities = false
            runCatching { citiesTrigger.requestFocus() }
        }
    }

    LaunchedEffect(selectedDayLabel, dayFocusIndex) {
        if (selectedDayLabel == null && dayFocusIndex != null) {
            val index = dayFocusIndex ?: return@LaunchedEffect
            dayFocusIndex = null
            runCatching { dayFocusRequesters.getOrNull(index)?.requestFocus() }
        }
    }

    LaunchedEffect(state.selectedCityId) {
        selectedDayLabel = null
    }

    LaunchedEffect(state.removed) {
        val removed = state.removed ?: return@LaunchedEffect
        val removedCity = CityCatalog[removed.id] ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = "${removedCity.name} removed",
            actionLabel = "Undo",
            duration = SnackbarDuration.Long,
        )
        state = if (result == SnackbarResult.ActionPerformed) {
            state.undoRemove()
        } else {
            state.dismissRemoved()
        }
    }

    val city = state.selectedCity

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SkylineTopBar(
                citiesFocusRequester = citiesTrigger,
                onCities = { showCities = true },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val wide = maxWidth >= 840.dp
            if (wide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    CityRail(
                        state = state,
                        onSelect = { state = state.selectCity(it) },
                        onManage = { showCities = true },
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight(),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        ForecastPane(
                            city = city,
                            state = state,
                            onSelectCity = { state = state.selectCity(it) },
                            onRefresh = {
                                state = state.refresh()
                                refreshTick += 1
                            },
                            refreshAngle = refreshAngle,
                            reducedMotion = reducedMotion,
                            onOpenDay = { selectedDayLabel = it },
                            dayFocusRequesters = dayFocusRequesters,
                            pulseScale = pulse.value,
                            showCityChips = false,
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth()
                                .fillMaxHeight(),
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    ForecastPane(
                        city = city,
                        state = state,
                        onSelectCity = { state = state.selectCity(it) },
                        onRefresh = {
                            state = state.refresh()
                            refreshTick += 1
                        },
                        refreshAngle = refreshAngle,
                        reducedMotion = reducedMotion,
                        onOpenDay = { selectedDayLabel = it },
                        dayFocusRequesters = dayFocusRequesters,
                        pulseScale = pulse.value,
                        showCityChips = true,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }

    if (showCities) {
        CitiesSheet(
            state = state,
            onSelect = { id ->
                state = state.selectCity(id)
                showCities = false
            },
            onAdd = { id -> state = state.addCity(id) },
            onRequestRemove = { id -> state = state.requestRemove(id) },
            onDismiss = { showCities = false },
        )
    }

    val pendingCity = state.pendingRemovalId?.let { CityCatalog[it] }
    if (pendingCity != null) {
        AlertDialog(
            onDismissRequest = { state = state.cancelRemove() },
            icon = {
                SkyGlyph(
                    kind = SkyGlyphKind.TRASH,
                    size = 24.dp,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            },
            title = { Text("Remove ${pendingCity.name}?") },
            text = {
                Text("${pendingCity.name} will be removed from your saved cities. You can undo this right after.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        state = state.confirmRemove()
                        showCities = false
                    },
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { state = state.cancelRemove() }) { Text("Cancel") }
            },
        )
    }

    val selectedDay = selectedDayLabel?.let { label -> city.daily.firstOrNull { it.day == label } }
    if (selectedDay != null) {
        DayDetailDialog(
            day = selectedDay,
            onClose = {
                val index = city.daily.indexOf(selectedDay)
                dayFocusIndex = if (index >= 0) index else null
                selectedDayLabel = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkylineTopBar(
    citiesFocusRequester: FocusRequester,
    onCities: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                text = "Skyline",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
            )
        },
        actions = {
            TextButton(
                onClick = onCities,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .focusRequester(citiesFocusRequester)
                    .focusable(),
            ) {
                SkyGlyph(
                    kind = SkyGlyphKind.CITIES,
                    size = 18.dp,
                    tint = LocalContentColor.current,
                )
                Spacer(Modifier.width(6.dp))
                Text("Cities")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

@Composable
private fun CityRail(
    state: SkylineState,
    onSelect: (String) -> Unit,
    onManage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Saved cities",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            state.savedCityIds.forEach { id ->
                val city = CityCatalog.getValue(id)
                val selected = id == state.selectedCityId
                Surface(
                    onClick = { onSelect(id) },
                    shape = MaterialTheme.shapes.large,
                    color = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WeatherGlyph(
                            kind = city.kind,
                            size = 32.dp,
                            tint = LocalContentColor.current,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(city.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${city.tempC}° · ${city.condition}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        if (selected) {
                            SkyGlyph(
                                kind = SkyGlyphKind.CHECK,
                                size = 20.dp,
                                tint = LocalContentColor.current,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            FilledTonalButton(
                onClick = onManage,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                SkyGlyph(
                    kind = SkyGlyphKind.CITIES,
                    size = 18.dp,
                    tint = LocalContentColor.current,
                )
                Spacer(Modifier.width(8.dp))
                Text("Manage cities")
            }
            Text(
                text = "Tap a saved city to switch its forecast. Manage cities to add or remove places.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ForecastPane(
    city: CityWeather,
    state: SkylineState,
    onSelectCity: (String) -> Unit,
    onRefresh: () -> Unit,
    refreshAngle: Float,
    reducedMotion: Boolean,
    onOpenDay: (String) -> Unit,
    dayFocusRequesters: List<FocusRequester>,
    pulseScale: Float,
    showCityChips: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showCityChips) {
            SavedCityChips(
                savedIds = state.savedCityIds,
                selectedId = state.selectedCityId,
                onSelect = onSelectCity,
            )
        }
        Crossfade(
            targetState = city,
            animationSpec = if (reducedMotion) {
                snap<Float>()
            } else {
                MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            },
            label = "cityForecast",
        ) { current ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CurrentHero(
                    city = current,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                            transformOrigin = TransformOrigin(0.5f, 0.25f)
                        },
                )
                UpdatedRow(
                    updatedLabel = state.updatedLabel,
                    refreshAngle = refreshAngle,
                    onRefresh = onRefresh,
                )
                HourlySection(current)
                DailySection(
                    city = current,
                    onOpenDay = onOpenDay,
                    focusRequesters = dayFocusRequesters,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SavedCityChips(
    savedIds: List<String>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Saved cities",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(savedIds, key = { it }) { id ->
                val city = CityCatalog.getValue(id)
                val selected = id == selectedId
                FilterChip(
                    selected = selected,
                    onClick = { onSelect(id) },
                    label = { Text(city.name) },
                    leadingIcon = if (selected) {
                        {
                            SkyGlyph(
                                kind = SkyGlyphKind.CHECK,
                                size = 16.dp,
                                tint = LocalContentColor.current,
                            )
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.semantics {
                        stateDescription = if (selected) "Selected city" else "Not selected"
                    },
                )
            }
        }
    }
}

@Composable
private fun CurrentHero(
    city: CityWeather,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkyGlyph(
                    kind = SkyGlyphKind.LOCATION,
                    size = 18.dp,
                    tint = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Selected",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(
                text = "${city.tempC}°C",
                style = MaterialTheme.typography.displayMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherGlyph(
                    kind = city.kind,
                    size = 48.dp,
                    tint = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = city.condition,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = "Feels like ${city.feelsLikeC}°",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "High ${city.highC}° / Low ${city.lowC}°",
                style = MaterialTheme.typography.bodyLarge,
            )
            MetricTiles(city)
        }
    }
}

@Composable
private fun MetricTiles(city: CityWeather) {
    val metrics = listOf(
        "Humidity" to "${city.humidityPercent}%",
        "Wind" to city.wind,
        "Precipitation" to "${city.precipitationPercent}%",
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        val stacked = fontScale >= 1.4f || maxWidth < 300.dp
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.forEach { (label, value) ->
                    MetricTile(
                        label = label,
                        value = value,
                        rowStyle = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                metrics.forEach { (label, value) ->
                    MetricTile(
                        label = label,
                        value = value,
                        rowStyle = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    rowStyle: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        if (rowStyle) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun UpdatedRow(
    updatedLabel: String,
    refreshAngle: Float,
    onRefresh: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Updated $updatedLabel",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onRefresh,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            SkyGlyph(
                kind = SkyGlyphKind.REFRESH,
                size = 18.dp,
                tint = LocalContentColor.current,
                modifier = Modifier.graphicsLayer { rotationZ = refreshAngle },
            )
            Spacer(Modifier.width(8.dp))
            Text("Refresh")
        }
    }
}

@Composable
private fun HourlySection(city: CityWeather) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Hourly forecast",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(city.hourly, key = { it.time }) { hour ->
                HourCard(hour)
            }
        }
    }
}

@Composable
private fun HourCard(hour: HourlyForecast) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 96.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = hour.time,
                style = MaterialTheme.typography.labelLarge,
            )
            WeatherGlyph(
                kind = hour.kind,
                size = 36.dp,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${hour.tempC}°",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = hour.condition,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DailySection(
    city: CityWeather,
    onOpenDay: (String) -> Unit,
    focusRequesters: List<FocusRequester>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Daily forecast",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            city.daily.forEachIndexed { index, day ->
                DailyRow(
                    day = day,
                    onOpenDay = onOpenDay,
                    focusRequester = focusRequesters[index],
                )
            }
        }
    }
}

@Composable
private fun DailyRow(
    day: DailyForecast,
    onOpenDay: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    val fontScale = LocalDensity.current.fontScale
    val stacked = fontScale >= 1.4f
    Surface(
        onClick = { onOpenDay(day.day) },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .focusRequester(focusRequester)
            .focusable(),
    ) {
        if (stacked) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = day.day,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    WeatherGlyph(
                        kind = day.kind,
                        size = 26.dp,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${day.highC}° / ${day.lowC}°",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = day.condition,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = day.day,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.widthIn(min = 40.dp),
                )
                Spacer(Modifier.width(8.dp))
                WeatherGlyph(
                    kind = day.kind,
                    size = 26.dp,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = day.condition,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${day.highC}° / ${day.lowC}°",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun DayDetailDialog(
    day: DailyForecast,
    onClose: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        icon = {
            WeatherGlyph(
                kind = day.kind,
                size = 40.dp,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text("${day.day} forecast") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = day.condition,
                    style = MaterialTheme.typography.titleMedium,
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "High",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${day.highC}°",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Low",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${day.lowC}°",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Text(
                    text = "${day.fullDay} outlook",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Close") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CitiesSheet(
    state: SkylineState,
    onSelect: (String) -> Unit,
    onAdd: (String) -> Unit,
    onRequestRemove: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var justAddedId by remember { mutableStateOf<String?>(null) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = 640.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Saved cities",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                Text(
                    text = "${state.savedCityIds.size} saved",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Select a city to see its forecast, add a new place, or remove one.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            justAddedId?.let { addedId ->
                val addedCity = CityCatalog[addedId]
                if (addedCity != null && addedId in state.savedCityIds) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SkyGlyph(
                                kind = SkyGlyphKind.CHECK,
                                size = 18.dp,
                                tint = LocalContentColor.current,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${addedCity.name} added to your saved cities.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
            state.savedCityIds.forEach { id ->
                val city = CityCatalog.getValue(id)
                val selected = id == state.selectedCityId
                Surface(
                    onClick = { onSelect(id) },
                    shape = MaterialTheme.shapes.large,
                    color = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WeatherGlyph(
                            kind = city.kind,
                            size = 32.dp,
                            tint = LocalContentColor.current,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp),
                        ) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${city.tempC}° · ${city.condition}" +
                                    if (selected) " · Selected" else "",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        if (selected) {
                            SkyGlyph(
                                kind = SkyGlyphKind.CHECK,
                                size = 18.dp,
                                tint = LocalContentColor.current,
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        if (state.savedCityIds.size > 1) {
                            IconButton(
                                onClick = { onRequestRemove(id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Remove ${city.name}" },
                            ) {
                                SkyGlyph(
                                    kind = SkyGlyphKind.TRASH,
                                    size = 20.dp,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            if (state.addableCityIds.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Add a city",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                state.addableCityIds.forEach { id ->
                    val city = CityCatalog.getValue(id)
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (LocalDensity.current.fontScale >= 1.4f) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    WeatherGlyph(
                                        kind = city.kind,
                                        size = 32.dp,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(city.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${city.tempC}° · ${city.condition}",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        onAdd(id)
                                        justAddedId = id
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                ) {
                                    SkyGlyph(
                                        kind = SkyGlyphKind.PLUS,
                                        size = 16.dp,
                                        tint = LocalContentColor.current,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add ${city.name}")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .heightIn(min = 56.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                WeatherGlyph(
                                    kind = city.kind,
                                    size = 32.dp,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(city.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${city.tempC}° · ${city.condition}",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                FilledTonalButton(
                                    onClick = {
                                        onAdd(id)
                                        justAddedId = id
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    SkyGlyph(
                                        kind = SkyGlyphKind.PLUS,
                                        size = 16.dp,
                                        tint = LocalContentColor.current,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add ${city.name}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
