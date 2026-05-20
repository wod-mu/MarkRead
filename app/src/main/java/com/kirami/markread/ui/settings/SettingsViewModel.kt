package com.kirami.markread.ui.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.kirami.markread.domain.model.AppSettings
import com.kirami.markread.ui.theme.LanguageState
import com.kirami.markread.ui.theme.ThemeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init { loadSettings() }

    private fun loadSettings() {
        val themeMode = sharedPreferences.getString("theme_mode", "SYSTEM") ?: "SYSTEM"
        val language = sharedPreferences.getString("language", "system") ?: "system"
        _settings.update {
            AppSettings(
                themeMode = AppSettings.ThemeMode.valueOf(themeMode),
                language = language
            )
        }
    }

    fun onThemeModeChange(context: android.content.Context, themeMode: AppSettings.ThemeMode) {
        ThemeState.set(context, themeMode.name)
        _settings.update { it.copy(themeMode = themeMode) }
    }

    fun onLanguageChange(context: android.content.Context, language: String) {
        LanguageState.set(context, language)
        _settings.update { it.copy(language = language) }
    }
}