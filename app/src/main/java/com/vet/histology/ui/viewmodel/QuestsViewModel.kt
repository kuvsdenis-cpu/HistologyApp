package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.manager.DailyQuestManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel для экрана квестов.
 * Управляет загрузкой и отображением ежедневных квестов.
 *
 * @property questManager Менеджер квестов для получения и управления данными
 */
class QuestsViewModel(
    private val questManager: DailyQuestManager
) : ViewModel() {

    /** Флаг загрузки */
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    /** Список квестов на сегодня */
    private val _quests = MutableStateFlow<List<DailyQuestManager.DailyQuest>>(emptyList())
    val quests = _quests.asStateFlow()

    /** Список выполненных квестов */
    private val _completedQuests = MutableStateFlow<Set<String>>(emptySet())
    val completedQuests = _completedQuests.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoading.value = true
            questManager.generateDailyQuests()
            _quests.value = questManager.getDailyQuests().first()
            _completedQuests.value = questManager.getCompletedQuests().first()
            _isLoading.value = false
        }
    }

    /**
     * Обновить список квестов.
     * Перегенерирует квесты на сегодня.
     */
    fun refreshQuests() {
        viewModelScope.launch {
            _isLoading.value = true
            questManager.generateDailyQuests()
            _quests.value = questManager.getDailyQuests().first()
            _completedQuests.value = questManager.getCompletedQuests().first()
            _isLoading.value = false
        }
    }

    /**
     * Фабрика для создания QuestsViewModel.
     * Используется для ручного внедрения зависимостей.
     *
     * @property questManager Менеджер квестов
     */
    class Factory(
        private val questManager: DailyQuestManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(QuestsViewModel::class.java)) {
                return QuestsViewModel(questManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}