package com.aistudio.romaniandaily.util

import android.content.Context

object ThemePreferences {
    private const val PREFS_NAME = "romanian_theme_prefs"
    private const val KEY_DARK_THEME = "is_dark_theme"
    private const val KEY_HAS_EXPLICIT_THEME = "has_explicit_theme"

    /**
     * Returns true if dark theme should be used.
     * If user explicitly selected dark or light theme, that preference is respected and preserved across app launches.
     * Otherwise, falls back to the system dark mode setting.
     */
    fun isDarkTheme(context: Context, isSystemInDark: Boolean = false): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (prefs.getBoolean(KEY_HAS_EXPLICIT_THEME, false)) {
            prefs.getBoolean(KEY_DARK_THEME, false)
        } else {
            isSystemInDark
        }
    }

    /**
     * Persists the user's theme selection across app restarts.
     */
    fun setDarkTheme(context: Context, isDark: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_HAS_EXPLICIT_THEME, true)
            .putBoolean(KEY_DARK_THEME, isDark)
            .apply()
    }
}
