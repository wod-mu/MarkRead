package com.kirami.markread.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

object ThemeState {
    var isDark by mutableStateOf(false)
        private set

    fun init(context: Context) {
        isDark = resolve(context.getSharedPreferences("markread_prefs", Context.MODE_PRIVATE)
            .getString("theme_mode", "SYSTEM") ?: "SYSTEM", context)
    }

    fun set(context: Context, mode: String) {
        context.getSharedPreferences("markread_prefs", Context.MODE_PRIVATE)
            .edit { putString("theme_mode", mode) }
        isDark = resolve(mode, context)
    }

    private fun resolve(mode: String, context: Context): Boolean = when (mode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }
}