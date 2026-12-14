package com.hardbasych.app.data.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class UserPreferences(
    val slangModeEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = false
)

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(
        UserPreferences(
            slangModeEnabled = prefs.getBoolean(KEY_SLANG_MODE, false),
            dynamicColorEnabled = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        )
    )
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    fun setSlangMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SLANG_MODE, enabled).apply()
        _preferences.update { it.copy(slangModeEnabled = enabled) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _preferences.update { it.copy(dynamicColorEnabled = enabled) }
    }

    companion object {
        private const val PREFS_NAME = "hardbasych_prefs"
        private const val KEY_SLANG_MODE = "slang_mode_enabled"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color_enabled"
    }
}
