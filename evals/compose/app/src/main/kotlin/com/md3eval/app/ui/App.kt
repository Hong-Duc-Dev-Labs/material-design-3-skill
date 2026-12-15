package com.md3eval.app.ui

import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.md3eval.app.PlatformTheme
import com.md3eval.app.state.FontSizeOption
import com.md3eval.app.state.SettingsState
import com.md3eval.app.state.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class EvalScreen(val label: String, val glyph: String) {
    Music("Music", "♫"),
    Clock("Clock", "◷"),
    Files("Files", "▤"),
    Weather("Weather", "☁"),
    Settings("Settings", "⚙"),
    ;

    companion object {
        fun fromIntentValue(raw: String?): EvalScreen = when (raw?.lowercase()) {
            "music" -> Music
            "clock" -> Clock
            "files" -> Files
            "weather" -> Weather
            "settings" -> Settings
            else -> Music
        }
    }
}

class SnackbarController(
    private val hostState: SnackbarHostState,
    private val scope: CoroutineScope,
) {
    fun show(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        hostState.currentSnackbarData?.dismiss()
        scope.launch {
            val result = hostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) onAction?.invoke()
        }
    }
}

@Composable
fun rememberAnimatorScaleZero(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

/**
 * Phase 4 reference/smoke-test application root.
 *
 * @param reducedMotionOverride test hook; null reads the system animator duration scale.
 */
@Composable
fun EvalApp(
    initialScreen: EvalScreen = EvalScreen.Music,
    reducedMotionOverride: Boolean? = null,
) {
    var settings by remember { mutableStateOf(SettingsState()) }
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val colorScheme = rememberEvalColorScheme(
        darkTheme = darkTheme,
        dynamicColor = settings.dynamicColor,
        accent = settings.accent,
    )
    val typography = remember(settings.fontSize) {
        scaledTypography(settings.fontSize.percent / 100f)
    }
    val shapes = remember { evalShapes() }
    val reducedMotion = reducedMotionOverride ?: rememberAnimatorScaleZero()

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        PlatformTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                EvalScaffold(
                    initialScreen = initialScreen,
                    settings = settings,
                    onSettingsChange = { settings = it },
                )
            }
        }
    }
}

@Composable
private fun EvalScaffold(
    initialScreen: EvalScreen,
    settings: SettingsState,
    onSettingsChange: (SettingsState) -> Unit,
) {
    var screen by remember { mutableStateOf(initialScreen) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackbar = remember(snackbarHostState, scope) { SnackbarController(snackbarHostState, scope) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        CompositionLocalProvider(LocalWideLayout provides wide) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    if (!wide) {
                        AppNavigationBar(current = screen, onSelect = { screen = it })
                    }
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { innerPadding ->
                if (wide) {
                    Row(Modifier.fillMaxSize().padding(innerPadding)) {
                        AppNavigationRail(current = screen, onSelect = { screen = it })
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            EvalScreenContent(screen, settings, onSettingsChange, snackbar)
                        }
                    }
                } else {
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        EvalScreenContent(screen, settings, onSettingsChange, snackbar)
                    }
                }
            }
        }
    }
}

@Composable
private fun EvalScreenContent(
    screen: EvalScreen,
    settings: SettingsState,
    onSettingsChange: (SettingsState) -> Unit,
    snackbar: SnackbarController,
) {
    when (screen) {
        EvalScreen.Music -> MusicScreen(Modifier.fillMaxSize())
        EvalScreen.Clock -> ClockScreen(Modifier.fillMaxSize())
        EvalScreen.Files -> FileScreen(snackbar = snackbar, modifier = Modifier.fillMaxSize())
        EvalScreen.Weather -> WeatherScreen(snackbar = snackbar, modifier = Modifier.fillMaxSize())
        EvalScreen.Settings -> SettingsScreen(
            settings = settings,
            onSettingsChange = onSettingsChange,
            snackbar = snackbar,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun AppNavigationBar(current: EvalScreen, onSelect: (EvalScreen) -> Unit) {
    NavigationBar {
        EvalScreen.entries.forEach { item ->
            NavigationBarItem(
                selected = item == current,
                onClick = { onSelect(item) },
                icon = { Text(item.glyph) },
                label = { Text(item.label, maxLines = 1) },
                modifier = Modifier.testTag("nav_${item.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun AppNavigationRail(current: EvalScreen, onSelect: (EvalScreen) -> Unit) {
    NavigationRail {
        EvalScreen.entries.forEach { item ->
            NavigationRailItem(
                selected = item == current,
                onClick = { onSelect(item) },
                icon = { Text(item.glyph) },
                label = { Text(item.label, maxLines = 1) },
                modifier = Modifier.testTag("nav_${item.name.lowercase()}"),
            )
        }
    }
}
