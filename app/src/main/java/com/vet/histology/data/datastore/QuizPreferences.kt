package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.utils.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class QuizPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val QUIZ_SCORE_KEY = intPreferencesKey("quiz_score")
        private val QUIZ_TOTAL_KEY = intPreferencesKey("quiz_total")
        private val COLLOQUIUM_SCORE_KEY = intPreferencesKey("colloquium_score")
        private val COLLOQUIUM_TOTAL_KEY = intPreferencesKey("colloquium_total")
        private val COLLOQUIUM_HISTORY_KEY = stringPreferencesKey("colloquium_history")
        private val TEST_HISTORY_KEY = stringPreferencesKey("test_history")
        private val CACHED_QUESTIONS_KEY = stringPreferencesKey("cached_questions")
        private val CACHE_VERSION_KEY = intPreferencesKey("cache_version")
        private const val CURRENT_CACHE_VERSION = 1

        private val gson = Gson()
    }

    suspend fun saveQuizResult(correct: Int, total: Int) {
        dataStore.edit { prefs ->
            prefs[QUIZ_SCORE_KEY] = correct
            prefs[QUIZ_TOTAL_KEY] = total
        }
    }

    suspend fun saveColloquiumResult(correct: Int, total: Int) {
        dataStore.edit { prefs ->
            prefs[COLLOQUIUM_SCORE_KEY] = correct
            prefs[COLLOQUIUM_TOTAL_KEY] = total
        }
    }

    fun getColloquiumResultFlow(): Flow<Pair<Int, Int>> = dataStore.data.map { prefs ->
        (prefs[COLLOQUIUM_SCORE_KEY] ?: 0) to (prefs[COLLOQUIUM_TOTAL_KEY] ?: 0)
    }

    suspend fun saveColloquiumResultToHistory(score: Int, total: Int) {
        val history = getColloquiumHistoryRaw().toMutableList()
        history.add(ColloquiumResult(DateUtils.getCurrentDateTime(), score, total))
        val json = gson.toJson(history)
        dataStore.edit { prefs ->
            prefs[COLLOQUIUM_HISTORY_KEY] = json
        }
    }

    fun getColloquiumHistoryFlow(): Flow<List<ColloquiumResult>> = dataStore.data.map { prefs ->
        val json = prefs[COLLOQUIUM_HISTORY_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<ColloquiumResult>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun getColloquiumHistoryRaw(): List<ColloquiumResult> {
        val json = dataStore.data.map { prefs ->
            prefs[COLLOQUIUM_HISTORY_KEY] ?: "[]"
        }.first()
        return try {
            val type = object : TypeToken<List<ColloquiumResult>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveTestResultToHistory(score: Int, total: Int) {
        val history = getTestHistoryRaw().toMutableList()
        history.add(TestResult(DateUtils.getCurrentDateTime(), score, total))
        val json = gson.toJson(history)
        dataStore.edit { prefs ->
            prefs[TEST_HISTORY_KEY] = json
        }
    }

    fun getTestHistoryFlow(): Flow<List<TestResult>> = dataStore.data.map { prefs ->
        val json = prefs[TEST_HISTORY_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<TestResult>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun getTestHistoryRaw(): List<TestResult> {
        val json = dataStore.data.map { prefs ->
            prefs[TEST_HISTORY_KEY] ?: "[]"
        }.first()
        return try {
            val type = object : TypeToken<List<TestResult>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveCachedQuestions(questions: List<TestQuestion>) {
        val json = gson.toJson(questions)
        dataStore.edit { prefs ->
            prefs[CACHED_QUESTIONS_KEY] = json
            prefs[CACHE_VERSION_KEY] = CURRENT_CACHE_VERSION
        }
    }

    suspend fun getCachedQuestions(): List<TestQuestion>? {
        val (json, version) = dataStore.data.map { prefs ->
            prefs[CACHED_QUESTIONS_KEY] to (prefs[CACHE_VERSION_KEY] ?: 0)
        }.first()
        return if (json != null && version == CURRENT_CACHE_VERSION) {
            try {
                val type = object : TypeToken<List<TestQuestion>>() {}.type
                gson.fromJson(json, type)
            } catch (_: Exception) {
                null
            }
        } else null
    }

    // ===== ОЧИСТКА ДАННЫХ =====
    suspend fun clearQuizHistory() {
        dataStore.edit { prefs ->
            prefs.remove(TEST_HISTORY_KEY)
            prefs.remove(QUIZ_SCORE_KEY)
            prefs.remove(QUIZ_TOTAL_KEY)
        }
    }

    suspend fun clearColloquiumHistory() {
        dataStore.edit { prefs ->
            prefs.remove(COLLOQUIUM_HISTORY_KEY)
            prefs.remove(COLLOQUIUM_SCORE_KEY)
            prefs.remove(COLLOQUIUM_TOTAL_KEY)
        }
    }

    suspend fun clearCachedQuestions() {
        dataStore.edit { prefs ->
            prefs.remove(CACHED_QUESTIONS_KEY)
            prefs.remove(CACHE_VERSION_KEY)
        }
    }
}