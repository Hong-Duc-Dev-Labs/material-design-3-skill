package com.md3eval.studio

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

/**
 * Expressive branch for Material3 1.5.0 stable: SplitButtonLayout with
 * SplitButtonDefaults.LeadingButton (Save) and SplitButtonDefaults.TrailingButton (options menu).
 * The top-level SplitButton wrapper from 1.5.0-alpha26 is intentionally not used.
 */
@Composable
fun SaveWithOptionsExpressive(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val chevronRotation = rememberChevronRotation(expanded, reducedMotion)
    Box(modifier = modifier) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.LeadingButton(onClick = onSave) {
                    Text("Save")
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    onClick = { onExpandedChange(true) },
                    modifier = Modifier.semantics {
                        contentDescription = "More save options"
                        stateDescription = if (expanded) "Expanded" else "Collapsed"
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.rotate(chevronRotation),
                    )
                }
            },
        )
        SaveOptionsMenu(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            onSaveAsCopy = onSaveAsCopy,
            onExportJson = onExportJson,
        )
    }
}

/**
 * Fallback branch for Material3 < 1.5.0 (or unsupported configs): standard Button plus a
 * separate IconButton menu affordance with the same Save / Save as copy / Export JSON actions.
 */
@Composable
fun SaveWithOptionsFallback(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val chevronRotation = rememberChevronRotation(expanded, reducedMotion)
    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onSave) {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Save")
            }
            IconButton(
                onClick = { onExpandedChange(true) },
                modifier = Modifier.semantics {
                    contentDescription = "More save options"
                    stateDescription = if (expanded) "Expanded" else "Collapsed"
                },
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(chevronRotation),
                )
            }
        }
        SaveOptionsMenu(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            onSaveAsCopy = onSaveAsCopy,
            onExportJson = onExportJson,
        )
    }
}

@Composable
fun SaveWithOptions(
    branch: SaveBranch,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    when (branch) {
        SaveBranch.Expressive -> SaveWithOptionsExpressive(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            onSave = onSave,
            onSaveAsCopy = onSaveAsCopy,
            onExportJson = onExportJson,
            reducedMotion = reducedMotion,
            modifier = modifier,
        )

        SaveBranch.Fallback -> SaveWithOptionsFallback(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            onSave = onSave,
            onSaveAsCopy = onSaveAsCopy,
            onExportJson = onExportJson,
            reducedMotion = reducedMotion,
            modifier = modifier,
        )
    }
}

@Composable
private fun rememberChevronRotation(expanded: Boolean, reducedMotion: Boolean): Float {
    val motion = MaterialTheme.motionScheme
    val spec: FiniteAnimationSpec<Float> = if (reducedMotion) snap() else motion.fastSpatialSpec()
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spec,
        label = "saveMenuChevron",
    )
    return if (reducedMotion) (if (expanded) 180f else 0f) else rotation
}

@Composable
private fun SaveOptionsMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
) {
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
