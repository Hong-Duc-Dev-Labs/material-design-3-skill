package com.md3eval.glow

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Hand-built 24dp Material-style vector glyphs to keep the preview dependency-free. */
object GlowIcons {
    val Play = icon("Play") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close()
        }
    }
    val Pause = icon("Pause") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 19f); lineTo(10f, 19f); lineTo(10f, 5f); lineTo(6f, 5f); close()
            moveTo(14f, 5f); lineTo(14f, 19f); lineTo(18f, 19f); lineTo(18f, 5f); close()
        }
    }
    val SkipNext = icon("SkipNext") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 18f); lineTo(14.5f, 12f); lineTo(6f, 6f); close()
            moveTo(16f, 6f); lineTo(18f, 6f); lineTo(18f, 18f); lineTo(16f, 18f); close()
        }
    }
    val SkipPrevious = icon("SkipPrevious") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 6f); lineTo(8f, 6f); lineTo(8f, 18f); lineTo(6f, 18f); close()
            moveTo(9.5f, 12f); lineTo(18f, 18f); lineTo(18f, 6f); close()
        }
    }
    val Favorite = icon("Favorite") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 21.35f); lineTo(10.55f, 20.03f)
            curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
            curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
            curveToRelative(1.74f, 0f, 3.41f, 0.81f, 4.5f, 2.09f)
            curveToRelative(1.09f, -1.28f, 2.76f, -2.09f, 4.5f, -2.09f)
            curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
            curveToRelative(0f, 3.78f, -3.4f, 6.86f, -8.55f, 11.54f)
            close()
        }
    }
    val FavoriteBorder = icon("FavoriteBorder") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(12f, 21.35f); lineTo(10.55f, 20.03f)
            curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
            curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
            curveToRelative(1.74f, 0f, 3.41f, 0.81f, 4.5f, 2.09f)
            curveToRelative(1.09f, -1.28f, 2.76f, -2.09f, 4.5f, -2.09f)
            curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
            curveToRelative(0f, 3.78f, -3.4f, 6.86f, -8.55f, 11.54f)
            close()
            moveTo(12f, 18.4f); lineTo(13.25f, 17.3f)
            curveTo(17.3f, 13.75f, 20f, 11.2f, 20f, 8.5f)
            curveTo(20f, 6.5f, 18.5f, 5f, 16.5f, 5f)
            curveTo(14.96f, 5f, 13.46f, 5.99f, 12.93f, 7.36f)
            lineTo(11.07f, 7.36f)
            curveTo(10.54f, 5.99f, 9.04f, 5f, 7.5f, 5f)
            curveTo(5.5f, 5f, 4f, 6.5f, 4f, 8.5f)
            curveTo(4f, 11.2f, 6.7f, 13.75f, 10.75f, 17.32f)
            close()
        }
    }
    val Shuffle = icon("Shuffle") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.59f, 9.17f); lineTo(5.41f, 4f); lineTo(4f, 5.41f); lineTo(9.17f, 10.58f); close()
            moveTo(14.5f, 4f); lineTo(16.54f, 6.04f); lineTo(4f, 18.59f); lineTo(5.41f, 20f)
            lineTo(17.96f, 7.46f); lineTo(20f, 9.5f); lineTo(20f, 4f); close()
            moveTo(14.83f, 13.41f); lineTo(13.42f, 14.82f); lineTo(16.55f, 17.95f)
            lineTo(14.5f, 20f); lineTo(20f, 20f); lineTo(20f, 14.5f)
            lineTo(17.96f, 16.54f); close()
        }
    }
    val Repeat = icon("Repeat") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 7f); lineTo(17f, 7f); lineTo(17f, 10f); lineTo(21f, 6f); lineTo(17f, 2f)
            lineTo(17f, 5f); lineTo(5f, 5f); lineTo(5f, 11f); lineTo(7f, 11f); close()
            moveTo(17f, 17f); lineTo(7f, 17f); lineTo(7f, 14f); lineTo(3f, 18f); lineTo(7f, 22f)
            lineTo(7f, 19f); lineTo(19f, 19f); lineTo(19f, 13f); lineTo(17f, 13f); close()
        }
    }
    val RepeatOne = icon("RepeatOne") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 7f); lineTo(17f, 7f); lineTo(17f, 10f); lineTo(21f, 6f); lineTo(17f, 2f)
            lineTo(17f, 5f); lineTo(5f, 5f); lineTo(5f, 11f); lineTo(7f, 11f); close()
            moveTo(17f, 17f); lineTo(7f, 17f); lineTo(7f, 14f); lineTo(3f, 18f); lineTo(7f, 22f)
            lineTo(7f, 19f); lineTo(19f, 19f); lineTo(19f, 13f); lineTo(17f, 13f); close()
            moveTo(12.9f, 9f); lineTo(11.9f, 9f); lineTo(10.2f, 10.1f); lineTo(10.2f, 11.1f)
            lineTo(11.9f, 11.1f); lineTo(11.9f, 15f); lineTo(12.9f, 15f); close()
        }
    }
    val QueueMusic = icon("QueueMusic") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15f, 6f); lineTo(3f, 6f); lineTo(3f, 8f); lineTo(15f, 8f); close()
            moveTo(15f, 10f); lineTo(3f, 10f); lineTo(3f, 12f); lineTo(15f, 12f); close()
            moveTo(3f, 16f); lineTo(11f, 16f); lineTo(11f, 14f); lineTo(3f, 14f); close()
            moveTo(17f, 6f); lineTo(17f, 14.18f)
            curveToRelative(-0.31f, -0.11f, -0.65f, -0.18f, -1f, -0.18f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
            lineTo(19f, 8f); lineTo(22f, 8f); lineTo(22f, 6f); close()
        }
    }
    val Home = icon("Home") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 3f); lineTo(2f, 12f); lineTo(5f, 12f); lineTo(5f, 21f)
            lineTo(10f, 21f); lineTo(10f, 15f); lineTo(14f, 15f); lineTo(14f, 21f)
            lineTo(19f, 21f); lineTo(19f, 12f); lineTo(22f, 12f); close()
        }
    }
    val Search = icon("Search") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.5f, 14f); lineTo(14.71f, 14f); lineTo(14.43f, 13.73f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveTo(11.11f, 16f, 12.59f, 15.41f, 13.73f, 14.43f)
            lineTo(14f, 14.71f); lineTo(14f, 15.5f); lineTo(19f, 20.49f)
            lineTo(20.49f, 19f); close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
    }
    val Library = icon("Library") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 2f); lineTo(8f, 2f); lineTo(8f, 16f); lineTo(10f, 16f)
            lineTo(10f, 4f); lineTo(18f, 4f); lineTo(18f, 16f); lineTo(20f, 16f); close()
            moveTo(4f, 6f); lineTo(2f, 6f); lineTo(2f, 20f); lineTo(4f, 20f); close()
            moveTo(12f, 14f); lineTo(12f, 6f); lineTo(16f, 6f); lineTo(16f, 14f)
            curveToRelative(-0.3f, -0.1f, -0.64f, -0.16f, -1f, -0.16f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            reflectiveCurveToRelative(3f, -1.34f, 3f, -3f); close()
        }
    }
    val Person = icon("Person") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 12f)
            curveTo(14.21f, 12f, 16f, 10.21f, 16f, 8f)
            reflectiveCurveTo(14.21f, 4f, 12f, 4f)
            reflectiveCurveTo(8f, 5.79f, 8f, 8f)
            reflectiveCurveTo(9.79f, 12f, 12f, 12f)
            close()
            moveTo(12f, 14f)
            curveTo(9.33f, 14f, 4f, 15.34f, 4f, 18f)
            lineTo(4f, 20f); lineTo(20f, 20f); lineTo(20f, 18f)
            curveTo(20f, 15.34f, 14.67f, 14f, 12f, 14f)
            close()
        }
    }
    val Cast = icon("Cast") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(1f, 18f); lineTo(1f, 21f); lineTo(4f, 21f)
            curveTo(4f, 19.34f, 2.66f, 18f, 1f, 18f); close()
            moveTo(1f, 14f); lineTo(1f, 16f)
            curveTo(3.76f, 16f, 6f, 18.24f, 6f, 21f); lineTo(8f, 21f)
            curveTo(8f, 17.13f, 4.87f, 14f, 1f, 14f); close()
            moveTo(1f, 10f); lineTo(1f, 12f)
            curveTo(5.97f, 12f, 10f, 16.03f, 10f, 21f); lineTo(12f, 21f)
            curveTo(12f, 14.92f, 7.08f, 10f, 1f, 10f); close()
            moveTo(21f, 3f); lineTo(3f, 3f)
            curveTo(1.9f, 3f, 1f, 3.9f, 1f, 5f); lineTo(1f, 8f); lineTo(3f, 8f)
            lineTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 19f); lineTo(14f, 19f)
            lineTo(14f, 21f); lineTo(21f, 21f)
            curveTo(22.1f, 21f, 23f, 20.1f, 23f, 19f); lineTo(23f, 5f)
            curveTo(23f, 3.9f, 22.1f, 3f, 21f, 3f); close()
        }
    }
    val Close = icon("Close") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(18.3f, 5.71f); lineTo(16.89f, 4.3f); lineTo(11.59f, 9.59f); lineTo(6.3f, 4.3f)
            lineTo(4.89f, 5.71f); lineTo(10.18f, 11f); lineTo(4.89f, 16.3f); lineTo(6.3f, 17.71f)
            lineTo(11.59f, 12.41f); lineTo(16.89f, 17.71f); lineTo(18.3f, 16.3f)
            lineTo(13.0f, 11f); close()
        }
    }
}

private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = "Glow.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()
