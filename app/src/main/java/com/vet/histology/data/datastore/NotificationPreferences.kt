package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotificationPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val REMINDER_ENABLED_KEY = booleanPreferencesKey("reminder_enabled")
        private val ACHIEVEMENT_NOTIFICATION_ENABLED_KEY = booleanPreferencesKey("achievement_notification_enabled")
        private val UPDATE_NOTIFICATION_ENABLED_KEY = booleanPreferencesKey("update_notification_enabled")
        private val REMINDER_TIME_KEY = booleanPreferencesKey("reminder_time")
    }

    fun getReminderEnabledFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[REMINDER_ENABLED_KEY] ?: false
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[REMINDER_ENABLED_KEY] = enabled
        }
    }

    fun getAchievementNotificationEnabledFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[ACHIEVEMENT_NOTIFICATION_ENABLED_KEY] ?: true
    }

    suspend fun setAchievementNotificationEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[ACHIEVEMENT_NOTIFICATION_ENABLED_KEY] = enabled
        }
    }

    fun getUpdateNotificationEnabledFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[UPDATE_NOTIFICATION_ENABLED_KEY] ?: true
    }

    suspend fun setUpdateNotificationEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[UPDATE_NOTIFICATION_ENABLED_KEY] = enabled
        }
    }
}