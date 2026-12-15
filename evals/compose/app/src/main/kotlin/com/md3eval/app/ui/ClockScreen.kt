package com.md3eval.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import com.md3eval.app.motionDefaultSpatial
import com.md3eval.app.motionFastEffects
import com.md3eval.app.state.Alarm
import com.md3eval.app.state.ClockState
import com.md3eval.app.state.TimerPresets
import com.md3eval.app.state.formatStopwatch
import com.md3eval.app.state.formatTimer

@Composable
fun ClockScreen(modifier: Modifier = Modifier) {
    var clock by remember { mutableStateOf(ClockState()) }
    var showCreate by remember { mutableStateOf(false) }
    val reduced = LocalReducedMotion.current
    val wide = LocalWideLayout.current

    if (wide) {
        Row(Modifier.fillMaxSize().padding(16.dp)) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(end = 16.dp),
            ) {
                ClockHeaderAndTimer(
                    clock = clock,
                    reduced = reduced,
                    onToggle = { clock = clock.toggleTimer() },
                    onAddMinute = { clock = clock.addMinute() },
                    onReset = { clock = clock.resetTimer() },
                    onPreset = { clock = clock.setPreset(it) },
                    onOpenCreate = { showCreate = true },
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                StopwatchAndAlarms(
                    clock = clock,
                    onToggleStopwatch = { clock = clock.toggleStopwatch() },
                    onLap = { clock = clock.addLap() },
                    onToggleAlarm = { clock = clock.toggleAlarm(it) },
                )
            }
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            ClockHeaderAndTimer(
                clock = clock,
                reduced = reduced,
                onToggle = { clock = clock.toggleTimer() },
                onAddMinute = { clock = clock.addMinute() },
                onReset = { clock = clock.resetTimer() },
                onPreset = { clock = clock.setPreset(it) },
                onOpenCreate = { showCreate = true },
            )
            Spacer(Modifier.height(16.dp))
            StopwatchAndAlarms(
                clock = clock,
                onToggleStopwatch = { clock = clock.toggleStopwatch() },
                onLap = { clock = clock.addLap() },
                onToggleAlarm = { clock = clock.toggleAlarm(it) },
            )
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("New timer") },
            text = {
                Column {
                    Text("Choose a fixed preset", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    TimerPresets.forEach { minutes ->
                        TextButton(
                            onClick = {
                                clock = clock.setPreset(minutes)
                                showCreate = false
                            },
                            modifier = Modifier.testTag("create_preset_$minutes"),
                        ) {
                            Text("$minutes min")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCreate = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun ClockHeaderAndTimer(
    clock: ClockState,
    reduced: Boolean,
    onToggle: () -> Unit,
    onAddMinute: () -> Unit,
    onReset: () -> Unit,
    onPreset: (Int) -> Unit,
    onOpenCreate: () -> Unit,
) {
    val timerCorner by animateDpAsState(
        targetValue = if (clock.timer.running) 28.dp else 16.dp,
        animationSpec = motionDefaultSpatial(reduced),
        label = "timerCorner",
    )
    val timerContainer by animateColorAsState(
        targetValue = if (clock.timer.running) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = motionFastEffects(reduced),
        label = "timerContainer",
    )
    val timerContentColor by animateColorAsState(
        targetValue = if (clock.timer.running) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = motionFastEffects(reduced),
        label = "timerContent",
    )

    Text(
        text = clock.dateLabel,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = clock.timeLabel,
        style = MaterialTheme.typography.displayLarge,
        modifier = Modifier.testTag("clock_time"),
    )
    Spacer(Modifier.height(8.dp))

    Card(
        shape = RoundedCornerShape(timerCorner),
        colors = CardDefaults.cardColors(
            containerColor = timerContainer,
            contentColor = timerContentColor,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = clock.timer.label,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (clock.timer.running) "Running" else "Paused",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .testTag("clock_timer_status")
                        .semantics {
                            contentDescription = if (clock.timer.running) "Timer running" else "Timer paused"
                        },
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = formatTimer(clock.timer.remainingSeconds),
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.testTag("clock_timer_remaining"),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onToggle,
                    modifier = Modifier.testTag("timer_primary"),
                ) {
                    Text(if (clock.timer.running) "Pause" else "Start")
                }
                OutlinedButton(
                    onClick = onAddMinute,
                    modifier = Modifier.testTag("timer_plus"),
                ) {
                    Text("+1 min")
                }
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("timer_reset"),
                ) {
                    Text("Reset")
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimerPresets.forEach { minutes ->
            OutlinedButton(
                onClick = { onPreset(minutes) },
                modifier = Modifier.testTag("preset_${minutes}_min"),
            ) {
                Text("$minutes min")
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    OutlinedButton(
        onClick = onOpenCreate,
        modifier = Modifier.testTag("clock_add_timer"),
    ) {
        Text("Add timer")
    }
}

@Composable
private fun StopwatchAndAlarms(
    clock: ClockState,
    onToggleStopwatch: () -> Unit,
    onLap: () -> Unit,
    onToggleAlarm: (String) -> Unit,
) {
    SectionHeader("Stopwatch")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatStopwatch(clock.stopwatch.elapsedCentis),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stopwatch_elapsed"),
                )
                Text(
                    text = if (clock.stopwatch.running) "Running" else "Stopped",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.testTag("stopwatch_status"),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onToggleStopwatch,
                    modifier = Modifier.testTag("stopwatch_toggle"),
                ) {
                    Text(if (clock.stopwatch.running) "Stop" else "Start")
                }
                OutlinedButton(
                    onClick = onLap,
                    modifier = Modifier.testTag("stopwatch_lap"),
                ) {
                    Text("Lap")
                }
            }
            if (clock.stopwatch.laps.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                clock.stopwatch.laps.forEachIndexed { index, lap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 32.dp)
                            .testTag("lap_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lap ${index + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatStopwatch(lap),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    SectionHeader("Alarms")
    clock.alarms.forEachIndexed { index, alarm: Alarm ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(alarm.time, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${alarm.label} · ${alarm.days}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = alarm.enabled,
                onCheckedChange = { onToggleAlarm(alarm.id) },
                modifier = Modifier
                    .testTag("alarm_switch_${alarm.id}")
                    .semantics { contentDescription = "Alarm ${alarm.label}" },
            )
        }
        if (index < clock.alarms.lastIndex) HorizontalDivider()
    }
}
