package com.kirami.markread.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object LanguageState {
    var current by mutableStateOf("zh")
        private set

    fun init(context: Context) {
        current = context.getSharedPreferences("markread_prefs", Context.MODE_PRIVATE)
            .getString("language", "system") ?: "system"
    }

    fun set(context: Context, lang: String) {
        context.getSharedPreferences("markread_prefs", Context.MODE_PRIVATE)
            .edit().putString("language", lang).apply()
        current = lang
    }
}