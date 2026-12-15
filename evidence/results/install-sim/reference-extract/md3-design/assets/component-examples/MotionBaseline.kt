// Verified in Phase 4 with androidx.compose.material3:material3:1.3.1.
// Tier: baseline_only. MaterialTheme.motionScheme does not exist; use explicit springs.
package com.example.examples

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * Explicit spring fallbacks matching M3 Expressive spatial/effects motion tokens:
 *  - fast spatial: spring(dampingRatio = 0.6f, stiffness = 800f)
 *  - default spatial: spring(dampingRatio = 0.8f, stiffness = 380f)
 *  - slow spatial: spring(dampingRatio = 0.8f, stiffness = 200f)
 *  - fast effects: spring(dampingRatio = 1.0f, stiffness = 3800f)
 *  - default effects: spring(dampingRatio = 1.0f, stiffness = 1600f)
 *  - slow effects: spring(dampingRatio = 1.0f, stiffness = 800f)
 *
 * Spatial springs may overshoot; effects spring damping stays at 1.0 so color/alpha never bounces.
 */
@Composable
fun BaselineShapeMorph(
    expanded: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val cornerSpec = if (reducedMotion) {
        snap()
    } else {
        spring<androidx.compose.ui.unit.Dp>(dampingRatio = 0.6f, stiffness = 800f)
    }
    val colorSpec = if (reducedMotion) {
        snap()
    } else {
        spring<androidx.compose.ui.graphics.Color>(dampingRatio = 1.0f, stiffness = 3800f)
    }

    val corner by animateDpAsState(
        targetValue = if (expanded) 28.dp else 12.dp,
        animationSpec = cornerSpec,
        label = "shapeMorph",
    )
    val tint by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = colorSpec,
        label = "tint",
    )

    Box(
        modifier = modifier
            .size(if (expanded) 96.dp else 72.dp)
            .clip(RoundedCornerShape(corner))
            .background(tint),
    )
}
