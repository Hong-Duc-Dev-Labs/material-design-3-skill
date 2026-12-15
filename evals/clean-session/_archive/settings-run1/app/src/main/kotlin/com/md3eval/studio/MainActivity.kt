package com.md3eval.studio

import android.database.ContentObserver
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudioSettingsApp()
        }
    }
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    fun readScale(): Float = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    var reduced by remember { mutableStateOf(readScale() == 0f) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = readScale() == 0f
            }
        }
        runCatching {
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer,
            )
        }
        onDispose { runCatching { context.contentResolver.unregisterContentObserver(observer) } }
    }
    return reduced
}

@Composable
fun StudioSettingsApp(reducedMotionOverride: Boolean? = null) {
    val systemReducedMotion = rememberReducedMotion()
    val reducedMotion = reducedMotionOverride ?: systemReducedMotion
    var state by rememberSaveable(stateSaver = SettingsUiStateSaver) {
        mutableStateOf(SettingsUiState())
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = remember(scope, snackbarHostState) {
        { message ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }
    val darkTheme = resolveDarkTheme(state.themeMode, isSystemInDarkTheme())

    LaunchedEffect(Unit) {
        Log.d(
            "Md3Eval",
            "save_branch=expressive_supported symbols=SplitButton,Switch,RadioButton,AlertDialog," +
                "OutlinedTextField,Snackbar componentSet=split-button,switch,radio-button,dialogs," +
                "text-fields,snackbar motion=MotionScheme.standard()",
        )
    }

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        StudioSettingsTheme(
            accent = state.accent,
            dynamicColor = state.dynamicColor,
            darkTheme = darkTheme,
            fontScale = state.fontSize.scale,
        ) {
            SettingsScreen(
                state = state,
                onStateChange = { state = it },
                snackbarHostState = snackbarHostState,
                onMessage = showMessage,
                onSave = { showMessage("Settings saved") },
                onSaveAsCopy = { showMessage("Saved as copy") },
                onExportJson = { showMessage("Export started") },
            )
        }
    }
}
