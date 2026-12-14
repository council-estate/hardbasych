package com.hardbasych.app.data.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

enum class AppBaseTheme(
    val id: String,
    val labelRu: String,
    val bgTopHex: String,
    val bgBottomHex: String,
    val surfaceHex: String,
    val surfaceElevatedHex: String
) {
    OBSIDIAN("OBSIDIAN", "Обсидиан", "#090D16", "#0F172A", "#111827", "#1E293B"),
    AMOLED("AMOLED", "AMOLED", "#000000", "#07090F", "#0A0D14", "#141923"),
    GRAPHITE("GRAPHITE", "Графит", "#121418", "#1D2129", "#1A1E26", "#262B36"),
    MIDNIGHT("MIDNIGHT", "Полночь", "#0B091A", "#171232", "#141129", "#211C3D"),
    FOREST("FOREST", "Хвойный", "#07120E", "#0F231C", "#0D1B16", "#162B23");

    companion object {
        fun fromId(id: String?): AppBaseTheme =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN
    }
}

val AppAccentPresets = listOf(
    "#7DD3FC", // Небесный (дефолт)
    "#A78BFA", // Фиолетовый
    "#34D399", // Изумрудный
    "#FB923C", // Оранжевый
    "#F472B6", // Розовый
    "#FACC15", // Золотой
    "#F87171"  // Алый
)

data class UserPreferences(
    val slangModeEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val accentColorHex: String = AppAccentPresets.first(),
    val baseTheme: AppBaseTheme = AppBaseTheme.OBSIDIAN
)

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(
        UserPreferences(
            slangModeEnabled = prefs.getBoolean(KEY_SLANG_MODE, false),
            dynamicColorEnabled = prefs.getBoolean(KEY_DYNAMIC_COLOR, false),
            accentColorHex = prefs.getString(KEY_ACCENT_HEX, AppAccentPresets.first())
                ?: AppAccentPresets.first(),
            baseTheme = AppBaseTheme.fromId(prefs.getString(KEY_BASE_THEME, AppBaseTheme.OBSIDIAN.id))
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

    fun setAccentColor(hex: String) {
        prefs.edit()
            .putString(KEY_ACCENT_HEX, hex)
            .putBoolean(KEY_DYNAMIC_COLOR, false)
            .apply()
        _preferences.update {
            it.copy(
                accentColorHex = hex,
                dynamicColorEnabled = false
            )
        }
    }

    fun setBaseTheme(theme: AppBaseTheme) {
        prefs.edit().putString(KEY_BASE_THEME, theme.id).apply()
        _preferences.update { it.copy(baseTheme = theme) }
    }

    companion object {
        private const val PREFS_NAME = "hardbasych_prefs"
        private const val KEY_SLANG_MODE = "slang_mode_enabled"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color_enabled"
        private const val KEY_ACCENT_HEX = "accent_color_hex"
        private const val KEY_BASE_THEME = "base_theme_id"
    }
}
