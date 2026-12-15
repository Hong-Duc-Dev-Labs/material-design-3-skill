package com.md3eval.pulse.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Pulse theme. Material 3 Expressive theme with dynamic color ON (Android 12+) and a
 * hand-tuned music palette fallback for dynamic color OFF / older devices.
 */
@Composable
fun PulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> PulseDarkColors
        else -> PulseLightColors
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = Typography(),
        shapes = Shapes(),
        content = content,
    )
}

private val PulseLightColors = lightColorScheme(
    primary = Color(0xFF5B3FBF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE7DDFF),
    onPrimaryContainer = Color(0xFF1F0B54),
    inversePrimary = Color(0xFFC8B6FF),
    secondary = Color(0xFF00696D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC4ECEF),
    onSecondaryContainer = Color(0xFF002022),
    tertiary = Color(0xFF9A3F6B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E7),
    onTertiaryContainer = Color(0xFF3D0025),
    background = Color(0xFFFDF8FF),
    onBackground = Color(0xFF1C1B20),
    surface = Color(0xFFFDF8FF),
    onSurface = Color(0xFF1C1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454E),
    surfaceTint = Color(0xFF5B3FBF),
    inverseSurface = Color(0xFF312F36),
    inverseOnSurface = Color(0xFFF4EFF7),
    outline = Color(0xFF7A757F),
    outlineVariant = Color(0xFFCAC4CF),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFDF8FF),
    surfaceDim = Color(0xFFDDD8E1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF1ECF4),
    surfaceContainerHigh = Color(0xFFEBE6EE),
    surfaceContainerHighest = Color(0xFFE6E0E8),
)

private val PulseDarkColors = darkColorScheme(
    primary = Color(0xFFCFBDFF),
    onPrimary = Color(0xFF2F1C66),
    primaryContainer = Color(0xFF463290),
    onPrimaryContainer = Color(0xFFE9DDFF),
    inversePrimary = Color(0xFF5B3FBF),
    secondary = Color(0xFFA8CFD2),
    onSecondary = Color(0xFF00373A),
    secondaryContainer = Color(0xFF004F52),
    onSecondaryContainer = Color(0xFFC4ECEF),
    tertiary = Color(0xFFFFB0D0),
    onTertiary = Color(0xFF5E1139),
    tertiaryContainer = Color(0xFF7B294F),
    onTertiaryContainer = Color(0xFFFFD8E7),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454E),
    onSurfaceVariant = Color(0xFFCAC4CF),
    surfaceTint = Color(0xFFCFBDFF),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF312F36),
    outline = Color(0xFF948F99),
    outlineVariant = Color(0xFF49454E),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3B383E),
    surfaceDim = Color(0xFF141218),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1C1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
)
