package com.vet.histology.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.lang.reflect.Type

class AssetJsonLoader(private val context: Context) {

    /**
     * Открывает файл: сначала локальный кэш (filesDir/content/),
     * если его нет — из assets (fallback для первого запуска без сети).
     */
    private fun openOrAsset(fileName: String): java.io.InputStream {
        val local = java.io.File(context.filesDir, "content/$fileName")
        if (local.exists() && local.length() > 0L) {
            return local.inputStream()
        }
        return context.assets.open(fileName)
    }


    private val gson = Gson()

    /**
     * Вспомогательная функция для замены расширения .json на .dat
     */
    private fun getProtectedFileName(fileName: String): String {
        return if (fileName.endsWith(".json")) {
            fileName.replace(".json", ".dat")
        } else {
            fileName
        }
    }

    fun <T> loadJson(fileName: String, clazz: Class<T>): T? {
        return try {
            val protectedName = getProtectedFileName(fileName)
            val inputStream = openOrAsset(protectedName)
            val reader = InputStreamReader(inputStream)
            gson.fromJson(reader, clazz)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun <T> loadJsonList(fileName: String, type: Type): List<T> {
        return try {
            val protectedName = getProtectedFileName(fileName)
            val inputStream = openOrAsset(protectedName)
            val reader = InputStreamReader(inputStream)
            gson.fromJson(reader, type)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun loadStringMap(fileName: String): Map<String, String> {
        return try {
            val protectedName = getProtectedFileName(fileName)
            val inputStream = openOrAsset(protectedName)
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<Map<String, String>>() {}.type
            gson.fromJson(reader, type)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }

    fun <T> loadJsonWithType(fileName: String, type: Type): T? {
        return try {
            val protectedName = getProtectedFileName(fileName)
            val inputStream = openOrAsset(protectedName)
            val reader = InputStreamReader(inputStream)
            gson.fromJson(reader, type)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadGlossary(): Map<String, String> {
        return try {
            Log.d("AssetJsonLoader", "Загрузка glossary.dat...")
            val inputStream = openOrAsset("glossary.dat")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<Map<String, String>>() {}.type
            val result = gson.fromJson<Map<String, String>>(reader, type)
            Log.d("AssetJsonLoader", "✅ glossary.dat загружен, записей: ${result.size}")
            result
        } catch (e: Exception) {
            Log.e("AssetJsonLoader", "Ошибка загрузки glossary.dat", e)
            e.printStackTrace()
            emptyMap()
        }
    }
}