package com.md3eval.pulse

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Hand-built 24dp Material-style vector glyphs so the app stays free of extra icon dependencies. */
object PulseIcons {
    val Play: ImageVector by lazy {
        icon("Play") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f); lineTo(10f, 19f); lineTo(10f, 5f); lineTo(6f, 5f); close()
                moveTo(14f, 5f); lineTo(14f, 19f); lineTo(18f, 19f); lineTo(18f, 5f); close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        icon("SkipNext") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 18f); lineTo(14.5f, 12f); lineTo(6f, 6f); close()
                moveTo(16f, 6f); lineTo(18f, 6f); lineTo(18f, 18f); lineTo(16f, 18f); close()
            }
        }
    }

    val SkipPrevious: ImageVector by lazy {
        icon("SkipPrevious") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 6f); lineTo(8f, 6f); lineTo(8f, 18f); lineTo(6f, 18f); close()
                moveTo(9.5f, 12f); lineTo(18f, 18f); lineTo(18f, 6f); close()
            }
        }
    }

    val Favorite: ImageVector by lazy {
        icon("Favorite") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 21.35f)
                lineTo(10.55f, 20.03f)
                curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
                curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
                curveToRelative(1.74f, 0f, 3.41f, 0.81f, 4.5f, 2.09f)
                curveToRelative(1.09f, -1.28f, 2.76f, -2.09f, 4.5f, -2.09f)
                curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
                curveToRelative(0f, 3.78f, -3.4f, 6.86f, -8.55f, 11.54f)
                close()
            }
        }
    }

    val FavoriteBorder: ImageVector by lazy {
        icon("FavoriteBorder") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(12f, 21.35f)
                lineTo(10.55f, 20.03f)
                curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
                curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
                curveToRelative(1.74f, 0f, 3.41f, 0.81f, 4.5f, 2.09f)
                curveToRelative(1.09f, -1.28f, 2.76f, -2.09f, 4.5f, -2.09f)
                curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
                curveToRelative(0f, 3.78f, -3.4f, 6.86f, -8.55f, 11.54f)
                close()
                moveTo(12f, 18.4f)
                lineTo(13.25f, 17.3f)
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
    }

    val Shuffle: ImageVector by lazy {
        icon("Shuffle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10.59f, 9.17f); lineTo(5.41f, 4f); lineTo(4f, 5.41f); lineTo(9.17f, 10.58f); close()
                moveTo(14.5f, 4f); lineTo(16.54f, 6.04f); lineTo(4f, 18.59f); lineTo(5.41f, 20f)
                lineTo(17.96f, 7.46f); lineTo(20f, 9.5f); lineTo(20f, 4f); close()
                moveTo(14.83f, 13.41f); lineTo(13.42f, 14.82f); lineTo(16.55f, 17.95f)
                lineTo(14.5f, 20f); lineTo(20f, 20f); lineTo(20f, 14.5f)
                lineTo(17.96f, 16.54f); close()
            }
        }
    }

    val Repeat: ImageVector by lazy {
        icon("Repeat") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 7f); lineTo(17f, 7f); lineTo(17f, 10f); lineTo(21f, 6f); lineTo(17f, 2f)
                lineTo(17f, 5f); lineTo(5f, 5f); lineTo(5f, 11f); lineTo(7f, 11f); close()
                moveTo(17f, 17f); lineTo(7f, 17f); lineTo(7f, 14f); lineTo(3f, 18f); lineTo(7f, 22f)
                lineTo(7f, 19f); lineTo(19f, 19f); lineTo(19f, 13f); lineTo(17f, 13f); close()
            }
        }
    }

    val RepeatOne: ImageVector by lazy {
        icon("RepeatOne") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 7f); lineTo(17f, 7f); lineTo(17f, 10f); lineTo(21f, 6f); lineTo(17f, 2f)
                lineTo(17f, 5f); lineTo(5f, 5f); lineTo(5f, 11f); lineTo(7f, 11f); close()
                moveTo(17f, 17f); lineTo(7f, 17f); lineTo(7f, 14f); lineTo(3f, 18f); lineTo(7f, 22f)
                lineTo(7f, 19f); lineTo(19f, 19f); lineTo(19f, 13f); lineTo(17f, 13f); close()
                moveTo(12.9f, 9f); lineTo(11.9f, 9f); lineTo(10.2f, 10.1f); lineTo(10.2f, 11.1f)
                lineTo(11.9f, 11.1f); lineTo(11.9f, 15f); lineTo(12.9f, 15f); close()
            }
        }
    }

    val QueueMusic: ImageVector by lazy {
        icon("QueueMusic") {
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
    }

    val PlaylistPlay: ImageVector by lazy {
        icon("PlaylistPlay") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 10f); lineTo(14f, 10f); lineTo(14f, 12f); lineTo(3f, 12f); close()
                moveTo(3f, 6f); lineTo(14f, 6f); lineTo(14f, 8f); lineTo(3f, 8f); close()
                moveTo(3f, 14f); lineTo(10f, 14f); lineTo(10f, 16f); lineTo(3f, 16f); close()
                moveTo(16f, 13f); lineTo(16f, 21f); lineTo(22f, 17f); close()
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        icon("ArrowBack") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 11f); lineTo(7.83f, 11f); lineTo(13.42f, 5.41f); lineTo(12f, 4f)
                lineTo(4f, 12f); lineTo(12f, 20f); lineTo(13.41f, 18.59f)
                lineTo(7.83f, 13f); lineTo(20f, 13f); close()
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        icon("MusicNote") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); lineTo(12f, 13.55f)
                curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2f, -0.55f)
                curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
                reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
                reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
                lineTo(14f, 7f); lineTo(18f, 7f); lineTo(18f, 3f); close()
            }
        }
    }
}

private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = "Pulse.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()
