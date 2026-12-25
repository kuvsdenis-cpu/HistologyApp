package com.vet.histology.manager

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vet.histology.data.model.Achievement
import com.vet.histology.data.model.AchievementRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.achievementStore by preferencesDataStore(name = "achievements")

class AchievementManager(private val context: Context) {

    private val _newAchievement = MutableSharedFlow<Achievement>()
    val newAchievement: SharedFlow<Achievement> = _newAchievement.asSharedFlow()

    private val unlockedKey = stringSetPreferencesKey("unlocked_achievements")
    private fun progressKey(id: String) = intPreferencesKey("progress_$id")

    fun getUnlockedIds(): Flow<Set<String>> =
        context.achievementStore.data.map { it[unlockedKey] ?: emptySet() }

    fun getProgress(id: String): Flow<Int> =
        context.achievementStore.data.map { it[progressKey(id)] ?: 0 }

    suspend fun incrementProgress(id: String, by: Int = 1) {
        val achievement = AchievementRegistry.getById(id) ?: return
        context.achievementStore.edit { prefs ->
            val cur = prefs[progressKey(id)] ?: 0
            val new = cur + by
            prefs[progressKey(id)] = new
            if (achievement.isUnlocked(new)) {
                val unlocked = prefs[unlockedKey] ?: emptySet()
                if (!unlocked.contains(id)) {
                    prefs[unlockedKey] = unlocked + id
                    _newAchievement.emit(achievement)
                }
            }
        }
        checkMetaAchievements()
    }

    suspend fun setProgress(id: String, value: Int) {
        val achievement = AchievementRegistry.getById(id) ?: return
        context.achievementStore.edit { prefs ->
            prefs[progressKey(id)] = value
            if (achievement.isUnlocked(value)) {
                val unlocked = prefs[unlockedKey] ?: emptySet()
                if (!unlocked.contains(id)) {
                    prefs[unlockedKey] = unlocked + id
                    _newAchievement.emit(achievement)
                }
            }
        }
        checkMetaAchievements()
    }

    suspend fun setMaxProgress(id: String, value: Int) {
        context.achievementStore.edit { prefs ->
            val cur = prefs[progressKey(id)] ?: 0
            if (value > cur) prefs[progressKey(id)] = value
        }
    }

    private suspend fun checkMetaAchievements() {
        val unlocked = context.achievementStore.data.first()[unlockedKey] ?: emptySet()
        val count = unlocked.size
        if (count >= 10) setProgress("gn_collector", count)
        if (count >= 20) setProgress("gn_expert", count)
        val totalNonMeta = AchievementRegistry.ALL.count { it.id != "gn_master" }
        if (count >= totalNonMeta) setProgress("gn_master", count)
    }

    suspend fun reset() {
        context.achievementStore.edit { it.clear() }
    }
}
