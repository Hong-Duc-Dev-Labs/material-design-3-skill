package com.md3eval.app

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Compiled against Material3 1.5.0 stable: SplitButtonLayout + SplitButtonDefaults
 * and MaterialTheme.motionScheme are stable with no opt-in. The top-level SplitButton
 * wrapper was removed before stable.
 */
object BranchInfo {
    const val TIER = "expressive_supported"
    const val FLAVOR_NAME = "expressive"
    const val SAVE_COMPONENT_SET = "split-button"
    const val SAVE_SYMBOLS = "SplitButtonLayout"
    const val SAVE_LABEL = "expressive_supported · SplitButtonLayout"
    const val MOTION_SOURCE = "MaterialTheme.motionScheme"
}

@Composable
fun PlatformTheme(
    colorScheme: ColorScheme,
    typography: Typography,
    shapes: Shapes,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = shapes,
        typography = typography,
        content = content,
    )
}

@Composable
fun <T> motionFastSpatial(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec<T>()

@Composable
fun <T> motionDefaultSpatial(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else MaterialTheme.motionScheme.defaultSpatialSpec<T>()

@Composable
fun <T> motionSlowSpatial(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else MaterialTheme.motionScheme.slowSpatialSpec<T>()

@Composable
fun <T> motionFastEffects(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec<T>()

@Composable
fun <T> motionDefaultEffects(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    if (reducedMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<T>()

/** Expressive branch: a real SplitButton with a primary action and attached menu trigger. */
@Composable
fun SaveWithOptions(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveAsCopy: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        SplitButtonLayout(
            modifier = Modifier.testTag("split_button"),
            leadingButton = {
                SplitButtonDefaults.LeadingButton(
                    onClick = onSave,
                    modifier = Modifier.testTag("save_primary"),
                ) {
                    Text("Save")
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    onClick = { onExpandedChange(true) },
                    modifier = Modifier
                        .testTag("save_menu_trigger")
                        .semantics { contentDescription = "More save options" },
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
