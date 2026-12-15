package com.vet.histology.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.model.Slide
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.data.repository.AtlasRepository
import com.vet.histology.utils.AchievementManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ColloquiumQuizViewModel(
    private val atlasRepository: AtlasRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val achievementManager = AchievementManager(prefs)

    private val _questions = MutableStateFlow<List<TestQuestion>>(emptyList())
    val questions: StateFlow<List<TestQuestion>> = _questions.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<Int?>(null)
    val selectedOption: StateFlow<Int?> = _selectedOption.asStateFlow()

    private val _isAnswered = MutableStateFlow(false)
    val isAnswered: StateFlow<Boolean> = _isAnswered.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _showResult = MutableStateFlow(false)
    val showResult: StateFlow<Boolean> = _showResult.asStateFlow()

    private val _userAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val userAnswers: StateFlow<Map<Int, Int>> = _userAnswers.asStateFlow()

    fun loadQuestionsForSection(sectionIds: String) {
        viewModelScope.launch {
            val ids = sectionIds.split(",")
            // Получаем все слайды из указанных разделов
            val allSlides = atlasRepository.getSlidesFromSections(ids)
            Log.d("ColloquiumGen", "Получено слайдов из разделов $ids: ${allSlides.size}")
            val generatedQuestions = generateQuestions(allSlides)
            Log.d("ColloquiumGen", "Сгенерировано вопросов: ${generatedQuestions.size}")
            _questions.value = generatedQuestions
            resetQuiz()
        }
    }

    /**
     * Генерирует identification-вопросы для каждого слайда, у которого есть изображение.
     * Варианты ответов: правильное название + 3 случайных других из этого же пула.
     */
    private fun generateQuestions(slides: List<Slide>): List<TestQuestion> {
        if (slides.isEmpty()) {
            Log.w("ColloquiumGen", "Нет слайдов для генерации вопросов")
            return emptyList()
        }

        // Отбираем только слайды, у которых есть хотя бы одно изображение
        val slidesWithImages = slides.filter { it.images.isNotEmpty() }
        if (slidesWithImages.isEmpty()) {
            Log.w("ColloquiumGen", "Нет слайдов с изображениями")
            return emptyList()
        }

        val result = mutableListOf<TestQuestion>()
        // Все названия слайдов (для формирования вариантов)
        val allTitles = slidesWithImages.map { it.title }

        // Для каждого слайда создаём вопрос
        slidesWithImages.forEachIndexed { index, slide ->
            // Берём первое изображение (можно и все, но для коллоквиума достаточно одного)
            val imageUrl = slide.images.firstOrNull()?.url
            if (imageUrl.isNullOrEmpty()) return@forEachIndexed

            // Формируем варианты: 3 случайных других + правильный
            val otherTitles = allTitles.filter { it != slide.title }.shuffled().take(3)
            val options = (otherTitles + slide.title).shuffled()

            val correctIndex = options.indexOf(slide.title)

            val question = TestQuestion(
                id = "coll_${slide.id}_id_$index",
                sectionId = slide.id, // можно оставить, но лучше использовать раздел
                question = "Какой препарат изображён на фотографии?",
                options = options,
                correctIndex = correctIndex,
                difficulty = "medium",
                slideId = slide.id,
                imageUrl = imageUrl,
                type = "identification"
            )
            Log.d("ColloquiumGen", "Создан вопрос для слайда: ${slide.title}, imageUrl=$imageUrl")
            result.add(question)
        }

        // Перемешиваем вопросы
        return result.shuffled()
    }

    fun selectOption(index: Int) {
        if (_isAnswered.value) return
        val currentQuestion = _questions.value.getOrNull(_currentIndex.value) ?: return
        _selectedOption.value = index
        _isAnswered.value = true
        if (index == currentQuestion.correctIndex) {
            _score.value += 1
        }
        updateUserAnswers(_currentIndex.value, index)
    }

    private fun updateUserAnswers(key: Int, value: Int) {
        val newMap = _userAnswers.value.toMutableMap()
        newMap[key] = value
        _userAnswers.value = newMap
    }

    fun nextQuestion() {
        if (_currentIndex.value < _questions.value.size - 1) {
            _currentIndex.value += 1
            resetCurrentQuestionState()
        }
    }

    private fun resetCurrentQuestionState() {
        _selectedOption.value = null
        _isAnswered.value = false
    }

    fun finishQuiz() {
        viewModelScope.launch {
            val currentQuestions = _questions.value
            if (currentQuestions.isNotEmpty()) {
                prefs.quiz.saveColloquiumResult(_score.value, currentQuestions.size)
                prefs.quiz.saveColloquiumResultToHistory(_score.value, currentQuestions.size)
                achievementManager.checkColloquiumCompleted(_score.value, currentQuestions.size)
            }
            _showResult.value = true
        }
    }

    fun restartQuiz() {
        resetQuiz()
        _questions.value = _questions.value.shuffled()
    }

    fun resetQuiz() {
        _currentIndex.value = 0
        _score.value = 0
        _showResult.value = false
        _userAnswers.value = emptyMap()
        resetCurrentQuestionState()
    }

    class Factory(
        private val atlasRepository: AtlasRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ColloquiumQuizViewModel(atlasRepository, prefs) as T
        }
    }
}