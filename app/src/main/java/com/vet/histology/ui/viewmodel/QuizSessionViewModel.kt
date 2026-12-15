package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.utils.AchievementManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizSessionViewModel(
    private val prefs: PreferencesManager
) : ViewModel() {

    private val achievementManager = AchievementManager(prefs)

    private var _questions = mutableListOf<TestQuestion>()
    private val _filteredQuestions = MutableStateFlow<List<TestQuestion>>(emptyList())
    val questions: StateFlow<List<TestQuestion>> = _filteredQuestions.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<Int?>(null)
    val selectedOption: StateFlow<Int?> = _selectedOption.asStateFlow()

    private val _selectedMultiIndices = MutableStateFlow<List<Int>>(emptyList())
    val selectedMultiIndices: StateFlow<List<Int>> = _selectedMultiIndices.asStateFlow()

    private val _selectedOrderIndices = MutableStateFlow<List<Int>>(emptyList())
    val selectedOrderIndices: StateFlow<List<Int>> = _selectedOrderIndices.asStateFlow()

    private val _isAnswered = MutableStateFlow(false)
    val isAnswered: StateFlow<Boolean> = _isAnswered.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _showResult = MutableStateFlow(false)
    val showResult: StateFlow<Boolean> = _showResult.asStateFlow()

    private val _userAnswers = MutableStateFlow<Map<Int, Any>>(emptyMap())
    val userAnswers: StateFlow<Map<Int, Any>> = _userAnswers.asStateFlow()

    fun startQuiz(questions: List<TestQuestion>) {
        _questions = questions.shuffled().toMutableList()
        _filteredQuestions.value = _questions
        resetQuiz()
        // Инициализируем порядок для первого вопроса, если он ORDER
        val firstQuestion = _filteredQuestions.value.getOrNull(0)
        if (firstQuestion?.type == "order") {
            _selectedOrderIndices.value = firstQuestion.options.indices.toList()
        }
    }

    fun selectOption(index: Int) {
        if (_isAnswered.value) return
        val currentQuestion = _filteredQuestions.value.getOrNull(_currentIndex.value) ?: return
        when (currentQuestion.type) {
            "identification", "single" -> {
                _selectedOption.value = index
                _isAnswered.value = true
                if (index == currentQuestion.correctIndex) {
                    _score.value += 1
                }
                updateUserAnswers(_currentIndex.value, index)
            }
            "multi" -> {
                val currentMulti = _selectedMultiIndices.value.toMutableList()
                if (currentMulti.contains(index)) {
                    currentMulti.remove(index)
                } else {
                    currentMulti.add(index)
                }
                _selectedMultiIndices.value = currentMulti
                // не устанавливаем isAnswered = true до подтверждения
            }
            "order" -> { /* обрабатывается отдельно */ }
        }
    }

    fun confirmMultiAnswer() {
        if (_isAnswered.value) return
        val currentQuestion = _filteredQuestions.value.getOrNull(_currentIndex.value) ?: return
        if (currentQuestion.type != "multi") return
        _isAnswered.value = true
        val selected = _selectedMultiIndices.value
        // Сравниваем как множества (порядок не важен)
        if (selected.toSet() == currentQuestion.correctIndices.toSet()) {
            _score.value += 1
        }
        updateUserAnswers(_currentIndex.value, selected)
    }

    fun updateOrderIndices(newOrder: List<Int>) {
        _selectedOrderIndices.value = newOrder
    }

    fun confirmOrderAnswer() {
        if (_isAnswered.value) return
        val currentQuestion = _filteredQuestions.value.getOrNull(_currentIndex.value) ?: return
        if (currentQuestion.type != "order") return
        _isAnswered.value = true
        val order = _selectedOrderIndices.value
        if (order == currentQuestion.correctIndices) {
            _score.value += 1
        }
        updateUserAnswers(_currentIndex.value, order)
    }

    private fun updateUserAnswers(key: Int, value: Any) {
        val newMap = _userAnswers.value.toMutableMap()
        newMap[key] = value
        _userAnswers.value = newMap
    }

    fun nextQuestion() {
        val currentQuestions = _filteredQuestions.value
        if (_currentIndex.value < currentQuestions.size - 1) {
            _currentIndex.value += 1
            resetCurrentQuestionState()
            // Инициализация порядка для ORDER вопроса
            val question = currentQuestions[_currentIndex.value]
            if (question.type == "order") {
                _selectedOrderIndices.value = question.options.indices.toList()
            }
        }
    }

    private fun resetCurrentQuestionState() {
        _selectedOption.value = null
        _selectedMultiIndices.value = emptyList()
        _selectedOrderIndices.value = emptyList()
        _isAnswered.value = false
    }

    fun finishQuiz() {
        viewModelScope.launch {
            try {
                val currentQuestions = _filteredQuestions.value
                if (currentQuestions.isNotEmpty()) {
                    prefs.quiz.saveQuizResult(_score.value, currentQuestions.size)
                    prefs.quiz.saveTestResultToHistory(_score.value, currentQuestions.size)
                    achievementManager.checkQuizCompleted(_score.value, currentQuestions.size)
                }
            } catch (e: Exception) {
                // Обработка ошибок
            } finally {
                _showResult.value = true
            }
        }
    }

    fun resetQuiz() {
        _currentIndex.value = 0
        _score.value = 0
        _showResult.value = false
        _userAnswers.value = emptyMap()
        resetCurrentQuestionState()
    }

    fun restartQuiz() {
        resetQuiz()
        _questions.shuffle()
        _filteredQuestions.value = _questions
        // Инициализация порядка для первого вопроса
        val firstQuestion = _filteredQuestions.value.getOrNull(0)
        if (firstQuestion?.type == "order") {
            _selectedOrderIndices.value = firstQuestion.options.indices.toList()
        }
    }

    fun getCurrentQuestion(): TestQuestion? {
        return _filteredQuestions.value.getOrNull(_currentIndex.value)
    }

    fun isLastQuestion(): Boolean {
        return _currentIndex.value == _filteredQuestions.value.size - 1
    }

    fun getTotalQuestions(): Int = _filteredQuestions.value.size

    class Factory(
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuizSessionViewModel(prefs) as T
        }
    }
}