package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WidgetPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val WIDGET_SECTION_KEY = stringPreferencesKey("widget_section")
        private val WIDGET_REFRESH_INTERVAL_KEY = intPreferencesKey("widget_refresh_interval")
    }

    fun getWidgetSectionFlow(): Flow<String?> = dataStore.data.map { prefs ->
        prefs[WIDGET_SECTION_KEY]
    }

    suspend fun saveWidgetSection(sectionId: String?) {
        dataStore.edit { prefs ->
            if (sectionId == null) {
                prefs.remove(WIDGET_SECTION_KEY)
            } else {
                prefs[WIDGET_SECTION_KEY] = sectionId
            }
        }
    }

    fun getWidgetRefreshIntervalFlow(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[WIDGET_REFRESH_INTERVAL_KEY] ?: 24
    }

    suspend fun saveWidgetRefreshInterval(hours: Int) {
        dataStore.edit { prefs ->
            prefs[WIDGET_REFRESH_INTERVAL_KEY] = hours
        }
    }
}