package com.vet.histology.sync

import android.util.Log
import com.google.gson.reflect.TypeToken
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.auth.AuthManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SyncManager(
    private val prefs: PreferencesManager,
    private val dataSyncClient: DataSyncClient,
    private val authManager: AuthManager,
    private val coroutineScope: CoroutineScope
) {
    companion object {
        private const val PATH_PROGRESS = "HistoMentor/progress"
        private const val PATH_FAVORITES = "HistoMentor/favorites"
        private const val PATH_NOTES = "HistoMentor/notes"
        private const val PATH_ACHIEVEMENTS = "histojourney/achievements"
    }

    suspend fun loadFromCloud() {
        try {
            val progress = dataSyncClient.loadData(PATH_PROGRESS, object : TypeToken<Set<String>>() {})
            progress?.let {
                it.forEach { slideId ->
                    prefs.progress.markSlideViewed(slideId)
                }
            }

            val favorites = dataSyncClient.loadData(PATH_FAVORITES, object : TypeToken<Set<String>>() {})
            favorites?.let {
                it.forEach { slideId ->
                    if (!prefs.progress.isFavorite(slideId)) {
                        prefs.progress.toggleFavorite(slideId)
                    }
                }
            }

            val notes = dataSyncClient.loadData(PATH_NOTES, object : TypeToken<Map<String, String>>() {})
            notes?.let {
                it.forEach { (slideId, note) ->
                    prefs.progress.saveNote(slideId, note)
                }
            }

            val achievements = dataSyncClient.loadData(PATH_ACHIEVEMENTS, object : TypeToken<Set<String>>() {})
            achievements?.let {
                it.forEach { achId ->
                    prefs.achievements.unlockAchievement(achId)
                }
            }

            Log.d("SyncManager", "Загрузка из облака завершена")
        } catch (e: Exception) {
            Log.e("SyncManager", "Ошибка загрузки", e)
        }
    }

    suspend fun saveToCloud() {
        try {
            val progress = prefs.progress.getViewedSlidesFlow().first()
            dataSyncClient.saveData(PATH_PROGRESS, progress)

            val favorites = prefs.progress.getFavoritesFlow().first()
            dataSyncClient.saveData(PATH_FAVORITES, favorites)

            val notes = prefs.progress.getAllNotes()
            dataSyncClient.saveData(PATH_NOTES, notes)

            val achievements = prefs.achievements.getAchievementsFlow().first()
            dataSyncClient.saveData(PATH_ACHIEVEMENTS, achievements)

            Log.d("SyncManager", "Сохранение в облако завершено")
        } catch (e: Exception) {
            Log.e("SyncManager", "Ошибка сохранения", e)
        }
    }

    fun startSync() {
        if (!authManager.isLoggedIn()) {
            Log.d("SyncManager", "Пользователь не авторизован, синхронизация отключена")
            return
        }
        coroutineScope.launch(Dispatchers.IO) {
            try {
                loadFromCloud()
                saveToCloud()
                Log.d("SyncManager", "Синхронизация завершена")
            } catch (e: Exception) {
                Log.e("SyncManager", "Ошибка синхронизации", e)
            }
        }
    }

    fun syncOnChange() {
        if (!authManager.isLoggedIn()) return
        coroutineScope.launch(Dispatchers.IO) {
            try {
                saveToCloud()
                Log.d("SyncManager", "Изменения сохранены в облако")
            } catch (e: Exception) {
                Log.e("SyncManager", "Ошибка сохранения изменений", e)
            }
        }
    }
}