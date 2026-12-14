package com.hardbasych.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardbasych.app.data.preferences.UserPreferencesManager
import com.hardbasych.app.ui.haptics.HapticFeedbackHelper
import com.hardbasych.app.ui.navigation.HardbasychNavHost
import com.hardbasych.app.ui.theme.HardbasychTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var haptics: HapticFeedbackHelper

    @Inject
    lateinit var preferencesManager: UserPreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val prefs by preferencesManager.preferences.collectAsStateWithLifecycle()
            HardbasychTheme(
                dynamicColor = prefs.dynamicColorEnabled,
                slangMode = prefs.slangModeEnabled,
                accentColorHex = prefs.accentColorHex,
                baseTheme = prefs.baseTheme
            ) {
                HardbasychNavHost(haptics = haptics)
            }
        }
    }
}
