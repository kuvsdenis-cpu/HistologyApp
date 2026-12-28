package com.vet.histology.data.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/**
 * Скачивает контент из Яндекс Облака в filesDir/content/.
 * Если файл уже есть — возвращает локальный путь.
 * Если нет — скачивает и сохраняет.
 */
object CloudContentRepository {

    private const val BASE_URL = "https://storage.yandexcloud.net/histology-content/"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private val gson = com.google.gson.Gson()

    /**
     * Гарантирует, что файл есть локально.
     * Возвращает File (локальный) или null, если скачать не удалось.
     */
    suspend fun ensureFile(context: Context, remotePath: String): File? = withContext(Dispatchers.IO) {
        val fileName = remotePath.substringAfterLast('/')
        val dir = File(context.filesDir, "content").apply { mkdirs() }
        val target = File(dir, fileName)

        if (target.exists() && target.length() > 0) {
            return@withContext target
        }

        val url = if (remotePath.startsWith("http")) remotePath else BASE_URL + remotePath
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                response.body?.byteStream()?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
            if (target.exists() && target.length() > 0) target else null
        } catch (e: Exception) {
            null
        }
    }

    /** Локальный путь, если файл уже скачан (без сети). */
    fun localFile(context: Context, remotePath: String): File? {
        val fileName = remotePath.substringAfterLast('/')
        val f = File(File(context.filesDir, "content"), fileName)
        return if (f.exists() && f.length() > 0) f else null
    }


    // ======================= SYNC =======================

    data class ManifestFile(
        val path: String,
        val sizeBytes: Long,
        val version: Int
    )

    data class CloudManifest(
        val version: Int,
        val updatedAt: String,
        val files: List<ManifestFile>
    )

    data class SyncResult(
        val downloaded: Int,
        val skipped: Int,
        val error: String?
    )

    private const val VERSIONS_FILE = "versions.json"
    private const val MANIFEST_URL = BASE_URL + "manifest.json"

    /**
     * Синхронизация контента с облаком:
     *   1. скачивает manifest.json
     *   2. сравнивает version с локальными (filesDir/content/versions.json)
     *   3. качает только новые/изменённые файлы
     *   4. сохраняет обновлённые версии
     *
     * Безопасно вызывать при старте: если сети нет — вернёт error,
     * локальные файлы останутся нетронутыми (offline работает).
     */
    suspend fun syncIfNeeded(context: Context): SyncResult = withContext(Dispatchers.IO) {
        // 1. manifest
        val manifestJson = try {
            downloadString(MANIFEST_URL)
        } catch (e: Exception) {
            return@withContext SyncResult(0, 0, "manifest download: ${e.message}")
        } ?: return@withContext SyncResult(0, 0, "manifest unavailable (empty)")

        val manifest = try {
            gson.fromJson(manifestJson, CloudManifest::class.java)
        } catch (e: Exception) {
            return@withContext SyncResult(0, 0, "manifest parse: ${e.message}")
        }

        // 2. локальные версии
        val versions = loadVersions(context)

        // 3. сравнение и загрузка
        var downloaded = 0
        var skipped = 0
        for (file in manifest.files) {
            val localVer = versions[file.path] ?: 0
            if (localVer >= file.version) {
                // версия совпадает — проверим, что файл реально есть
                val local = File(File(context.filesDir, "content"), file.path)
                if (local.exists() && local.length() > 0) {
                    skipped++
                    continue
                }
            }
            val ok = downloadToFile(BASE_URL + file.path, file.path, context)
            if (ok) {
                versions[file.path] = file.version
                downloaded++
            } else {
                // не удалось — оставляем старую версию, попробуем в следующий раз
                skipped++
            }
        }

        // 4. сохраняем версии
        saveVersions(context, versions)
        return@withContext SyncResult(downloaded, skipped, null)
    }

    private fun downloadString(url: String): String? {
        return try {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun downloadToFile(url: String, relativePath: String, context: Context): Boolean {
        return try {
            val target = File(File(context.filesDir, "content"), relativePath)
            target.parentFile?.mkdirs()
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return false
                resp.body?.byteStream()?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
            target.exists() && target.length() > 0
        } catch (e: Exception) {
            false
        }
    }

    private fun loadVersions(context: Context): MutableMap<String, Int> {
        val f = File(File(context.filesDir, "content"), VERSIONS_FILE)
        if (!f.exists()) return mutableMapOf()
        return try {
            val type = object : com.google.gson.reflect.TypeToken<MutableMap<String, Int>>() {}.type
            gson.fromJson<MutableMap<String, Int>>(f.readText(), type) ?: mutableMapOf()
        } catch (e: Exception) {
            mutableMapOf()
        }
    }

    private fun saveVersions(context: Context, versions: Map<String, Int>) {
        try {
            val dir = File(context.filesDir, "content").apply { mkdirs() }
            File(dir, VERSIONS_FILE).writeText(gson.toJson(versions))
        } catch (_: Exception) { }
    }

}
