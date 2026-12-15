package com.md3eval.app

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Compiled against Material3 1.3.1: no SplitButton, no MaterialTheme.motionScheme.
 */
object BranchInfo {
    const val TIER = "baseline_only"
    const val FLAVOR_NAME = "baseline"
    const val SAVE_COMPONENT_SET = "buttons+menus"
    const val SAVE_SYMBOLS = "Button+DropdownMenu"
    const val SAVE_LABEL = "baseline_only · Button + DropdownMenu"
    const val MOTION_SOURCE = "explicit spring(dampingRatio, stiffness)"
}

@Composable
fun PlatformTheme(
    colorScheme: ColorScheme,
    typography: Typography,
    shapes: Shapes,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = shapes,
        typography = typography,
        content = content,
    )
}

@Composable
fun <T> motionFastSpatial(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else spring<T>(dampingRatio = 0.6f, stiffness = 800f)

@Composable
fun <T> motionDefaultSpatial(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else spring<T>(dampingRatio = 0.8f, stiffness = 380f)

@Composable
fun <T> motionSlowSpatial(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else spring<T>(dampingRatio = 0.8f, stiffness = 200f)

@Composable
fun <T> motionFastEffects(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else spring<T>(dampingRatio = 1.0f, stiffness = 3800f)

@Composable
fun <T> motionDefaultEffects(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else spring<T>(dampingRatio = 1.0f, stiffness = 1600f)

/** Baseline branch: standard Button + overflow trigger + DropdownMenu. */
@Composable
fun SaveWithOptions(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = onSave,
            modifier = Modifier.testTag("save_primary"),
        ) {
            Text("Save")
        }
        Spacer(Modifier.width(4.dp))
        Box {
            IconButton(
                onClick = { onExpandedChange(true) },
                modifier = Modifier
                    .testTag("save_menu_trigger")
                    .semantics { contentDescription = "More save options" },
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
