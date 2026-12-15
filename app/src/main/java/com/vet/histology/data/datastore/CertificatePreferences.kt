package com.vet.histology.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CertificatePreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val CERTIFICATES_KEY = stringPreferencesKey("certificates")
        private val gson = Gson()
    }

    suspend fun saveCertificateRecord(record: CertificateRecord) {
        val list = getCertificateRecordsRaw().toMutableList()
        list.add(record)
        val json = gson.toJson(list)
        dataStore.edit { prefs ->
            prefs[CERTIFICATES_KEY] = json
        }
    }

    fun getCertificatesFlow(): Flow<List<CertificateRecord>> = dataStore.data.map { prefs ->
        val json = prefs[CERTIFICATES_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<CertificateRecord>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ===== НОВЫЙ МЕТОД: удаление сертификата по имени файла =====
    suspend fun deleteCertificateRecord(fileName: String) {
        val currentList = getCertificateRecordsRaw().toMutableList()
        val removed = currentList.removeAll { it.fileName == fileName }
        if (removed) {
            val json = gson.toJson(currentList)
            dataStore.edit { prefs ->
                prefs[CERTIFICATES_KEY] = json
            }
        }
    }

    private suspend fun getCertificateRecordsRaw(): List<CertificateRecord> {
        val json = dataStore.data.map { prefs ->
            prefs[CERTIFICATES_KEY] ?: "[]"
        }.first()
        return try {
            val type = object : TypeToken<List<CertificateRecord>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }
}