package com.vet.histology.manager

import android.content.Context
import com.vet.histology.data.datastore.GamePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

class DailyQuestManager(
    private val context: Context,
    private val gamePrefs: GamePreferences,
    private val petManager: PetManager
) {
    companion object {
        private const val DATE_FORMAT = "yyyy-MM-dd"
    }

    data class DailyQuest(
        val id: String,
        val title: String,
        val description: String,
        val type: QuestType,
        val target: Int,
        val rewardATP: Int,
        val rewardXP: Int,
        val rewardComponent: String? = null,
        val rewardRecipe: String? = null
    )

    enum class QuestType {
        VIEW_SLIDES,
        PASS_QUIZ,
        PASS_COLLOQUIUM,
        FAVORITE_SLIDES,
        REVIEW_NOTES,
        CREATE_PART,
        EQUIP_PART
    }

    // ===== ОБНОВЛЕНО: компоненты добавлены во все основные квесты =====
    private val allQuestTemplates = listOf(
        DailyQuest(
            id = "view_5_slides",
            title = "📚 Полистай атлас",
            description = "Просмотри 5 слайдов",
            type = QuestType.VIEW_SLIDES,
            target = 5,
            rewardATP = 15,
            rewardXP = 20,
            rewardComponent = "connective_tissue"
        ),
        DailyQuest(
            id = "view_10_slides",
            title = "🔬 Любознательный",
            description = "Просмотри 10 слайдов",
            type = QuestType.VIEW_SLIDES,
            target = 10,
            rewardATP = 30,
            rewardXP = 40,
            rewardComponent = "epithelium"
        ),
        DailyQuest(
            id = "pass_quiz",
            title = "🧪 Тест-драйв",
            description = "Пройди тест на 60%+",
            type = QuestType.PASS_QUIZ,
            target = 1,
            rewardATP = 25,
            rewardXP = 30,
            rewardComponent = "bone"
        ),
        DailyQuest(
            id = "pass_quiz_perfect",
            title = "🎯 Идеальный тест",
            description = "Пройди тест на 100%",
            type = QuestType.PASS_QUIZ,
            target = 1,
            rewardATP = 50,
            rewardXP = 60,
            rewardComponent = "neural_tissue",
            rewardRecipe = "brain"
        ),
        DailyQuest(
            id = "pass_colloquium",
            title = "🎤 Коллоквиум",
            description = "Сдай коллоквиум",
            type = QuestType.PASS_COLLOQUIUM,
            target = 1,
            rewardATP = 50,
            rewardXP = 60,
            rewardComponent = "blood_vessel"
        ),
        DailyQuest(
            id = "favorite_3",
            title = "⭐ В избранное",
            description = "Добавь 3 слайда в избранное",
            type = QuestType.FAVORITE_SLIDES,
            target = 3,
            rewardATP = 20,
            rewardXP = 25,
            rewardComponent = "light_sensor"
        ),
        DailyQuest(
            id = "create_part",
            title = "🔧 Создатель",
            description = "Создай 1 часть тела",
            type = QuestType.CREATE_PART,
            target = 1,
            rewardATP = 40,
            rewardXP = 50,
            rewardComponent = "blood"
        ),
        DailyQuest(
            id = "create_3_parts",
            title = "🏗️ Мастер-строитель",
            description = "Создай 3 части тела",
            type = QuestType.CREATE_PART,
            target = 3,
            rewardATP = 60,
            rewardXP = 80,
            rewardComponent = "muscle",
            rewardRecipe = "heart"
        ),
        DailyQuest(
            id = "equip_part",
            title = "👕 Экипировщик",
            description = "Экипируй 1 часть тела",
            type = QuestType.EQUIP_PART,
            target = 1,
            rewardATP = 20,
            rewardXP = 30
        ),
        DailyQuest(
            id = "equip_5_parts",
            title = "🦸 Герой экипировки",
            description = "Экипируй 5 частей тела",
            type = QuestType.EQUIP_PART,
            target = 5,
            rewardATP = 50,
            rewardXP = 70,
            rewardRecipe = "full_organism"
        )
    )

    private val _questCompleted = MutableSharedFlow<String>()
    val questCompleted: SharedFlow<String> = _questCompleted.asSharedFlow()

    suspend fun generateDailyQuests(): List<DailyQuest> {
        val today = getTodayDate()
        val lastDate = gamePrefs.getLastQuestDate().first()

        if (lastDate == today) {
            val questIds = gamePrefs.getDailyQuests().first()
            return allQuestTemplates.filter { questIds.contains(it.id) }
        }

        val shuffled = allQuestTemplates.shuffled()
        val selectedQuests = shuffled.take(3)

        gamePrefs.setDailyQuests(selectedQuests.map { it.id }.toSet())
        gamePrefs.setLastQuestDate(today)

        return selectedQuests
    }

    suspend fun getDailyQuests(): Flow<List<DailyQuest>> {
        return gamePrefs.getDailyQuests().map { questIds ->
            allQuestTemplates.filter { questIds.contains(it.id) }
        }
    }

    suspend fun getCompletedQuests(): Flow<Set<String>> {
        return gamePrefs.getCompletedQuests()
    }

    suspend fun getQuestProgress(questId: String): Flow<Int> {
        return gamePrefs.getQuestProgress(questId)
    }

    suspend fun checkQuestProgress(
        questId: String,
        action: QuestType,
        increment: Int = 1
    ) {
        val quest = allQuestTemplates.find { it.id == questId } ?: return

        val completed = getCompletedQuests().first()
        if (completed.contains(questId)) return

        val currentProgress = gamePrefs.getQuestProgress(questId).first()
        val newProgress = currentProgress + increment

        if (newProgress >= quest.target) {
            gamePrefs.markQuestCompleted(questId)
            petManager.addPetEnergy(quest.rewardATP)
            petManager.addPetExp(quest.rewardXP)

            if (quest.rewardComponent != null) {
                petManager.unlockComponent(quest.rewardComponent)
            }
            if (quest.rewardRecipe != null) {
                petManager.unlockRecipe(quest.rewardRecipe)
            }

            _questCompleted.emit(questId)
        } else {
            gamePrefs.setQuestProgress(questId, newProgress)
        }
    }

    suspend fun checkAllQuestsProgress(
        action: QuestType,
        increment: Int = 1
    ) {
        val dailyQuests = getDailyQuests().first()
        dailyQuests.forEach { quest ->
            if (quest.type == action) {
                checkQuestProgress(quest.id, action, increment)
            }
        }
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(Date())
    }
}