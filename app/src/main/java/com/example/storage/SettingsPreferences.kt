package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage { EGYPTIAN_ARABIC, ENGLISH }
enum class ThemeMode { LIGHT, DARK, AUTO }
enum class ColorTheme { EMERALD, OCEAN, AMETHYST, SUNSET, ROSE, SLATE }
enum class NumberStyle { MODERN, CLASSIC, MONO, ARABIC_INDIC }

data class AppSettings(
    val language: AppLanguage = AppLanguage.EGYPTIAN_ARABIC,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val colorTheme: ColorTheme = ColorTheme.EMERALD,
    val numberStyle: NumberStyle = NumberStyle.MODERN,
    val highlightErrors: Boolean = true,
    val mistakeLimitEnabled: Boolean = true,
    val showTimer: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val totalStars: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActivityDate: String = ""
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "sudoku_settings")

class SettingsPreferences(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val NUMBER_STYLE = stringPreferencesKey("number_style")
        val HIGHLIGHT_ERRORS = booleanPreferencesKey("highlight_errors")
        val MISTAKE_LIMIT = booleanPreferencesKey("mistake_limit")
        val SHOW_TIMER = booleanPreferencesKey("show_timer")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_ACTIVITY_DATE = stringPreferencesKey("last_activity_date")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.EGYPTIAN_ARABIC,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.AUTO,
            colorTheme = prefs[Keys.COLOR_THEME]?.let { runCatching { ColorTheme.valueOf(it) }.getOrNull() }
                ?: ColorTheme.EMERALD,
            numberStyle = prefs[Keys.NUMBER_STYLE]?.let { runCatching { NumberStyle.valueOf(it) }.getOrNull() }
                ?: NumberStyle.MODERN,
            highlightErrors = prefs[Keys.HIGHLIGHT_ERRORS] ?: true,
            mistakeLimitEnabled = prefs[Keys.MISTAKE_LIMIT] ?: true,
            showTimer = prefs[Keys.SHOW_TIMER] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            lastActivityDate = prefs[Keys.LAST_ACTIVITY_DATE] ?: ""
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setColorTheme(theme: ColorTheme) {
        context.settingsDataStore.edit { it[Keys.COLOR_THEME] = theme.name }
    }

    suspend fun setNumberStyle(style: NumberStyle) {
        context.settingsDataStore.edit { it[Keys.NUMBER_STYLE] = style.name }
    }

    suspend fun setHighlightErrors(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HIGHLIGHT_ERRORS] = enabled }
    }

    suspend fun setMistakeLimitEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.MISTAKE_LIMIT] = enabled }
    }

    suspend fun setShowTimer(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_TIMER] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun recordStreakAndStars(todayDateKey: String, yesterdayDateKey: String, starsToAdd: Int) {
        context.settingsDataStore.edit { prefs ->
            val currentTotal = prefs[Keys.TOTAL_STARS] ?: 0
            prefs[Keys.TOTAL_STARS] = currentTotal + starsToAdd

            val lastDate = prefs[Keys.LAST_ACTIVITY_DATE] ?: ""
            val oldStreak = prefs[Keys.CURRENT_STREAK] ?: 0
            val newStreak = when (lastDate) {
                todayDateKey -> if (oldStreak == 0) 1 else oldStreak
                yesterdayDateKey -> oldStreak + 1
                else -> 1
            }
            prefs[Keys.CURRENT_STREAK] = newStreak
            val oldBest = prefs[Keys.BEST_STREAK] ?: 0
            if (newStreak > oldBest) {
                prefs[Keys.BEST_STREAK] = newStreak
            }
            prefs[Keys.LAST_ACTIVITY_DATE] = todayDateKey
        }
    }

    suspend fun resetProgressStats() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.TOTAL_STARS] = 0
            prefs[Keys.CURRENT_STREAK] = 0
            prefs[Keys.BEST_STREAK] = 0
            prefs[Keys.LAST_ACTIVITY_DATE] = ""
        }
    }
}
