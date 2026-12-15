package com.md3eval.pulse.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Self-contained 24dp icon set (Material Icons geometry, Apache-2.0) so the app needs
 * no extra icon artifact. Icons are tinted by the caller via [androidx.compose.material3.Icon].
 */
object PulseIcons {
    val Play: ImageVector by lazy { vector("Play", "M8 5v14l11-7z") }
    val Pause: ImageVector by lazy { vector("Pause", "M6 19h4V5H6v14zm8-14v14h4V5h-4z") }
    val SkipPrevious: ImageVector by lazy { vector("SkipPrevious", "M6 6h2v12H6zm3.5 6l8.5 6V6z") }
    val SkipNext: ImageVector by lazy { vector("SkipNext", "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z") }

    val Favorite: ImageVector by lazy {
        vector(
            "Favorite",
            "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 " +
                "4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 " +
                "11.54L12 21.35z",
        )
    }

    val FavoriteBorder: ImageVector by lazy {
        vector(
            "FavoriteBorder",
            "M16.5 3c-1.74 0-3.41.81-4.5 2.09C10.91 3.81 9.24 3 7.5 3 4.42 3 2 5.42 2 8.5c0 " +
                "3.78 3.4 6.86 8.55 11.54L12 21.35l1.45-1.32C18.6 15.36 22 12.28 22 8.5 22 5.42 " +
                "19.58 3 16.5 3zm-4.4 15.55l-.1.1-.1-.1C7.14 14.24 4 11.39 4 8.5 4 6.5 5.5 5 7.5 " +
                "5c1.54 0 3.04.99 3.57 2.36h1.87C13.46 5.99 14.96 5 16.5 5c2 0 3.5 1.5 3.5 3.5 0 " +
                "2.89-3.14 5.74-7.9 10.05z",
        )
    }

    val Shuffle: ImageVector by lazy {
        vector(
            "Shuffle",
            "M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 " +
                "17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 " +
                "2.04-3.13-3.13z",
        )
    }

    val Repeat: ImageVector by lazy {
        vector("Repeat", "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z")
    }

    val RepeatOne: ImageVector by lazy {
        vector(
            "RepeatOne",
            "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4zm-4-2V9h-1l-2 " +
                "1v1h1.5v4H13z",
        )
    }

    /** Repeat glyph with a diagonal slash for the "off" state. */
    val RepeatOff: ImageVector by lazy {
        vector(
            "RepeatOff",
            "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z",
            "M4.4 3L3 4.4 19.6 21 21 19.6z",
        )
    }

    val QueueMusic: ImageVector by lazy {
        vector(
            "QueueMusic",
            "M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 " +
                "0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z",
        )
    }

    val PlaylistPlay: ImageVector by lazy {
        vector("PlaylistPlay", "M3 10h11v2H3zm0 4h7v2H3zm0-8h11v2H3zm12 10.5V13l6 3.5-6 3.5z")
    }

    val ArrowBack: ImageVector by lazy {
        vector("ArrowBack", "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z")
    }

    val Check: ImageVector by lazy { vector("Check", "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z") }

    private fun vector(name: String, vararg paths: String): ImageVector {
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        paths.forEach { path ->
            builder.addPath(
                pathData = addPathNodes(path),
                fill = SolidColor(Color.Black),
            )
        }
        return builder.build()
    }
}
