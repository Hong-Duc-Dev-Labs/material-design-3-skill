@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package com.md3eval.tempo

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String,
    val enabled: Boolean,
    val days: List<String>,
)

private const val FIXED_TIME = "09:41"
private const val FIXED_DATE = "Tuesday, 15 December 2026"
private const val INITIAL_TIMER_TOTAL = 8 * 60
private const val INITIAL_TIMER_REMAINING = 5 * 60 + 32
private const val INITIAL_STOPWATCH_CENTIS = 4237L

class TempoState {
    var activeTimerLabel by mutableStateOf("Pasta")
    var timerTotalSeconds by mutableIntStateOf(INITIAL_TIMER_TOTAL)
    var timerRemainingSeconds by mutableIntStateOf(INITIAL_TIMER_REMAINING)
    var timerRunning by mutableStateOf(true)

    var stopwatchRunning by mutableStateOf(true)
    var stopwatchCentis by mutableLongStateOf(INITIAL_STOPWATCH_CENTIS)
    val laps = mutableStateListOf<Long>().apply {
        add(1284L)
        add(2953L)
    }

    val alarms = mutableStateListOf(
        AlarmItem(
            id = 1,
            hour = 7,
            minute = 0,
            label = "Wake up",
            enabled = true,
            days = WEEKDAYS,
        ),
        AlarmItem(
            id = 2,
            hour = 8,
            minute = 30,
            label = "Weekend",
            enabled = false,
            days = WEEKEND,
        ),
    )

    var sheetOpen by mutableStateOf(false)
        private set
    var sheetMode by mutableStateOf(SheetMode.Timer)
        private set
    var editingAlarmId by mutableStateOf<Int?>(null)
        private set
    var restoreFocus by mutableStateOf<FocusRequester?>(null)
        private set

    fun toggleTimer() {
        if (timerRunning) {
            timerRunning = false
        } else {
            if (timerRemainingSeconds == 0) {
                timerRemainingSeconds = timerTotalSeconds
            }
            timerRunning = true
        }
    }

    fun addMinute() {
        timerRemainingSeconds += 60
    }

    fun resetTimer() {
        timerRunning = false
        timerRemainingSeconds = timerTotalSeconds
    }

    fun toggleStopwatch() {
        stopwatchRunning = !stopwatchRunning
    }

    fun addLap() {
        if (stopwatchCentis > 0) laps.add(stopwatchCentis)
    }

    fun toggleAlarm(id: Int, enabled: Boolean) {
        val index = alarms.indexOfFirst { it.id == id }
        if (index >= 0) alarms[index] = alarms[index].copy(enabled = enabled)
    }

    fun openSheet(mode: SheetMode, alarmId: Int?, trigger: FocusRequester) {
        sheetMode = mode
        editingAlarmId = alarmId
        restoreFocus = trigger
        sheetOpen = true
    }

    fun closeSheet() {
        sheetOpen = false
        editingAlarmId = null
    }

    fun addTimer(label: String, minutes: Int) {
        activeTimerLabel = label.trim().ifEmpty { "Timer" }
        timerTotalSeconds = minutes * 60
        timerRemainingSeconds = minutes * 60
        timerRunning = false
        closeSheet()
    }

    fun saveAlarm(hour: Int, minute: Int, label: String, days: List<String>) {
        val cleanLabel = label.trim().ifEmpty { "Alarm" }
        val existingId = editingAlarmId
        if (existingId != null) {
            val index = alarms.indexOfFirst { it.id == existingId }
            if (index >= 0) {
                alarms[index] = alarms[index].copy(
                    hour = hour,
                    minute = minute,
                    label = cleanLabel,
                    days = days,
                )
            }
        } else {
            val nextId = (alarms.maxOfOrNull { it.id } ?: 0) + 1
            alarms.add(
                AlarmItem(
                    id = nextId,
                    hour = hour,
                    minute = minute,
                    label = cleanLabel,
                    enabled = true,
                    days = days,
                ),
            )
        }
        closeSheet()
    }
}

@Composable
fun rememberTempoState(): TempoState = remember { TempoState() }

@Composable
fun TempoApp() {
    val state = rememberTempoState()
    val reducedMotion = rememberReducedMotion()
    val wide = LocalConfiguration.current.screenWidthDp >= 840
    val newFocus = remember { FocusRequester() }
    val newAlarmFocus = remember { FocusRequester() }

    LaunchedEffect(state.timerRunning) {
        if (!state.timerRunning) return@LaunchedEffect
        while (true) {
            delay(1000)
            if (state.timerRemainingSeconds > 0) {
                state.timerRemainingSeconds -= 1
            }
            if (state.timerRemainingSeconds == 0) {
                state.timerRunning = false
                break
            }
        }
    }

    LaunchedEffect(state.stopwatchRunning) {
        if (!state.stopwatchRunning) return@LaunchedEffect
        var last = SystemClock.elapsedRealtime()
        while (true) {
            delay(47)
            val now = SystemClock.elapsedRealtime()
            val deltaCentis = (now - last) / 10
            if (deltaCentis > 0) {
                state.stopwatchCentis += deltaCentis
                last += deltaCentis * 10
            }
        }
    }

    LaunchedEffect(state.sheetOpen) {
        if (!state.sheetOpen) {
            val target = state.restoreFocus
            if (target != null) {
                withFrameNanos { }
                runCatching { target.requestFocus() }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (wide) {
                WideLayout(
                    state = state,
                    reducedMotion = reducedMotion,
                    newFocus = newFocus,
                    newAlarmFocus = newAlarmFocus,
                )
            } else {
                CompactLayout(
                    state = state,
                    reducedMotion = reducedMotion,
                    newFocus = newFocus,
                    newAlarmFocus = newAlarmFocus,
                )
            }
        }
    }

    if (state.sheetOpen) {
        val editingAlarm = state.editingAlarmId?.let { id -> state.alarms.firstOrNull { it.id == id } }
        CreateSheet(
            initialMode = state.sheetMode,
            editingAlarm = editingAlarm,
            onDismiss = { state.closeSheet() },
            onAddTimer = { label, minutes -> state.addTimer(label, minutes) },
            onSaveAlarm = { hour, minute, label, days ->
                state.saveAlarm(hour, minute, label, days)
            },
        )
    }
}

@Composable
private fun CompactLayout(
    state: TempoState,
    reducedMotion: Boolean,
    newFocus: FocusRequester,
    newAlarmFocus: FocusRequester,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BrandHeader(
            newFocus = newFocus,
            onNew = { state.openSheet(SheetMode.Timer, null, newFocus) },
        )
        ClockBlock()
        ActiveTimerCard(
            label = state.activeTimerLabel,
            totalSeconds = state.timerTotalSeconds,
            remainingSeconds = state.timerRemainingSeconds,
            running = state.timerRunning,
            reducedMotion = reducedMotion,
            onToggle = { state.toggleTimer() },
            onAddMinute = { state.addMinute() },
            onReset = { state.resetTimer() },
        )
        StopwatchSection(
            running = state.stopwatchRunning,
            centis = state.stopwatchCentis,
            laps = state.laps,
            reducedMotion = reducedMotion,
            onToggle = { state.toggleStopwatch() },
            onLap = { state.addLap() },
        )
        AlarmsSection(
            alarms = state.alarms,
            newAlarmFocus = newAlarmFocus,
            onNewAlarm = { state.openSheet(SheetMode.Alarm, null, newAlarmFocus) },
            onToggleAlarm = { id, enabled -> state.toggleAlarm(id, enabled) },
            onEditAlarm = { alarm, trigger ->
                state.openSheet(SheetMode.Alarm, alarm.id, trigger)
            },
        )
    }
}

@Composable
private fun WideLayout(
    state: TempoState,
    reducedMotion: Boolean,
    newFocus: FocusRequester,
    newAlarmFocus: FocusRequester,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BrandHeader(
                    newFocus = newFocus,
                    onNew = { state.openSheet(SheetMode.Timer, null, newFocus) },
                )
                ClockBlock()
                ActiveTimerCard(
                    label = state.activeTimerLabel,
                    totalSeconds = state.timerTotalSeconds,
                    remainingSeconds = state.timerRemainingSeconds,
                    running = state.timerRunning,
                    reducedMotion = reducedMotion,
                    onToggle = { state.toggleTimer() },
                    onAddMinute = { state.addMinute() },
                    onReset = { state.resetTimer() },
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StopwatchSection(
                    running = state.stopwatchRunning,
                    centis = state.stopwatchCentis,
                    laps = state.laps,
                    reducedMotion = reducedMotion,
                    onToggle = { state.toggleStopwatch() },
                    onLap = { state.addLap() },
                )
                AlarmsSection(
                    alarms = state.alarms,
                    newAlarmFocus = newAlarmFocus,
                    onNewAlarm = { state.openSheet(SheetMode.Alarm, null, newAlarmFocus) },
                    onToggleAlarm = { id, enabled -> state.toggleAlarm(id, enabled) },
                    onEditAlarm = { alarm, trigger ->
                        state.openSheet(SheetMode.Alarm, alarm.id, trigger)
                    },
                )
            }
        }
    }
}

@Composable
private fun BrandHeader(
    newFocus: FocusRequester,
    onNew: () -> Unit,
) {
    val stacked = LocalDensity.current.fontScale >= 1.5f
    if (stacked) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BrandTitle()
            NewTimerButton(onNew, newFocus)
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandTitle(modifier = Modifier.weight(1f))
            NewTimerButton(onNew, newFocus)
        }
    }
}

@Composable
private fun BrandTitle(modifier: Modifier = Modifier) {
    Text(
        text = "Tempo",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

@Composable
private fun NewTimerButton(onNew: () -> Unit, newFocus: FocusRequester) {
    FilledTonalButton(
        onClick = onNew,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .focusRequester(newFocus)
            .focusable()
            .semantics { contentDescription = "Create new timer or alarm" },
    ) {
        Icon(TempoIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("New timer")
    }
}

@Composable
private fun ClockBlock() {
    Column {
        Text(
            text = FIXED_DATE,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = FIXED_TIME,
            style = MaterialTheme.typography.displayMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun ActiveTimerCard(
    label: String,
    totalSeconds: Int,
    remainingSeconds: Int,
    running: Boolean,
    reducedMotion: Boolean,
    onToggle: () -> Unit,
    onAddMinute: () -> Unit,
    onReset: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val finished = remainingSeconds == 0
    val statusText = when {
        finished -> "Finished"
        running -> "Running"
        else -> "Paused"
    }
    val containerTarget = if (running) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentTarget = if (running) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val effectsSpec = if (reducedMotion) snap() else motion.fastEffectsSpec<Color>()
    val containerColor by animateColorAsState(
        targetValue = containerTarget,
        animationSpec = effectsSpec,
        label = "timerContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = contentTarget,
        animationSpec = effectsSpec,
        label = "timerContent",
    )
    val progress by animateFloatAsState(
        targetValue = (totalSeconds - remainingSeconds).toFloat() / totalSeconds.coerceAtLeast(1),
        animationSpec = if (reducedMotion) snap() else motion.fastEffectsSpec<Float>(),
        label = "timerProgress",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ACTIVE TIMER",
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.2.sp,
                        color = contentColor.copy(alpha = 0.78f),
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleLarge,
                        color = contentColor,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                StatusBadge(
                    text = statusText,
                    active = running,
                    reducedMotion = reducedMotion,
                    contentColor = contentColor,
                    activeColor = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatCountdown(remainingSeconds),
                style = MaterialTheme.typography.displayMedium.tabular(),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = "of ${formatCountdown(totalSeconds)}",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.8f),
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                trackColor = contentColor.copy(alpha = 0.18f),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Icon(
                    if (running) TempoIcons.Pause else TempoIcons.Play,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(if (running) "Pause" else "Start", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onAddMinute,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(TempoIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("+1 min")
                }
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(TempoIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Reset")
                }
            }
        }
    }
}

@Composable
private fun StopwatchSection(
    running: Boolean,
    centis: Long,
    laps: List<Long>,
    reducedMotion: Boolean,
    onToggle: () -> Unit,
    onLap: () -> Unit,
) {
    val stackedHeader = LocalDensity.current.fontScale >= 1.5f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            if (stackedHeader) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Stopwatch",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    StopwatchStatusBadge(running, reducedMotion)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Stopwatch",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                    )
                    StopwatchStatusBadge(running, reducedMotion)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatStopwatch(centis),
                style = MaterialTheme.typography.headlineLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onToggle,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        if (running) TempoIcons.Stop else TempoIcons.Play,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (running) "Stop" else "Start")
                }
                OutlinedButton(
                    onClick = onLap,
                    enabled = centis > 0,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(TempoIcons.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lap")
                }
            }
            if (laps.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                laps.forEachIndexed { index, lap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lap ${index + 1}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatStopwatch(lap),
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmsSection(
    alarms: List<AlarmItem>,
    newAlarmFocus: FocusRequester,
    onNewAlarm: () -> Unit,
    onToggleAlarm: (id: Int, enabled: Boolean) -> Unit,
    onEditAlarm: (AlarmItem, FocusRequester) -> Unit,
) {
    val stackedHeader = LocalDensity.current.fontScale >= 1.5f
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (stackedHeader) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AlarmsHeading()
                NewAlarmButton(onNewAlarm, newAlarmFocus)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlarmsHeading(modifier = Modifier.weight(1f))
                NewAlarmButton(onNewAlarm, newAlarmFocus)
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column {
                alarms.forEachIndexed { index, alarm ->
                    AlarmRow(
                        alarm = alarm,
                        onToggle = { enabled -> onToggleAlarm(alarm.id, enabled) },
                        onEdit = { trigger -> onEditAlarm(alarm, trigger) },
                    )
                    if (index != alarms.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StopwatchStatusBadge(running: Boolean, reducedMotion: Boolean) {
    StatusBadge(
        text = if (running) "Running" else "Stopped",
        active = running,
        reducedMotion = reducedMotion,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        activeColor = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun AlarmsHeading(modifier: Modifier = Modifier) {
    Text(
        text = "Alarms",
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
private fun NewAlarmButton(onNewAlarm: () -> Unit, newAlarmFocus: FocusRequester) {
    FilledTonalButton(
        onClick = onNewAlarm,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .focusRequester(newAlarmFocus)
            .focusable(),
    ) {
        Icon(TempoIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("New alarm")
    }
}

@Composable
private fun AlarmRow(
    alarm: AlarmItem,
    onToggle: (Boolean) -> Unit,
    onEdit: (FocusRequester) -> Unit,
) {
    val editFocus = remember(alarm.id) { FocusRequester() }
    val timeText = formatClockTime(alarm.hour, alarm.minute)
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.titleLarge.tabular(),
                    color = if (alarm.enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (alarm.enabled) "On" else "Off",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (alarm.enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        },
        supportingContent = {
            Column {
                Text(
                    text = alarm.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatDays(alarm.days),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onEdit(editFocus) },
                    modifier = Modifier
                        .size(48.dp)
                        .focusRequester(editFocus)
                        .focusable(),
                ) {
                    Icon(
                        TempoIcons.Edit,
                        contentDescription = "Edit ${alarm.label} alarm at $timeText",
                    )
                }
                Switch(
                    checked = alarm.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.semantics {
                        contentDescription = "${alarm.label} alarm at $timeText"
                    },
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun StatusBadge(
    text: String,
    active: Boolean,
    reducedMotion: Boolean,
    contentColor: Color,
    activeColor: Color,
) {
    val dotColor = if (active) activeColor else contentColor.copy(alpha = 0.6f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (active && !reducedMotion) {
            PulsingDot(color = dotColor)
        } else {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = if (active) TempoIcons.Play else TempoIcons.Pause,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = contentColor,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun PulsingDot(color: Color) {
    val transition = rememberInfiniteTransition(label = "runningPulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}
