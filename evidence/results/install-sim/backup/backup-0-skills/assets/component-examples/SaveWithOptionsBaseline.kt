// Verified in Phase 4 with androidx.compose.material3:material3:1.3.1.
// Tier: baseline_only (no SplitButtonLayout / MaterialTheme.motionScheme symbols).
package com.example.examples

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Save with options — baseline fallback branch.
 *
 * Uses a standard Button for the default Save action plus a separate overflow trigger
 * with a DropdownMenu. Keep this branch only when Expressive Material3 is unavailable;
 * never collapse a supported 1.5.0 project onto this fallback.
 */
@Composable
fun SaveWithOptionsBaseline(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = onSave) {
            Text("Save")
        }
        Spacer(Modifier.width(4.dp))
        Box {
            IconButton(
                onClick = { onExpandedChange(true) },
                modifier = Modifier.semantics { contentDescription = "More save options" },
            ) {
                Text("▾")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
            ) {
                DropdownMenuItem(
                    text = { Text("Save as copy") },
                    onClick = {
                        onExpandedChange(false)
                        onSaveAsCopy()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Export JSON") },
                    onClick = {
                        onExpandedChange(false)
                        onExportJson()
                    },
                )
            }
        }
    }
}
