package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class UserPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val IS_FIRST_LAUNCH_KEY = booleanPreferencesKey("is_first_launch")
    }

    fun getUserNameFlow(): Flow<String> = dataStore.data.map { prefs ->
        prefs[USER_NAME_KEY] ?: ""
    }

    suspend fun getUserName(): String {
        return dataStore.data.map { prefs ->
            prefs[USER_NAME_KEY] ?: ""
        }.first()
    }

    suspend fun saveUserName(name: String) {
        dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = name
        }
    }

    suspend fun setFirstLaunchComplete() {
        dataStore.edit { prefs ->
            prefs[IS_FIRST_LAUNCH_KEY] = false
        }
    }

    fun isFirstLaunchFlow(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[IS_FIRST_LAUNCH_KEY] ?: true
    }
}