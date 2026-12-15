package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.VetApplication
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.data.model.TheoryQuestion
import com.vet.histology.data.repository.QuizRepository
import com.vet.histology.ui.common.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class QuizDataViewModel(
    private val quizRepository: QuizRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _loadState = MutableStateFlow<LoadState<Unit>>(LoadState.Loading)
    val loadState: StateFlow<LoadState<Unit>> = _loadState.asStateFlow()

    private val _allQuestions = MutableStateFlow<List<TestQuestion>>(emptyList())
    val allQuestions: StateFlow<List<TestQuestion>> = _allQuestions.asStateFlow()

    private var _cachedTheoryQuestions: List<TheoryQuestion>? = null

    init {
        // Подписываемся на изменения разделов, чтобы автоматически перезагружать вопросы
        viewModelScope.launch {
            VetApplication.atlasRepository.sections.collect { sections ->
                if (sections.isNotEmpty()) {
                    // Данные разделов загружены – обновляем вопросы
                    loadData()
                }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _loadState.value = LoadState.Loading
            try {
                val cached = prefs.quiz.getCachedQuestions()
                if (cached != null && cached.isNotEmpty()) {
                    _allQuestions.value = cached
                    _loadState.value = LoadState.Success(Unit)
                    return@launch
                }

                val theory = quizRepository.loadTheoryQuestions()
                _cachedTheoryQuestions = theory

                val sections = VetApplication.atlasRepository.sections.value
                if (sections.isEmpty()) {
                    _loadState.value = LoadState.Error("Нет данных о разделах")
                    return@launch
                }

                val generated = quizRepository.generateAllQuestions(sections, theory)
                if (generated.isNotEmpty()) {
                    _allQuestions.value = generated
                    prefs.quiz.saveCachedQuestions(generated)
                    _loadState.value = LoadState.Success(Unit)
                } else {
                    _loadState.value = LoadState.Error("Не удалось сгенерировать вопросы")
                }
            } catch (e: Exception) {
                _loadState.value = LoadState.Error(e.message ?: "Ошибка загрузки")
            }
        }
    }

    fun retryLoading() {
        loadData()
    }

    class Factory(
        private val quizRepository: QuizRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuizDataViewModel(quizRepository, prefs) as T
        }
    }
}