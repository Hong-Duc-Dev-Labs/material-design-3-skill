package com.md3eval.app

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.md3eval.app.ui.EvalApp
import com.md3eval.app.ui.EvalScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialScreen = EvalScreen.fromIntentValue(intent?.getStringExtra("screen"))
        val animatorScale = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        setContent {
            EvalApp(
                initialScreen = initialScreen,
                reducedMotionOverride = animatorScale == 0f,
            )
        }
    }
}
