package com.md3eval.tempo

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class SheetMode { Timer, Alarm }

val TIMER_PRESET_MINUTES = listOf(1, 5, 10, 25)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CreateSheet(
    initialMode: SheetMode,
    editingAlarm: AlarmItem?,
    onDismiss: () -> Unit,
    onAddTimer: (label: String, minutes: Int) -> Unit,
    onSaveAlarm: (hour: Int, minute: Int, label: String, days: List<String>) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mode by remember { mutableStateOf(initialMode) }
    var label by remember { mutableStateOf(editingAlarm?.label ?: "") }
    var selectedPresetMinutes by remember { mutableIntStateOf(5) }
    val timeState = rememberTimePickerState(
        initialHour = editingAlarm?.hour ?: 7,
        initialMinute = editingAlarm?.minute ?: 0,
        is24Hour = true,
    )
    val selectedDays = remember {
        mutableStateListOf<String>().apply {
            addAll(editingAlarm?.days ?: WEEKDAYS)
        }
    }
    val titleFocus = remember { FocusRequester() }
    val title = if (editingAlarm != null) "Edit alarm" else "New timer or alarm"

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { titleFocus.requestFocus() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .semantics { paneTitle = title },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(titleFocus)
                        .focusable()
                        .padding(vertical = 4.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = if (editingAlarm != null) {
                            "Adjust the time, label, or repeat days."
                        } else {
                            "Set a countdown or schedule an alarm."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(TempoIcons.Close, contentDescription = "Close")
                }
            }

            Spacer(Modifier.height(12.dp))

            if (editingAlarm == null) {
                ButtonGroup(
                    overflowIndicator = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    toggleableItem(
                        checked = mode == SheetMode.Timer,
                        onCheckedChange = { if (it) mode = SheetMode.Timer },
                        label = "Timer",
                        icon = {
                            Icon(TempoIcons.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        weight = 1f,
                    )
                    toggleableItem(
                        checked = mode == SheetMode.Alarm,
                        onCheckedChange = { if (it) mode = SheetMode.Alarm },
                        label = "Alarm",
                        icon = {
                            Icon(TempoIcons.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        weight = 1f,
                    )
                }
                Spacer(Modifier.height(20.dp))
            }

            if (mode == SheetMode.Timer) {
                Text(
                    text = "Presets",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TIMER_PRESET_MINUTES.forEach { minutes ->
                        val selected = selectedPresetMinutes == minutes
                        FilterChip(
                            selected = selected,
                            onClick = { selectedPresetMinutes = minutes },
                            label = { Text("$minutes min") },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        TempoIcons.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                                    )
                                }
                            } else {
                                null
                            },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            } else {
                Text(
                    text = "Time",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    TimePicker(state = timeState)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Repeat",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ALL_DAYS.forEach { day ->
                        val selected = day in selectedDays
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) selectedDays.remove(day) else selectedDays.add(day)
                            },
                            label = { Text(day) },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Label") },
                placeholder = {
                    Text(if (mode == SheetMode.Timer) "e.g. Pasta" else "e.g. Wake up")
                },
                singleLine = true,
            )

            Spacer(Modifier.height(20.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (mode == SheetMode.Timer) {
                            onAddTimer(label, selectedPresetMinutes)
                        } else {
                            onSaveAlarm(timeState.hour, timeState.minute, label, selectedDays.toList())
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        if (mode == SheetMode.Timer) TempoIcons.Schedule else TempoIcons.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            editingAlarm != null -> "Save alarm"
                            mode == SheetMode.Timer -> "Add timer"
                            else -> "Add alarm"
                        },
                    )
                }
            }
        }
    }
}
