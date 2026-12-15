package com.md3eval.studio

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private fun lightSurfaces(
    primary: Long,
    onPrimary: Long,
    primaryContainer: Long,
    onPrimaryContainer: Long,
    secondary: Long,
    onSecondary: Long,
    secondaryContainer: Long,
    onSecondaryContainer: Long,
    tertiary: Long,
    onTertiary: Long,
    tertiaryContainer: Long,
    onTertiaryContainer: Long,
): ColorScheme = lightColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    secondary = Color(secondary),
    onSecondary = Color(onSecondary),
    secondaryContainer = Color(secondaryContainer),
    onSecondaryContainer = Color(onSecondaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(onTertiary),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(0xFFFCF8F9),
    onBackground = Color(0xFF1B1B1D),
    surface = Color(0xFFFCF8F9),
    onSurface = Color(0xFF1B1B1D),
    surfaceVariant = Color(0xFFE4E1E5),
    onSurfaceVariant = Color(0xFF46464A),
    outline = Color(0xFF77767B),
    outlineVariant = Color(0xFFC8C5CA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2F4),
    surfaceContainer = Color(0xFFF0EDEF),
    surfaceContainerHigh = Color(0xFFEAE7E9),
    surfaceContainerHighest = Color(0xFFE4E1E3),
    surfaceBright = Color(0xFFFCF8F9),
    surfaceDim = Color(0xFFDCD9DB),
    inverseSurface = Color(0xFF303032),
    inverseOnSurface = Color(0xFFF3EFF1),
    inversePrimary = Color(0xFFD0BCFF),
    scrim = Color(0xFF000000),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private fun darkSurfaces(
    primary: Long,
    onPrimary: Long,
    primaryContainer: Long,
    onPrimaryContainer: Long,
    secondary: Long,
    onSecondary: Long,
    secondaryContainer: Long,
    onSecondaryContainer: Long,
    tertiary: Long,
    onTertiary: Long,
    tertiaryContainer: Long,
    onTertiaryContainer: Long,
): ColorScheme = darkColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    secondary = Color(secondary),
    onSecondary = Color(onSecondary),
    secondaryContainer = Color(secondaryContainer),
    onSecondaryContainer = Color(onSecondaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(onTertiary),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(0xFF121214),
    onBackground = Color(0xFFE5E1E3),
    surface = Color(0xFF121214),
    onSurface = Color(0xFFE5E1E3),
    surfaceVariant = Color(0xFF46464A),
    onSurfaceVariant = Color(0xFFC8C5CA),
    outline = Color(0xFF929095),
    outlineVariant = Color(0xFF46464A),
    surfaceContainerLowest = Color(0xFF0D0D0F),
    surfaceContainerLow = Color(0xFF1B1A1C),
    surfaceContainer = Color(0xFF201F21),
    surfaceContainerHigh = Color(0xFF2A292B),
    surfaceContainerHighest = Color(0xFF353436),
    surfaceBright = Color(0xFF383739),
    surfaceDim = Color(0xFF121214),
    inverseSurface = Color(0xFFE5E1E3),
    inverseOnSurface = Color(0xFF303032),
    inversePrimary = Color(0xFF6750A4),
    scrim = Color(0xFF000000),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

private val PlumLight = lightSurfaces(
    primary = 0xFF6750A4, onPrimary = 0xFFFFFFFF,
    primaryContainer = 0xFFEADDFF, onPrimaryContainer = 0xFF21005D,
    secondary = 0xFF625B71, onSecondary = 0xFFFFFFFF,
    secondaryContainer = 0xFFE8DEF8, onSecondaryContainer = 0xFF1D192B,
    tertiary = 0xFF7D5260, onTertiary = 0xFFFFFFFF,
    tertiaryContainer = 0xFFFFD8E4, onTertiaryContainer = 0xFF31111D,
)

private val PlumDark = darkSurfaces(
    primary = 0xFFD0BCFF, onPrimary = 0xFF381E72,
    primaryContainer = 0xFF4F378B, onPrimaryContainer = 0xFFEADDFF,
    secondary = 0xFFCCC2DC, onSecondary = 0xFF332D41,
    secondaryContainer = 0xFF4A4458, onSecondaryContainer = 0xFFE8DEF8,
    tertiary = 0xFFEFB8C8, onTertiary = 0xFF492532,
    tertiaryContainer = 0xFF633B48, onTertiaryContainer = 0xFFFFD8E4,
)

private val OceanLight = lightSurfaces(
    primary = 0xFF00639B, onPrimary = 0xFFFFFFFF,
    primaryContainer = 0xFFCDE5FF, onPrimaryContainer = 0xFF001D33,
    secondary = 0xFF50606E, onSecondary = 0xFFFFFFFF,
    secondaryContainer = 0xFFD4E4F6, onSecondaryContainer = 0xFF0D1D29,
    tertiary = 0xFF5D5D7C, onTertiary = 0xFFFFFFFF,
    tertiaryContainer = 0xFFE2DFFF, onTertiaryContainer = 0xFF191A36,
)

private val OceanDark = darkSurfaces(
    primary = 0xFF8FCBFF, onPrimary = 0xFF003354,
    primaryContainer = 0xFF004B73, onPrimaryContainer = 0xFFCDE5FF,
    secondary = 0xFFB7C9D9, onSecondary = 0xFF22323F,
    secondaryContainer = 0xFF384956, onSecondaryContainer = 0xFFD4E4F6,
    tertiary = 0xFFC5C5EA, onTertiary = 0xFF2F2F4C,
    tertiaryContainer = 0xFF454564, onTertiaryContainer = 0xFFE2DFFF,
)

private val ForestLight = lightSurfaces(
    primary = 0xFF2E6B34, onPrimary = 0xFFFFFFFF,
    primaryContainer = 0xFFB1F1B5, onPrimaryContainer = 0xFF002108,
    secondary = 0xFF52634F, onSecondary = 0xFFFFFFFF,
    secondaryContainer = 0xFFD5E7D1, onSecondaryContainer = 0xFF101F10,
    tertiary = 0xFF3A656E, onTertiary = 0xFFFFFFFF,
    tertiaryContainer = 0xFFBEEAF4, onTertiaryContainer = 0xFF001F26,
)

private val ForestDark = darkSurfaces(
    primary = 0xFF96D696, onPrimary = 0xFF00390E,
    primaryContainer = 0xFF14521B, onPrimaryContainer = 0xFFB1F1B5,
    secondary = 0xFFB9CCB4, onSecondary = 0xFF253423,
    secondaryContainer = 0xFF3B4B38, onSecondaryContainer = 0xFFD5E7D1,
    tertiary = 0xFFA2CDD7, onTertiary = 0xFF00363F,
    tertiaryContainer = 0xFF214D56, onTertiaryContainer = 0xFFBEEAF4,
)

fun staticColorScheme(accent: AccentOption, darkTheme: Boolean): ColorScheme =
    when (accent) {
        AccentOption.Plum -> if (darkTheme) PlumDark else PlumLight
        AccentOption.Ocean -> if (darkTheme) OceanDark else OceanLight
        AccentOption.Forest -> if (darkTheme) ForestDark else ForestLight
    }

@Composable
fun StudioTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    accent: AccentOption,
    fontScale: Float,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val colorScheme = remember(darkTheme, dynamicColor, accent, context) {
        val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        if (dynamicColor && dynamicAvailable) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            staticColorScheme(accent, darkTheme)
        }
    }
    val density = LocalDensity.current
    val scaledDensity = remember(density, fontScale) {
        Density(density.density, density.fontScale * fontScale)
    }
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

@Composable
fun rememberReducedMotion(override: Boolean? = null): Boolean {
    val context = LocalContext.current
    val systemReducedMotion = remember(context) {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale == 0f
    }
    return override ?: systemReducedMotion
}
