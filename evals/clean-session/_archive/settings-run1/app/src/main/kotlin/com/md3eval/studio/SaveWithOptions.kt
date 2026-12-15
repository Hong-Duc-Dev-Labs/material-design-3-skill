package com.md3eval.studio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SplitButton
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Save with options — Expressive branch for material3 1.5.0-alpha26 (verified artifact).
 * The top-level SplitButton is present in this AAR; the published 1.5.0 stable AAR only
 * exposes SplitButtonLayout. Leading button runs Save; trailing button opens the menu.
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
        SplitButton(
            leadingButton = {
                SplitButtonDefaults.LeadingButton(onClick = onSave) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text("Save")
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    onClick = { onExpandedChange(true) },
                    modifier = Modifier.semantics { contentDescription = "More save options" },
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                    )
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

/**
 * Save with options — baseline fallback (material3 < 1.5.0 or artifacts without SplitButton).
 * Kept as a complete, independently testable branch; the pinned 1.5.0-alpha26 artifact uses
 * [SaveWithOptionsExpressive].
 */
@Composable
fun SaveWithOptionsFallback(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = onSave) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text("Save")
        }
        Spacer(Modifier.width(4.dp))
        Box {
            IconButton(
                onClick = { onExpandedChange(true) },
                modifier = Modifier.semantics { contentDescription = "More save options" },
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                )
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
