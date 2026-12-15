package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ProgressPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val FAVORITES_KEY = stringSetPreferencesKey("favorites")
        private val VIEWED_SLIDES_KEY = stringSetPreferencesKey("viewed_slides")
        private val NOTES_KEY = stringPreferencesKey("notes")
        private val USER_IMAGES_KEY = stringPreferencesKey("user_images")
        private val USER_VIDEOS_KEY = stringPreferencesKey("user_videos")
        private val SEARCH_HISTORY_KEY = stringPreferencesKey("search_history")
        private val VIDEO_POSITION_KEY = stringPreferencesKey("video_positions")
        private val gson = Gson()
    }

    // ===== ИЗБРАННОЕ =====
    fun getFavoritesFlow(): Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[FAVORITES_KEY] ?: emptySet()
    }

    suspend fun toggleFavorite(slideId: String) {
        dataStore.edit { prefs ->
            val current = prefs[FAVORITES_KEY] ?: emptySet()
            if (current.contains(slideId)) {
                prefs[FAVORITES_KEY] = current - slideId
            } else {
                prefs[FAVORITES_KEY] = current + slideId
            }
        }
    }

    suspend fun isFavorite(slideId: String): Boolean {
        return dataStore.data.map { prefs ->
            prefs[FAVORITES_KEY]?.contains(slideId) ?: false
        }.first()
    }

    // ===== ПРОСМОТРЕННЫЕ СЛАЙДЫ =====
    fun getViewedSlidesFlow(): Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[VIEWED_SLIDES_KEY] ?: emptySet()
    }

    suspend fun markSlideViewed(slideId: String) {
        dataStore.edit { prefs ->
            val current = prefs[VIEWED_SLIDES_KEY] ?: emptySet()
            prefs[VIEWED_SLIDES_KEY] = current + slideId
        }
    }

    // ===== ЗАМЕТКИ =====
    @Suppress("UNCHECKED_CAST")
    suspend fun getAllNotes(): Map<String, String> {
        val json = dataStore.data.map { prefs ->
            prefs[NOTES_KEY] ?: "{}"
        }.first()
        return try {
            gson.fromJson(json, Map::class.java) as Map<String, String>
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun saveNote(slideId: String, note: String) {
        val currentNotes = getAllNotes().toMutableMap()
        if (note.isBlank()) {
            currentNotes.remove(slideId)
        } else {
            currentNotes[slideId] = note
        }
        val json = gson.toJson(currentNotes)
        dataStore.edit { prefs ->
            prefs[NOTES_KEY] = json
        }
    }

    // ===== ПОЛЬЗОВАТЕЛЬСКИЕ ИЗОБРАЖЕНИЯ =====
    suspend fun getUserImages(slideId: String): List<String> {
        val allImages = getUserImagesMap()
        return allImages[slideId] ?: emptyList()
    }

    suspend fun addUserImage(slideId: String, imagePath: String) {
        val currentMap = getUserImagesMap().toMutableMap()
        val list = currentMap[slideId]?.toMutableList() ?: mutableListOf()
        list.add(imagePath)
        currentMap[slideId] = list
        saveUserImagesMap(currentMap)
    }

    suspend fun removeUserImage(slideId: String, imagePath: String) {
        val currentMap = getUserImagesMap().toMutableMap()
        val list = currentMap[slideId]?.toMutableList() ?: return
        list.remove(imagePath)
        if (list.isEmpty()) {
            currentMap.remove(slideId)
        } else {
            currentMap[slideId] = list
        }
        saveUserImagesMap(currentMap)
    }

    private suspend fun getUserImagesMap(): Map<String, List<String>> {
        val json = dataStore.data.map { prefs ->
            prefs[USER_IMAGES_KEY] ?: "{}"
        }.first()
        return try {
            val type = object : TypeToken<Map<String, List<String>>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private suspend fun saveUserImagesMap(map: Map<String, List<String>>) {
        val json = gson.toJson(map)
        dataStore.edit { prefs ->
            prefs[USER_IMAGES_KEY] = json
        }
    }

    // ===== ПОЛЬЗОВАТЕЛЬСКИЕ ВИДЕО =====
    suspend fun getUserVideos(slideId: String): List<String> {
        val allVideos = getUserVideosMap()
        return allVideos[slideId] ?: emptyList()
    }

    suspend fun addUserVideo(slideId: String, videoPath: String) {
        val currentMap = getUserVideosMap().toMutableMap()
        val list = currentMap[slideId]?.toMutableList() ?: mutableListOf()
        list.add(videoPath)
        currentMap[slideId] = list
        saveUserVideosMap(currentMap)
    }

    suspend fun removeUserVideo(slideId: String, videoPath: String) {
        val currentMap = getUserVideosMap().toMutableMap()
        val list = currentMap[slideId]?.toMutableList() ?: return
        list.remove(videoPath)
        if (list.isEmpty()) {
            currentMap.remove(slideId)
        } else {
            currentMap[slideId] = list
        }
        saveUserVideosMap(currentMap)
    }

    private suspend fun getUserVideosMap(): Map<String, List<String>> {
        val json = dataStore.data.map { prefs ->
            prefs[USER_VIDEOS_KEY] ?: "{}"
        }.first()
        return try {
            val type = object : TypeToken<Map<String, List<String>>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private suspend fun saveUserVideosMap(map: Map<String, List<String>>) {
        val json = gson.toJson(map)
        dataStore.edit { prefs ->
            prefs[USER_VIDEOS_KEY] = json
        }
    }

    // ===== ВИДЕО ПОЗИЦИЯ =====
    suspend fun saveVideoPosition(slideId: String, position: Long) {
        val currentMap = getVideoPositionsMap().toMutableMap()
        currentMap[slideId] = position
        val json = gson.toJson(currentMap)
        dataStore.edit { prefs ->
            prefs[VIDEO_POSITION_KEY] = json
        }
    }

    suspend fun getVideoPosition(slideId: String): Long {
        val map = getVideoPositionsMap()
        return map[slideId] ?: 0L
    }

    private suspend fun getVideoPositionsMap(): Map<String, Long> {
        val json = dataStore.data.map { prefs ->
            prefs[VIDEO_POSITION_KEY] ?: "{}"
        }.first()
        return try {
            val type = object : TypeToken<Map<String, Long>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    // ===== ИСТОРИЯ ПОИСКА =====
    fun getSearchHistoryFlow(): Flow<List<String>> = dataStore.data.map { prefs ->
        val json = prefs[SEARCH_HISTORY_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun addSearchQuery(query: String) {
        if (query.isBlank()) return
        val current = dataStore.data.map { prefs ->
            val json = prefs[SEARCH_HISTORY_KEY] ?: "[]"
            try {
                val type = object : TypeToken<List<String>>() {}.type
                gson.fromJson<List<String>>(json, type)
            } catch (_: Exception) {
                emptyList()
            }
        }.first()

        val updated = current.filter { it != query }.toMutableList()
        updated.add(0, query)
        if (updated.size > 10) {
            updated.removeAt(updated.lastIndex)
        }
        val json = gson.toJson(updated)
        dataStore.edit { prefs ->
            prefs[SEARCH_HISTORY_KEY] = json
        }
    }

    suspend fun clearSearchHistory() {
        dataStore.edit { prefs ->
            prefs.remove(SEARCH_HISTORY_KEY)
        }
    }

    // ===== ОЧИСТКА ДАННЫХ =====
    suspend fun clearViewedSlides() {
        dataStore.edit { prefs ->
            prefs.remove(VIEWED_SLIDES_KEY)
        }
    }

    suspend fun clearFavorites() {
        dataStore.edit { prefs ->
            prefs.remove(FAVORITES_KEY)
        }
    }

    suspend fun clearNotes() {
        dataStore.edit { prefs ->
            prefs.remove(NOTES_KEY)
        }
    }
}