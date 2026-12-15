package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AchievementPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val ACHIEVEMENTS_KEY = stringSetPreferencesKey("achievements")
    }

    fun getAchievementsFlow(): Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[ACHIEVEMENTS_KEY] ?: emptySet()
    }

    suspend fun unlockAchievement(achievementId: String): Boolean {
        var unlocked = false
        dataStore.edit { prefs ->
            val current = prefs[ACHIEVEMENTS_KEY] ?: emptySet()
            if (!current.contains(achievementId)) {
                prefs[ACHIEVEMENTS_KEY] = current + achievementId
                unlocked = true
            }
        }
        return unlocked
    }
}