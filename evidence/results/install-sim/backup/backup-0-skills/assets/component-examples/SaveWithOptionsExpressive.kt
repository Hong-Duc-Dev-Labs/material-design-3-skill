// Verified against androidx.compose.material3:material3:1.5.0 (stable).
// Stable API: SplitButtonLayout + SplitButtonDefaults. The top-level SplitButton
// wrapper existed only in 1.5.0-alpha26 and was removed before 1.5.0 stable.
// Tier: expressive_supported (no @OptIn required in 1.5.0 stable).
package com.example.examples

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Save with options — Expressive branch (Material3 1.5.0 stable).
 *
 * State is hoisted: the caller owns [expanded] and decides where the menu actions go.
 * The leading button performs the default Save action; the trailing button opens the
 * related-options menu. Both controls keep at least a 48dp touch target.
 */
@Composable
fun SaveWithOptionsExpressive(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.LeadingButton(onClick = onSave) {
                    Text("Save")
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    onClick = { onExpandedChange(true) },
                    modifier = Modifier.semantics { contentDescription = "More save options" },
                ) {
                    Text("▾")
                }
            },
        )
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
