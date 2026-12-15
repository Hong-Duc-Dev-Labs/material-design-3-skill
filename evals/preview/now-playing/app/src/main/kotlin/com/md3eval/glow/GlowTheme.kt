package com.md3eval.glow

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun glowScheme(trackIndex: Int, darkTheme: Boolean): ColorScheme = when (trackIndex % 4) {
    0 -> if (darkTheme) darkColorScheme(
        primary = Color(0xFFC2BFFF), onPrimary = Color(0xFF211B7A),
        primaryContainer = Color(0xFF382FBA), onPrimaryContainer = Color(0xFFE2DEFF),
        secondary = Color(0xFFFFB4A0), onSecondary = Color(0xFF5F1500),
        secondaryContainer = Color(0xFF8E2A0E), onSecondaryContainer = Color(0xFFFFDBD1),
        tertiary = Color(0xFF82D5C8), onTertiary = Color(0xFF003730),
        tertiaryContainer = Color(0xFF005047), onTertiaryContainer = Color(0xFF9EF2E3),
        surface = Color(0xFF131318), onSurface = Color(0xFFE4E1E9),
        surfaceContainerLowest = Color(0xFF0E0E13), surfaceContainerLow = Color(0xFF1B1B21),
        surfaceContainer = Color(0xFF1F1F25), surfaceContainerHigh = Color(0xFF2A2930),
        surfaceContainerHighest = Color(0xFF35343B), surfaceVariant = Color(0xFF46464F),
        onSurfaceVariant = Color(0xFFC7C5D0), outline = Color(0xFF90909A), outlineVariant = Color(0xFF46464F),
    ) else lightColorScheme(
        primary = Color(0xFF4B3BD6), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE2DEFF), onPrimaryContainer = Color(0xFF14006B),
        secondary = Color(0xFFA83B1B), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDBD1), onSecondaryContainer = Color(0xFF3D0700),
        tertiary = Color(0xFF006B5F), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFF9EF2E3), onTertiaryContainer = Color(0xFF00201C),
        surface = Color(0xFFFBF8FF), onSurface = Color(0xFF1B1B21),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF5F2FC),
        surfaceContainer = Color(0xFFEFEDF7), surfaceContainerHigh = Color(0xFFE9E7F1),
        surfaceContainerHighest = Color(0xFFE3E1EB), surfaceVariant = Color(0xFFE4E1EC),
        onSurfaceVariant = Color(0xFF46464F), outline = Color(0xFF767680), outlineVariant = Color(0xFFC7C5D0),
    )
    1 -> if (darkTheme) darkColorScheme(
        primary = Color(0xFFFFB870), onPrimary = Color(0xFF4C2700),
        primaryContainer = Color(0xFF6D3A00), onPrimaryContainer = Color(0xFFFFDDB8),
        secondary = Color(0xFFC9CA90), onSecondary = Color(0xFF323300),
        secondaryContainer = Color(0xFF494A19), onSecondaryContainer = Color(0xFFE5E6AC),
        tertiary = Color(0xFFADCCC3), onTertiary = Color(0xFF193832),
        tertiaryContainer = Color(0xFF304F47), onTertiaryContainer = Color(0xFFC9E9E0),
        surface = Color(0xFF1A120E), onSurface = Color(0xFFF0DFD6),
        surfaceContainerLowest = Color(0xFF140D09), surfaceContainerLow = Color(0xFF221A15),
        surfaceContainer = Color(0xFF261E19), surfaceContainerHigh = Color(0xFF312823),
        surfaceContainerHighest = Color(0xFF3D332E), surfaceVariant = Color(0xFF52443C),
        onSurfaceVariant = Color(0xFFD7C1B7), outline = Color(0xFFA08D83), outlineVariant = Color(0xFF52443C),
    ) else lightColorScheme(
        primary = Color(0xFF8F4C00), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDDB8), onPrimaryContainer = Color(0xFF2D1600),
        secondary = Color(0xFF5F6200), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE5E6AC), onSecondaryContainer = Color(0xFF1C1D00),
        tertiary = Color(0xFF46665E), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC9E9E0), onTertiaryContainer = Color(0xFF01201B),
        surface = Color(0xFFFFF8F4), onSurface = Color(0xFF221A15),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFCF2EA),
        surfaceContainer = Color(0xFFF6ECE4), surfaceContainerHigh = Color(0xFFF0E6DE),
        surfaceContainerHighest = Color(0xFFEAE0D8), surfaceVariant = Color(0xFFF0DFD6),
        onSurfaceVariant = Color(0xFF52443C), outline = Color(0xFF84746B), outlineVariant = Color(0xFFD7C1B7),
    )
    2 -> if (darkTheme) darkColorScheme(
        primary = Color(0xFF7FD8D8), onPrimary = Color(0xFF003738),
        primaryContainer = Color(0xFF005050), onPrimaryContainer = Color(0xFF9CF1F0),
        secondary = Color(0xFFB0CCCB), onSecondary = Color(0xFF1B3534),
        secondaryContainer = Color(0xFF324C4B), onSecondaryContainer = Color(0xFFCCE8E7),
        tertiary = Color(0xFFB3C7EB), onTertiary = Color(0xFF1D314B),
        tertiaryContainer = Color(0xFF344863), onTertiaryContainer = Color(0xFFD3E4FF),
        surface = Color(0xFF0E1515), onSurface = Color(0xFFDDE4E4),
        surfaceContainerLowest = Color(0xFF090F10), surfaceContainerLow = Color(0xFF161D1D),
        surfaceContainer = Color(0xFF1A2121), surfaceContainerHigh = Color(0xFF252B2C),
        surfaceContainerHighest = Color(0xFF303637), surfaceVariant = Color(0xFF3F4949),
        onSurfaceVariant = Color(0xFFBEC8C8), outline = Color(0xFF899393), outlineVariant = Color(0xFF3F4949),
    ) else lightColorScheme(
        primary = Color(0xFF006A6A), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF9CF1F0), onPrimaryContainer = Color(0xFF002020),
        secondary = Color(0xFF4A6363), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCCE8E7), onSecondaryContainer = Color(0xFF052020),
        tertiary = Color(0xFF4B607C), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD3E4FF), onTertiaryContainer = Color(0xFF041C35),
        surface = Color(0xFFF4FAFA), onSurface = Color(0xFF161D1D),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFEFF5F5),
        surfaceContainer = Color(0xFFE9EFEF), surfaceContainerHigh = Color(0xFFE3E9E9),
        surfaceContainerHighest = Color(0xFFDDE4E4), surfaceVariant = Color(0xFFDAE5E4),
        onSurfaceVariant = Color(0xFF3F4949), outline = Color(0xFF6F7979), outlineVariant = Color(0xFFBEC8C8),
    )
    else -> if (darkTheme) darkColorScheme(
        primary = Color(0xFFFFADE9), onPrimary = Color(0xFF5A0053),
        primaryContainer = Color(0xFF7A1F72), onPrimaryContainer = Color(0xFFFFD7F5),
        secondary = Color(0xFFE4BDC6), onSecondary = Color(0xFF432931),
        secondaryContainer = Color(0xFF5C3F47), onSecondaryContainer = Color(0xFFFFD9E2),
        tertiary = Color(0xFFEBBE86), onTertiary = Color(0xFF432C09),
        tertiaryContainer = Color(0xFF5C4220), onTertiaryContainer = Color(0xFFFFDDB6),
        surface = Color(0xFF161213), onSurface = Color(0xFFE9E0E1),
        surfaceContainerLowest = Color(0xFF100D0E), surfaceContainerLow = Color(0xFF1E1A1B),
        surfaceContainer = Color(0xFF221D1F), surfaceContainerHigh = Color(0xFF2D2829),
        surfaceContainerHighest = Color(0xFF383334), surfaceVariant = Color(0xFF4D4446),
        onSurfaceVariant = Color(0xFFD0C3C5), outline = Color(0xFF998D8F), outlineVariant = Color(0xFF4D4446),
    ) else lightColorScheme(
        primary = Color(0xFF8E4585), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFD7F5), onPrimaryContainer = Color(0xFF3B0036),
        secondary = Color(0xFF75565F), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFD9E2), onSecondaryContainer = Color(0xFF2C141C),
        tertiary = Color(0xFF7A5732), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFDDB6), onTertiaryContainer = Color(0xFF2B1700),
        surface = Color(0xFFFFF8F8), onSurface = Color(0xFF201A1B),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFBF1F2),
        surfaceContainer = Color(0xFFF5ECEC), surfaceContainerHigh = Color(0xFFEFE6E6),
        surfaceContainerHighest = Color(0xFFE9E0E1), surfaceVariant = Color(0xFFF2DDE3),
        onSurfaceVariant = Color(0xFF514347), outline = Color(0xFF837377), outlineVariant = Color(0xFFD5C2C6),
    )
}

@Composable
fun GlowTheme(trackIndex: Int, darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = glowScheme(trackIndex, darkTheme),
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
