package com.md3eval.localfiles

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Small set of material-style 24dp glyphs defined locally so the app has no dependency on the
 * archived material-icons artifact.
 */
object AppIcons {
    private fun glyph(name: String, pathData: String, autoMirror: Boolean = false): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = autoMirror,
        ).addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.Black),
        ).build()

    val Folder: ImageVector by lazy {
        glyph(
            "Folder",
            "M10,4H4C2.9,4 2.01,4.9 2.01,6L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2h-8l-2,-2z",
        )
    }

    val File: ImageVector by lazy {
        glyph(
            "File",
            "M6,2c-1.1,0 -1.99,0.9 -1.99,2L4,20c0,1.1 0.89,2 1.99,2H18c1.1,0 2,-0.9 2,-2V8l-6,-6H6zM13,9V3.5L18.5,9H13z",
        )
    }

    val ArrowBack: ImageVector by lazy {
        glyph(
            "ArrowBack",
            "M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z",
            autoMirror = true,
        )
    }

    val Close: ImageVector by lazy {
        glyph(
            "Close",
            "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z",
        )
    }

    val Delete: ImageVector by lazy {
        glyph(
            "Delete",
            "M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z",
        )
    }

    val Add: ImageVector by lazy {
        glyph(
            "Add",
            "M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
        )
    }

    val Sort: ImageVector by lazy {
        glyph(
            "Sort",
            "M3,18h6v-2H3v2zM3,6v2h18V6H3zM3,13h12v-2H3v2z",
        )
    }

    val Check: ImageVector by lazy {
        glyph(
            "Check",
            "M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z",
        )
    }

    val ArrowDropDown: ImageVector by lazy {
        glyph(
            "ArrowDropDown",
            "M7,10l5,5 5,-5z",
        )
    }
}
