package com.vet.histology.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.widget.WidgetUpdateService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WidgetSettingsViewModel(
    private val prefs: PreferencesManager,
    private val appContext: Context // Application Context
) : ViewModel() {

    private val _selectedSectionId = MutableStateFlow<String?>(null)
    val selectedSectionId: StateFlow<String?> = _selectedSectionId.asStateFlow()

    private val _refreshInterval = MutableStateFlow(24)
    val refreshInterval: StateFlow<Int> = _refreshInterval.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.widget.getWidgetSectionFlow().collect { sectionId ->
                _selectedSectionId.value = sectionId
            }
        }
        viewModelScope.launch {
            prefs.widget.getWidgetRefreshIntervalFlow().collect { interval ->
                _refreshInterval.value = interval
            }
        }
    }

    fun selectSection(sectionId: String?) {
        _selectedSectionId.value = sectionId
    }

    fun selectInterval(hours: Int) {
        _refreshInterval.value = hours
    }

    fun applySettings() {
        viewModelScope.launch {
            prefs.widget.saveWidgetSection(_selectedSectionId.value)
            prefs.widget.saveWidgetRefreshInterval(_refreshInterval.value)
            WidgetUpdateService.updateWidget(appContext)
        }
    }

    class Factory(
        private val prefs: PreferencesManager,
        private val appContext: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WidgetSettingsViewModel(prefs, appContext) as T
        }
    }
}