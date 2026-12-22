package com.lacaku.tracker.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class AppThemeMode(val displayName: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Terang"),
    DARK("Gelap");

    companion object {
        fun fromName(name: String): AppThemeMode {
            return entries.firstOrNull { it.name == name } ?: SYSTEM
        }
    }
}

class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("lacaku_prefs", Context.MODE_PRIVATE)
    private val keyTheme = "theme_mode"

    private val _themeMode = MutableStateFlow(
        AppThemeMode.fromName(prefs.getString(keyTheme, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name)
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(keyTheme, mode.name).apply()
        _themeMode.value = mode
    }
}
