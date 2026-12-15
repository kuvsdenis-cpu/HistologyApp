package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NameInputViewModel(
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.user.getUserNameFlow().collect { name ->
                _userName.value = name
            }
        }
    }

    fun updateUserName(name: String) {
        _userName.value = name
    }

    fun saveUserName() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                if (_userName.value.isBlank()) {
                    _error.value = "Имя не может быть пустым"
                    return@launch
                }
                prefs.user.saveUserName(_userName.value)
                prefs.user.setFirstLaunchComplete()
                _saved.value = true
            } catch (e: Exception) {
                _error.value = "Ошибка сохранения: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    class Factory(
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NameInputViewModel(prefs) as T
        }
    }
}