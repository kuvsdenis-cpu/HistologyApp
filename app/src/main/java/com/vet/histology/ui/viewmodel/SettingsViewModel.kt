package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _colorScheme = MutableStateFlow("classic")
    val colorScheme: StateFlow<String> = _colorScheme.asStateFlow()

    private val _fontScale = MutableStateFlow(1.0f)
    val fontScale: StateFlow<Float> = _fontScale.asStateFlow()

    private val _isSoundEnabled = MutableStateFlow(true)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val _isVibrationEnabled = MutableStateFlow(true)
    val isVibrationEnabled: StateFlow<Boolean> = _isVibrationEnabled.asStateFlow()

    private val _isReminderEnabled = MutableStateFlow(false)
    val isReminderEnabled: StateFlow<Boolean> = _isReminderEnabled.asStateFlow()

    private val _isAchievementNotificationEnabled = MutableStateFlow(true)
    val isAchievementNotificationEnabled: StateFlow<Boolean> = _isAchievementNotificationEnabled.asStateFlow()

    private val _isUpdateNotificationEnabled = MutableStateFlow(true)
    val isUpdateNotificationEnabled: StateFlow<Boolean> = _isUpdateNotificationEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.theme.getThemeFlow().collect { isDark ->
                _isDarkTheme.value = isDark
            }
        }
        viewModelScope.launch {
            prefs.theme.getColorSchemeFlow().collect { scheme ->
                _colorScheme.value = scheme
            }
        }
        viewModelScope.launch {
            prefs.theme.getFontScaleFlow().collect { scale ->
                _fontScale.value = scale
            }
        }
        viewModelScope.launch {
            prefs.theme.getSoundEnabledFlow().collect { enabled ->
                _isSoundEnabled.value = enabled
            }
        }
        viewModelScope.launch {
            prefs.theme.getVibrationEnabledFlow().collect { enabled ->
                _isVibrationEnabled.value = enabled
            }
        }
        viewModelScope.launch {
            prefs.notifications.getReminderEnabledFlow().collect { enabled ->
                _isReminderEnabled.value = enabled
            }
        }
        viewModelScope.launch {
            prefs.notifications.getAchievementNotificationEnabledFlow().collect { enabled ->
                _isAchievementNotificationEnabled.value = enabled
            }
        }
        viewModelScope.launch {
            prefs.notifications.getUpdateNotificationEnabledFlow().collect { enabled ->
                _isUpdateNotificationEnabled.value = enabled
            }
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            prefs.theme.setDarkTheme(isDark)
        }
    }

    fun setColorScheme(scheme: String) {
        viewModelScope.launch {
            prefs.theme.setColorScheme(scheme)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            prefs.theme.setFontScale(scale)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.theme.setSoundEnabled(enabled)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.theme.setVibrationEnabled(enabled)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.notifications.setReminderEnabled(enabled)
        }
    }

    fun setAchievementNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.notifications.setAchievementNotificationEnabled(enabled)
        }
    }

    fun setUpdateNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.notifications.setUpdateNotificationEnabled(enabled)
        }
    }

    class Factory(
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(prefs) as T
        }
    }
}