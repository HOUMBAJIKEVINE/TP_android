package com.example.labible.data.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val fontScale: Float = 1f,
    val darkTheme: Boolean = false,
    val showTranslation: Boolean = true
)

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(
        AppSettings(
            fontScale = prefs.getFloat(KEY_FONT, 1f),
            darkTheme = prefs.getBoolean(KEY_DARK, false),
            showTranslation = prefs.getBoolean(KEY_TRANSLATION, true)
        )
    )
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setFontScale(value: Float) {
        val clamped = value.coerceIn(0.8f, 1.6f)
        prefs.edit().putFloat(KEY_FONT, clamped).apply()
        _settings.value = _settings.value.copy(fontScale = clamped)
    }

    fun setDarkTheme(value: Boolean) {
        prefs.edit().putBoolean(KEY_DARK, value).apply()
        _settings.value = _settings.value.copy(darkTheme = value)
    }

    fun setShowTranslation(value: Boolean) {
        prefs.edit().putBoolean(KEY_TRANSLATION, value).apply()
        _settings.value = _settings.value.copy(showTranslation = value)
    }

    companion object {
        private const val PREFS = "labible_settings"
        private const val KEY_FONT = "font_scale"
        private const val KEY_DARK = "dark_theme"
        private const val KEY_TRANSLATION = "show_translation"
    }
}
