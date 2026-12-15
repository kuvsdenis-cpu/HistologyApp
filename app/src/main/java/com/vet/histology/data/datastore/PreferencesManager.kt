package com.vet.histology.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

class PreferencesManager(context: Context) {

    private val dataStoreProvider = DataStoreProvider(context)
    private val dataStore = dataStoreProvider.dataStore

    val theme = ThemePreferences(dataStore)
    val user = UserPreferences(dataStore)
    val progress = ProgressPreferences(dataStore)
    val quiz = QuizPreferences(dataStore)
    val achievements = AchievementPreferences(dataStore)
    val widget = WidgetPreferences(dataStore)
    val certificates = CertificatePreferences(dataStore)
    val notifications = NotificationPreferences(dataStore)  // ← ДОБАВЛЕНО

    suspend fun clearProgress() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}