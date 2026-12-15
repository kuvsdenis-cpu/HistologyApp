package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.manager.WisdomManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WisdomViewModel(
    private val wisdomManager: WisdomManager
) : ViewModel() {

    private val _facts = MutableStateFlow<List<WisdomManager.Fact>>(emptyList())
    val facts: StateFlow<List<WisdomManager.Fact>> = _facts.asStateFlow()

    private val _currentFact = MutableStateFlow<WisdomManager.Fact?>(null)
    val currentFact: StateFlow<WisdomManager.Fact?> = _currentFact.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _answeredCount = MutableStateFlow(0)
    val answeredCount: StateFlow<Int> = _answeredCount.asStateFlow()

    private val _correctCount = MutableStateFlow(0)
    val correctCount: StateFlow<Int> = _correctCount.asStateFlow()

    init {
        loadFacts()
    }

    fun loadFacts() {
        viewModelScope.launch {
            _isLoading.value = true
            val loadedFacts = wisdomManager.loadFacts()
            _facts.value = loadedFacts
            if (loadedFacts.isNotEmpty()) {
                _currentFact.value = loadedFacts.random()
            }
            _isLoading.value = false
        }
    }

    fun nextFact() {
        val facts = _facts.value
        if (facts.isNotEmpty()) {
            val current = _currentFact.value
            var newFact = facts.random()
            while (newFact == current && facts.size > 1) {
                newFact = facts.random()
            }
            _currentFact.value = newFact
        }
    }

    fun onCorrectAnswer() {
        _correctCount.value++
        _answeredCount.value++
        viewModelScope.launch {
            wisdomManager.incrementAnsweredCount()
        }
    }

    fun onWrongAnswer() {
        _answeredCount.value++
        viewModelScope.launch {
            wisdomManager.incrementAnsweredCount()
        }
    }

    class Factory(
        private val wisdomManager: WisdomManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WisdomViewModel::class.java)) {
                return WisdomViewModel(wisdomManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}