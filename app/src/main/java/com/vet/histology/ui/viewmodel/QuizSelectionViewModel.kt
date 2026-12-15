package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.model.Subsection
import com.vet.histology.data.repository.AtlasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizSelectionViewModel(
    private val atlasRepository: AtlasRepository
) : ViewModel() {

    private val _availableSections = MutableStateFlow<List<String>>(emptyList())
    val availableSections: StateFlow<List<String>> = _availableSections.asStateFlow()

    private val _availableDifficulties = MutableStateFlow<List<String>>(emptyList())
    val availableDifficulties: StateFlow<List<String>> = _availableDifficulties.asStateFlow()

    private val _availableSubsections = MutableStateFlow<List<Subsection>>(emptyList())
    val availableSubsections: StateFlow<List<Subsection>> = _availableSubsections.asStateFlow()

    private val _selectedSectionId = MutableStateFlow<String?>(null)
    val selectedSectionId: StateFlow<String?> = _selectedSectionId.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<String?>(null)
    val selectedDifficulty: StateFlow<String?> = _selectedDifficulty.asStateFlow()

    private val _selectedSubsectionId = MutableStateFlow<String?>(null)
    val selectedSubsectionId: StateFlow<String?> = _selectedSubsectionId.asStateFlow()

    init {
        viewModelScope.launch {
            atlasRepository.sections.collect { sections ->
                _availableSections.value = sections.map { it.id }
            }
        }
        _availableDifficulties.value = listOf("easy", "medium", "hard")
    }

    fun selectSection(sectionId: String?) {
        _selectedSectionId.value = sectionId
        // При выборе раздела загружаем его подразделы
        if (sectionId != null) {
            viewModelScope.launch {
                val sections = atlasRepository.sections.value
                val section = sections.find { it.id == sectionId }
                _availableSubsections.value = section?.subsections ?: emptyList()
            }
        } else {
            _availableSubsections.value = emptyList()
        }
    }

    fun selectDifficulty(difficulty: String?) {
        _selectedDifficulty.value = difficulty
    }

    fun selectSubsection(subsectionId: String?) {
        _selectedSubsectionId.value = subsectionId
    }

    fun resetSelection() {
        _selectedSectionId.value = null
        _selectedDifficulty.value = null
        _selectedSubsectionId.value = null
        _availableSubsections.value = emptyList()
    }

    fun isSectionReady(): Boolean {
        return _selectedSectionId.value != null
    }

    class Factory(
        private val atlasRepository: AtlasRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuizSelectionViewModel(atlasRepository) as T
        }
    }
}