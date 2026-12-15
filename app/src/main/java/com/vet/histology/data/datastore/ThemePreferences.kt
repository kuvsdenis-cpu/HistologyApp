package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemePreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val THEME_KEY = booleanPreferencesKey("dark_theme")
        private val COLOR_SCHEME_KEY = stringPreferencesKey("color_scheme")
        private val FONT_SCALE_KEY = floatPreferencesKey("font_scale")
        private val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")
        private val VIBRATION_ENABLED_KEY = booleanPreferencesKey("vibration_enabled")
    }

    // ===== ТЁМНАЯ ТЕМА =====
    fun getThemeFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[THEME_KEY] ?: false
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        dataStore.edit { prefs ->
            prefs[THEME_KEY] = isDark
        }
    }

    // ===== ЦВЕТОВАЯ СХЕМА =====
    fun getColorSchemeFlow(): Flow<String> = dataStore.data.map { prefs ->
        prefs[COLOR_SCHEME_KEY] ?: "classic"
    }

    suspend fun setColorScheme(scheme: String) {
        dataStore.edit { prefs ->
            prefs[COLOR_SCHEME_KEY] = scheme
        }
    }

    // ===== МАСШТАБ ШРИФТА =====
    fun getFontScaleFlow(): Flow<Float> = dataStore.data.map { prefs ->
        prefs[FONT_SCALE_KEY] ?: 1.0f
    }

    suspend fun setFontScale(scale: Float) {
        dataStore.edit { prefs ->
            prefs[FONT_SCALE_KEY] = scale
        }
    }

    // ===== ЗВУК =====
    fun getSoundEnabledFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[SOUND_ENABLED_KEY] ?: true
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SOUND_ENABLED_KEY] = enabled
        }
    }

    // ===== ВИБРАЦИЯ (ВЫКЛЮЧЕНА ПО УМОЛЧАНИЮ) =====
    fun getVibrationEnabledFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[VIBRATION_ENABLED_KEY] ?: false  // <--- ИЗМЕНЕНО: true -> false
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[VIBRATION_ENABLED_KEY] = enabled
        }
    }
}