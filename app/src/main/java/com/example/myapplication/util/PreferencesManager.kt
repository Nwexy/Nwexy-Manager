package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences

/**
 * PreferencesManager - Uygulama tercihleri yönetimi
 * Tema, renk, dil gibi ayarları SharedPreferences ile kalıcı olarak saklar
 */
class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "nwex_manager_prefs"

        // Theme
        private const val KEY_THEME = "theme"
        const val THEME_DARK = "dark"
        const val THEME_LIGHT = "light"
        const val THEME_NEON = "neon"

        // Colors
        private const val KEY_TEXT_COLOR = "text_color"
        private const val KEY_BG_COLOR = "bg_color"
        private const val KEY_CUSTOM_COLORS_ENABLED = "custom_colors_enabled"

        // Language
        private const val KEY_LANGUAGE = "language"
        const val LANG_TR = "tr"
        const val LANG_EN = "en"
    }

    // ---- Theme ----

    fun getTheme(): String {
        return prefs.getString(KEY_THEME, THEME_DARK) ?: THEME_DARK
    }

    fun setTheme(theme: String) {
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    // ---- Custom Colors ----

    fun isCustomColorsEnabled(): Boolean {
        return prefs.getBoolean(KEY_CUSTOM_COLORS_ENABLED, false)
    }

    fun setCustomColorsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CUSTOM_COLORS_ENABLED, enabled).apply()
    }

    fun getTextColor(): Int {
        return prefs.getInt(KEY_TEXT_COLOR, -1) // -1 = default (white)
    }

    fun setTextColor(color: Int) {
        prefs.edit().putInt(KEY_TEXT_COLOR, color).apply()
        setCustomColorsEnabled(true)
    }

    fun getBgColor(): Int {
        return prefs.getInt(KEY_BG_COLOR, -16777216) // default black
    }

    fun setBgColor(color: Int) {
        prefs.edit().putInt(KEY_BG_COLOR, color).apply()
        setCustomColorsEnabled(true)
    }

    fun resetCustomColors() {
        prefs.edit()
            .remove(KEY_TEXT_COLOR)
            .remove(KEY_BG_COLOR)
            .putBoolean(KEY_CUSTOM_COLORS_ENABLED, false)
            .apply()
    }

    // ---- Language ----

    fun getLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, LANG_TR) ?: LANG_TR
    }

    fun setLanguage(language: String) {
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
    }
}
