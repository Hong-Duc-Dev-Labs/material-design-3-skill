package com.md3eval.app.ui

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.md3eval.app.state.AccentOption

/** True when animations must be bypassed (system animator scale 0 or test injection). */
val LocalReducedMotion = compositionLocalOf { false }

/** True when the window width is >= 840dp (expanded/wide layout). */
val LocalWideLayout = compositionLocalOf { false }

@Composable
fun rememberEvalColorScheme(
    darkTheme: Boolean,
    dynamicColor: Boolean,
    accent: AccentOption,
): ColorScheme {
    val context = LocalContext.current
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    return if (darkTheme) darkAccentScheme(accent) else lightAccentScheme(accent)
}

private data class AccentPalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val tertiary: Color,
)

private fun paletteFor(accent: AccentOption, dark: Boolean): AccentPalette = when (accent) {
    AccentOption.Plum -> if (dark) {
        AccentPalette(
            primary = Color(0xFFE7B6F2),
            onPrimary = Color(0xFF4A1557),
            primaryContainer = Color(0xFF632B70),
            onPrimaryContainer = Color(0xFFFFD7FF),
            secondary = Color(0xFFD6BEDA),
            secondaryContainer = Color(0xFF3F2A44),
            tertiary = Color(0xFFF5B8C8),
        )
    } else {
        AccentPalette(
            primary = Color(0xFF7E3D8E),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFF7D8FF),
            onPrimaryContainer = Color(0xFF320043),
            secondary = Color(0xFF6C586F),
            secondaryContainer = Color(0xFFF5DCF7),
            tertiary = Color(0xFF815062),
        )
    }

    AccentOption.Ocean -> if (dark) {
        AccentPalette(
            primary = Color(0xFFA8D8FF),
            onPrimary = Color(0xFF00344F),
            primaryContainer = Color(0xFF004B70),
            onPrimaryContainer = Color(0xFFCDE5FF),
            secondary = Color(0xFFBFC8D6),
            secondaryContainer = Color(0xFF2F3A46),
            tertiary = Color(0xFFD9C2F0),
        )
    } else {
        AccentPalette(
            primary = Color(0xFF1A659E),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD1E8FF),
            onPrimaryContainer = Color(0xFF001E33),
            secondary = Color(0xFF51606F),
            secondaryContainer = Color(0xFFD8E6F7),
            tertiary = Color(0xFF6B5778),
        )
    }

    AccentOption.Forest -> if (dark) {
        AccentPalette(
            primary = Color(0xFFA8D7B4),
            onPrimary = Color(0xFF0D3A1E),
            primaryContainer = Color(0xFF255233),
            onPrimaryContainer = Color(0xFFC4F4CF),
            secondary = Color(0xFFBDC9BC),
            secondaryContainer = Color(0xFF303C34),
            tertiary = Color(0xFFB8D4C4),
        )
    } else {
        AccentPalette(
            primary = Color(0xFF2E6B3B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFB4F1C0),
            onPrimaryContainer = Color(0xFF00210C),
            secondary = Color(0xFF52634F),
            secondaryContainer = Color(0xFFD5E8D0),
            tertiary = Color(0xFF3C665B),
        )
    }
}

fun lightAccentScheme(accent: AccentOption): ColorScheme {
    val p = paletteFor(accent, dark = false)
    return lightColorScheme(
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        secondary = p.secondary,
        secondaryContainer = p.secondaryContainer,
        tertiary = p.tertiary,
    )
}

fun darkAccentScheme(accent: AccentOption): ColorScheme {
    val p = paletteFor(accent, dark = true)
    return darkColorScheme(
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        secondary = p.secondary,
        secondaryContainer = p.secondaryContainer,
        tertiary = p.tertiary,
    )
}

private fun TextStyle.scaled(scale: Float): TextStyle {
    if (scale == 1f) return this
    return copy(
        fontSize = if (fontSize.isSpecified) (fontSize.value * scale).sp else fontSize,
        lineHeight = if (lineHeight.isSpecified) (lineHeight.value * scale).sp else lineHeight,
    )
}

fun scaledTypography(scale: Float): Typography {
    if (scale == 1f) return Typography()
    val b = Typography()
    return Typography(
        displayLarge = b.displayLarge.scaled(scale),
        displayMedium = b.displayMedium.scaled(scale),
        displaySmall = b.displaySmall.scaled(scale),
        headlineLarge = b.headlineLarge.scaled(scale),
        headlineMedium = b.headlineMedium.scaled(scale),
        headlineSmall = b.headlineSmall.scaled(scale),
        titleLarge = b.titleLarge.scaled(scale),
        titleMedium = b.titleMedium.scaled(scale),
        titleSmall = b.titleSmall.scaled(scale),
        bodyLarge = b.bodyLarge.scaled(scale),
        bodyMedium = b.bodyMedium.scaled(scale),
        bodySmall = b.bodySmall.scaled(scale),
        labelLarge = b.labelLarge.scaled(scale),
        labelMedium = b.labelMedium.scaled(scale),
        labelSmall = b.labelSmall.scaled(scale),
    )
}

fun evalShapes(): Shapes = Shapes()
