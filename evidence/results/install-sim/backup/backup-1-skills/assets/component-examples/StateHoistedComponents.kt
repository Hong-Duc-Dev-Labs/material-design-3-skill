// Verified against material3 1.5.0 (stable) and 1.3.1.
// All state, callbacks, Modifier, and theme styling are supplied by the caller.
package com.example.examples

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Transport anchor for a music player. The caller owns playback state and position.
 * All controls are at least 48dp and the primary Play/Pause button is 72dp in the
 * lower thumb zone of the screen.
 */
@Composable
fun PlayPauseTransport(
    isPlaying: Boolean,
    positionSeconds: Float,
    durationSeconds: Float,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Slider(
            value = positionSeconds,
            onValueChange = onSeek,
            valueRange = 0f..durationSeconds,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Playback position" },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier
                    .size(56.dp)
                    .semantics { contentDescription = "Previous track" },
            ) { Text("⏮", fontSize = 22.sp) }
            Spacer(Modifier.width(12.dp))
            FloatingActionButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(72.dp)
                    .semantics {
                        contentDescription = if (isPlaying) "Pause" else "Play"
                        stateDescription = if (isPlaying) "Playing" else "Paused"
                    },
            ) { Text(if (isPlaying) "⏸" else "▶", fontSize = 28.sp) }
            Spacer(Modifier.width(12.dp))
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .size(56.dp)
                    .semantics { contentDescription = "Next track" },
            ) { Text("⏭", fontSize = 22.sp) }
        }
    }
}

/** Independent on/off preference row; Switch stays valid on every Material3 tier. */
@Composable
fun PreferenceSwitchRow(
    title: String,
    supporting: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                role = Role.Switch,
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Dense browser row with external selection state and a trailing checkbox target. */
@Composable
fun DenseFileRow(
    name: String,
    meta: String,
    isFolder: Boolean,
    selected: Boolean,
    onOpen: () -> Unit,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onOpen() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = { onToggleSelect() },
            modifier = Modifier.semantics { contentDescription = "Select $name" },
        )
        Text(
            text = if (isFolder) "▸" else "•",
            modifier = Modifier.width(28.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
