package com.vet.histology.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "histopet_preferences")

class GamePreferences(private val context: Context) {
    private val dataStore: DataStore<Preferences> = context.dataStore

    companion object {
        private val PET_NAME = stringPreferencesKey("pet_name")
        private const val DEFAULT_PET_NAME = "Клеточка"
        private val PET_STAGE = intPreferencesKey("pet_stage")
        private const val DEFAULT_PET_STAGE = 1
        private val PET_EXP = intPreferencesKey("pet_exp")
        private val PET_ENERGY = intPreferencesKey("pet_energy")
        private const val DEFAULT_PET_ENERGY = 100
        private val PET_MAX_ENERGY = intPreferencesKey("pet_max_energy")
        private const val DEFAULT_PET_MAX_ENERGY = 200
        // ===== НОВОЕ: ЕДА =====
        private val PET_FOOD = intPreferencesKey("pet_food")
        private const val DEFAULT_PET_FOOD = 3
        const val MAX_PET_FOOD = 10
        // ===== НОВОЕ: ПЕРСИСТЕНТНЫЙ АНТИ-ФАРМ =====
        private val GAME_VIEWED_SLIDES = stringSetPreferencesKey("game_viewed_slides")
        // ===== НОВОЕ: КНИГА ОТКРЫТИЙ (открытые экспериментом рецепты) =====
        private val DISCOVERED_RECIPES = stringSetPreferencesKey("discovered_recipes")
        // ===== НОВОЕ: РЕГЕН ЕДЫ =====
        private val LAST_FOOD_REGEN_MS = longPreferencesKey("last_food_regen_ms")
        // ===== НОВОЕ: СЧЁТЧИКИ СТАТИСТИКИ =====
        private val TOTAL_CRAFTS = intPreferencesKey("total_crafts")
        private val TOTAL_FAILED_CRAFTS = intPreferencesKey("total_failed_crafts")
        private val UNLOCKED_COMPONENTS = stringSetPreferencesKey("unlocked_components")
        private val UNLOCKED_RECIPES = stringSetPreferencesKey("unlocked_recipes")
        private val INVENTORY = stringSetPreferencesKey("inventory")
        private val EQUIPPED_PARTS = stringSetPreferencesKey("equipped_parts")
        private val CREATED_ORGANISMS = intPreferencesKey("created_organisms")
        private val GOLDEN_SKIN_UNLOCKED = booleanPreferencesKey("golden_skin_unlocked")
        private val PRESTIGE_LEVEL = intPreferencesKey("prestige_level")
        private val DAILY_QUESTS = stringSetPreferencesKey("daily_quests")
        private val QUEST_PROGRESS = stringSetPreferencesKey("quest_progress")
        private val QUEST_COMPLETED = stringSetPreferencesKey("quest_completed")
        private val LAST_QUEST_DATE = stringPreferencesKey("last_quest_date")
        private val STREAK_COUNT = intPreferencesKey("streak_count")
        private val LAST_PLAY_DATE = stringPreferencesKey("last_play_date")
        private val WISDOM_FACTS_SHOWN = stringSetPreferencesKey("wisdom_facts_shown")
        private val WISDOM_QUESTIONS_ANSWERED = intPreferencesKey("wisdom_questions_answered")
        private val NOTIFICATION_TIME = stringPreferencesKey("notification_time")
        private const val DEFAULT_NOTIFICATION_TIME = "09:00"
        private val LAST_NOTIFICATION = stringPreferencesKey("last_notification")
    }

    // ===== ИМЯ / СТАДИЯ / ОПЫТ =====
    suspend fun setPetName(name: String) { dataStore.edit { it[PET_NAME] = name } }
    fun getPetName(): Flow<String> = dataStore.data.map { it[PET_NAME] ?: DEFAULT_PET_NAME }
    suspend fun setPetStage(stage: Int) { dataStore.edit { it[PET_STAGE] = stage.coerceIn(1, 4) } }
    fun getPetStage(): Flow<Int> = dataStore.data.map { it[PET_STAGE] ?: DEFAULT_PET_STAGE }
    suspend fun addPetExp(amount: Int): Int {
        var newExp = 0
        dataStore.edit { p -> val c = p[PET_EXP] ?: 0; newExp = c + amount; p[PET_EXP] = newExp }
        return newExp
    }
    fun getPetExp(): Flow<Int> = dataStore.data.map { it[PET_EXP] ?: 0 }

    // ===== ЭНЕРГИЯ =====
    suspend fun addPetEnergy(amount: Int) {
        dataStore.edit { p -> val c = p[PET_ENERGY] ?: 0; val m = p[PET_MAX_ENERGY] ?: 200; p[PET_ENERGY] = (c + amount).coerceAtMost(m) }
    }
    suspend fun consumePetEnergy(amount: Int): Boolean {
        var ok = false
        dataStore.edit { p -> val c = p[PET_ENERGY] ?: 0; if (c >= amount) { p[PET_ENERGY] = c - amount; ok = true } }
        return ok
    }
    suspend fun setPetMaxEnergy(max: Int) { dataStore.edit { it[PET_MAX_ENERGY] = max } }
    fun getPetEnergy(): Flow<Int> = dataStore.data.map { it[PET_ENERGY] ?: 100 }
    fun getPetMaxEnergy(): Flow<Int> = dataStore.data.map { it[PET_MAX_ENERGY] ?: 200 }

    // ===== ЕДА =====
    suspend fun addPetFood(amount: Int) {
        dataStore.edit { p -> val c = p[PET_FOOD] ?: DEFAULT_PET_FOOD; p[PET_FOOD] = (c + amount).coerceIn(0, MAX_PET_FOOD) }
    }
    suspend fun consumePetFood(amount: Int): Boolean {
        var ok = false
        dataStore.edit { p -> val c = p[PET_FOOD] ?: DEFAULT_PET_FOOD; if (c >= amount) { p[PET_FOOD] = c - amount; ok = true } }
        return ok
    }
    fun getPetFood(): Flow<Int> = dataStore.data.map { it[PET_FOOD] ?: DEFAULT_PET_FOOD }

    // ===== РЕГЕН ЕДЫ (timestamp) =====
    suspend fun setLastFoodRegenMs(ms: Long) { dataStore.edit { it[LAST_FOOD_REGEN_MS] = ms } }
    fun getLastFoodRegenMs(): Flow<Long> = dataStore.data.map { it[LAST_FOOD_REGEN_MS] ?: 0L }

    // ===== ПЕРСИСТЕНТНЫЙ АНТИ-ФАРМ =====
    suspend fun markGameSlideViewed(slideId: String): Boolean {
        var isNew = false
        dataStore.edit { p ->
            val c = p[GAME_VIEWED_SLIDES]?.toMutableSet() ?: mutableSetOf()
            if (!c.contains(slideId)) { c.add(slideId); p[GAME_VIEWED_SLIDES] = c; isNew = true }
        }
        return isNew
    }
    fun getGameViewedSlides(): Flow<Set<String>> = dataStore.data.map { it[GAME_VIEWED_SLIDES] ?: emptySet() }

    // ===== КНИГА ОТКРЫТИЙ =====
    suspend fun markRecipeDiscovered(recipeId: String): Boolean {
        var isNew = false
        dataStore.edit { p ->
            val c = p[DISCOVERED_RECIPES]?.toMutableSet() ?: mutableSetOf()
            if (!c.contains(recipeId)) { c.add(recipeId); p[DISCOVERED_RECIPES] = c; isNew = true }
        }
        return isNew
    }
    fun getDiscoveredRecipes(): Flow<Set<String>> = dataStore.data.map { it[DISCOVERED_RECIPES] ?: emptySet() }

    // ===== СТАТИСТИКА КРАФТА =====
    suspend fun incrementCrafts() { dataStore.edit { p -> p[TOTAL_CRAFTS] = (p[TOTAL_CRAFTS] ?: 0) + 1 } }
    suspend fun incrementFailedCrafts() { dataStore.edit { p -> p[TOTAL_FAILED_CRAFTS] = (p[TOTAL_FAILED_CRAFTS] ?: 0) + 1 } }
    fun getTotalCrafts(): Flow<Int> = dataStore.data.map { it[TOTAL_CRAFTS] ?: 0 }
    fun getTotalFailedCrafts(): Flow<Int> = dataStore.data.map { it[TOTAL_FAILED_CRAFTS] ?: 0 }

    // ===== КОМПОНЕНТЫ =====
    suspend fun unlockComponent(id: String) {
        dataStore.edit { p -> val c = p[UNLOCKED_COMPONENTS]?.toMutableSet() ?: mutableSetOf(); c.add(id); p[UNLOCKED_COMPONENTS] = c }
    }
    fun isComponentUnlocked(id: String): Flow<Boolean> = dataStore.data.map { it[UNLOCKED_COMPONENTS]?.contains(id) ?: false }
    fun getUnlockedComponents(): Flow<Set<String>> = dataStore.data.map { it[UNLOCKED_COMPONENTS] ?: emptySet() }

    // ===== РЕЦЕПТЫ (разблокировка для возможности крафта) =====
    suspend fun unlockRecipe(id: String) {
        dataStore.edit { p -> val c = p[UNLOCKED_RECIPES]?.toMutableSet() ?: mutableSetOf(); c.add(id); p[UNLOCKED_RECIPES] = c }
    }
    fun isRecipeUnlocked(id: String): Flow<Boolean> = dataStore.data.map { it[UNLOCKED_RECIPES]?.contains(id) ?: false }
    fun getUnlockedRecipes(): Flow<Set<String>> = dataStore.data.map { it[UNLOCKED_RECIPES] ?: emptySet() }

    // ===== ИНВЕНТАРЬ (безопасный) =====
    suspend fun addToInventory(partId: String, count: Int = 1) {
        dataStore.edit { p ->
            val c = p[INVENTORY]?.toMutableSet() ?: mutableSetOf()
            val e = c.find { it.startsWith("$partId:") }
            if (e != null) { c.remove(e); val old = e.substringAfter(":").toIntOrNull() ?: 0; c.add("$partId:${old + count}") }
            else c.add("$partId:$count")
            p[INVENTORY] = c
        }
    }
    suspend fun removeFromInventory(partId: String, count: Int = 1): Boolean {
        var ok = false
        dataStore.edit { p ->
            val c = p[INVENTORY]?.toMutableSet() ?: mutableSetOf()
            val e = c.find { it.startsWith("$partId:") }
            if (e != null) { val old = e.substringAfter(":").toIntOrNull() ?: 0; if (old >= count) { c.remove(e); val n = old - count; if (n > 0) c.add("$partId:$n"); ok = true } }
            p[INVENTORY] = c
        }
        return ok
    }
    fun getInventory(): Flow<Map<String, Int>> = dataStore.data.map { p ->
        (p[INVENTORY] ?: emptySet()).mapNotNull { val parts = it.split(":"); if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null }.toMap()
    }
    fun getPartCount(partId: String): Flow<Int> = dataStore.data.map { p ->
        (p[INVENTORY] ?: emptySet()).find { it.startsWith("$partId:") }?.substringAfter(":")?.toIntOrNull() ?: 0
    }

    // ===== ЭКИПИРОВКА =====
    suspend fun equipPart(id: String) { dataStore.edit { p -> val c = p[EQUIPPED_PARTS]?.toMutableSet() ?: mutableSetOf(); c.add(id); p[EQUIPPED_PARTS] = c } }
    suspend fun unequipPart(id: String) { dataStore.edit { p -> val c = p[EQUIPPED_PARTS]?.toMutableSet() ?: mutableSetOf(); c.remove(id); p[EQUIPPED_PARTS] = c } }
    fun getEquippedParts(): Flow<Set<String>> = dataStore.data.map { it[EQUIPPED_PARTS] ?: emptySet() }
    fun isPartEquipped(id: String): Flow<Boolean> = dataStore.data.map { it[EQUIPPED_PARTS]?.contains(id) ?: false }

    // ===== ОРГАНИЗМЫ / СКИН / ПРЕСТИЖ =====
    suspend fun incrementCreatedOrganisms() { dataStore.edit { p -> p[CREATED_ORGANISMS] = (p[CREATED_ORGANISMS] ?: 0) + 1 } }
    fun getCreatedOrganisms(): Flow<Int> = dataStore.data.map { it[CREATED_ORGANISMS] ?: 0 }
    suspend fun setGoldenSkinUnlocked(u: Boolean) { dataStore.edit { it[GOLDEN_SKIN_UNLOCKED] = u } }
    fun isGoldenSkinUnlocked(): Flow<Boolean> = dataStore.data.map { it[GOLDEN_SKIN_UNLOCKED] ?: false }
    suspend fun incrementPrestigeLevel() { dataStore.edit { p -> p[PRESTIGE_LEVEL] = (p[PRESTIGE_LEVEL] ?: 0) + 1 } }
    fun getPrestigeLevel(): Flow<Int> = dataStore.data.map { it[PRESTIGE_LEVEL] ?: 0 }

    // ===== КВЕСТЫ =====
    suspend fun setDailyQuests(ids: Set<String>) { dataStore.edit { it[DAILY_QUESTS] = ids } }
    fun getDailyQuests(): Flow<Set<String>> = dataStore.data.map { it[DAILY_QUESTS] ?: emptySet() }
    suspend fun setQuestProgress(id: String, progress: Int) {
        dataStore.edit { p -> val c = p[QUEST_PROGRESS]?.toMutableSet() ?: mutableSetOf(); c.removeAll { it.startsWith("$id:") }; c.add("$id:$progress"); p[QUEST_PROGRESS] = c }
    }
    fun getQuestProgress(id: String): Flow<Int> = dataStore.data.map { p -> (p[QUEST_PROGRESS] ?: emptySet()).find { it.startsWith("$id:") }?.substringAfter(":")?.toIntOrNull() ?: 0 }
    suspend fun markQuestCompleted(id: String) { dataStore.edit { p -> val c = p[QUEST_COMPLETED]?.toMutableSet() ?: mutableSetOf(); c.add(id); p[QUEST_COMPLETED] = c } }
    fun getCompletedQuests(): Flow<Set<String>> = dataStore.data.map { it[QUEST_COMPLETED] ?: emptySet() }
    suspend fun setLastQuestDate(d: String) { dataStore.edit { it[LAST_QUEST_DATE] = d } }
    fun getLastQuestDate(): Flow<String> = dataStore.data.map { it[LAST_QUEST_DATE] ?: "" }

    // ===== СТРИК =====
    suspend fun setStreakCount(c: Int) { dataStore.edit { it[STREAK_COUNT] = c } }
    fun getStreakCount(): Flow<Int> = dataStore.data.map { it[STREAK_COUNT] ?: 0 }
    suspend fun setLastPlayDate(d: String) { dataStore.edit { it[LAST_PLAY_DATE] = d } }
    fun getLastPlayDate(): Flow<String> = dataStore.data.map { it[LAST_PLAY_DATE] ?: "" }

    // ===== МУДРОСТЬ =====
    suspend fun markWisdomFactShown(id: String) { dataStore.edit { p -> val c = p[WISDOM_FACTS_SHOWN]?.toMutableSet() ?: mutableSetOf(); c.add(id); p[WISDOM_FACTS_SHOWN] = c } }
    fun getWisdomFactsShown(): Flow<Set<String>> = dataStore.data.map { it[WISDOM_FACTS_SHOWN] ?: emptySet() }
    suspend fun incrementWisdomQuestionsAnswered() { dataStore.edit { p -> p[WISDOM_QUESTIONS_ANSWERED] = (p[WISDOM_QUESTIONS_ANSWERED] ?: 0) + 1 } }
    fun getWisdomQuestionsAnswered(): Flow<Int> = dataStore.data.map { it[WISDOM_QUESTIONS_ANSWERED] ?: 0 }

    // ===== УВЕДОМЛЕНИЯ =====
    suspend fun setNotificationTime(t: String) { dataStore.edit { it[NOTIFICATION_TIME] = t } }
    fun getNotificationTime(): Flow<String> = dataStore.data.map { it[NOTIFICATION_TIME] ?: DEFAULT_NOTIFICATION_TIME }
    suspend fun setLastNotification(d: String) { dataStore.edit { it[LAST_NOTIFICATION] = d } }
    fun getLastNotification(): Flow<String> = dataStore.data.map { it[LAST_NOTIFICATION] ?: "" }

    // ===== СБРОС =====
    suspend fun resetAllGameData() {
        dataStore.edit { p ->
            listOf(
                PET_NAME, PET_STAGE, PET_EXP, PET_ENERGY, PET_MAX_ENERGY, PET_FOOD,
                GAME_VIEWED_SLIDES, DISCOVERED_RECIPES, LAST_FOOD_REGEN_MS, TOTAL_CRAFTS, TOTAL_FAILED_CRAFTS,
                UNLOCKED_COMPONENTS, UNLOCKED_RECIPES, INVENTORY, EQUIPPED_PARTS, CREATED_ORGANISMS,
                GOLDEN_SKIN_UNLOCKED, PRESTIGE_LEVEL, DAILY_QUESTS, QUEST_PROGRESS, QUEST_COMPLETED,
                LAST_QUEST_DATE, STREAK_COUNT, LAST_PLAY_DATE, WISDOM_FACTS_SHOWN, WISDOM_QUESTIONS_ANSWERED
            ).forEach { p.remove(it) }
        }
    }
}