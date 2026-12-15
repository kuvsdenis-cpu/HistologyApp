package com.vet.histology.sync

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vet.histology.auth.AuthManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DataSyncClient(
    private val authManager: AuthManager
) {
    private val baseUrl = "https://datasync.yandex.net/v1/"
    private val gson = Gson()

    private val service: DataSyncService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DataSyncService::class.java)
    }

    private suspend fun getToken(): String {
        val token = authManager.getToken()
        return "Bearer ${token ?: throw IllegalStateException("Пользователь не авторизован")}"
    }

    suspend fun <T> saveData(path: String, data: T) {
        try {
            val json = gson.toJson(data)
            val response = service.putData(path, getToken(), json)
            if (!response.isSuccessful) {
                Log.e("DataSync", "Ошибка сохранения: ${response.code()} ${response.message()}")
                throw Exception("Ошибка сохранения: ${response.code()}")
            }
            Log.d("DataSync", "Данные сохранены: $path")
        } catch (e: Exception) {
            Log.e("DataSync", "Исключение при сохранении $path", e)
            throw e
        }
    }

    suspend fun <T> loadData(path: String, typeToken: TypeToken<T>): T? {
        return try {
            val response = service.getData(path, getToken())
            if (response.isNotEmpty()) {
                gson.fromJson(response, typeToken.type)
            } else null
        } catch (e: Exception) {
            Log.e("DataSync", "Ошибка загрузки $path", e)
            null
        }
    }

    suspend fun deleteData(path: String) {
        try {
            val response = service.deleteData(path, getToken())
            if (!response.isSuccessful) {
                throw Exception("Ошибка удаления: ${response.code()}")
            }
            Log.d("DataSync", "Данные удалены: $path")
        } catch (e: Exception) {
            Log.e("DataSync", "Ошибка удаления $path", e)
            throw e
        }
    }
}