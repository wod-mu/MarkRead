package com.kirami.markread.domain.model

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String = "system"
) {
    enum class ThemeMode {
        LIGHT,
        DARK,
        SYSTEM
    }
}