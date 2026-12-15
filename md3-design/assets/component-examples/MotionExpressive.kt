// Verified against androidx.compose.material3:material3:1.5.0 (stable).
// Tier: expressive_supported. Uses MaterialTheme.motionScheme (no LocalMotionScheme).
package com.example.examples

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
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
 * Motion scheme example: spatial springs animate shape/size; effects springs animate
 * color/alpha (never apply bounce to color). The theme must be created with
 * [androidx.compose.material3.MaterialExpressiveTheme] or MaterialTheme(..., motionScheme).
 *
 * @param reducedMotion true when the system animator duration scale is 0 or the user
 * requested reduced motion; all animated values then snap to their target.
 */
@Composable
fun ExpressiveShapeMorph(
    expanded: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val cornerSpec = if (reducedMotion) snap() else motion.fastSpatialSpec<androidx.compose.ui.unit.Dp>()
    val colorSpec = if (reducedMotion) snap() else motion.fastEffectsSpec<androidx.compose.ui.graphics.Color>()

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
