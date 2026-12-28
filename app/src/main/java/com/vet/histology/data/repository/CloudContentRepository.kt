package com.vet.histology.data.repository

import android.net.Uri

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object CloudContentRepository {

    private const val BASE_URL = "https://storage.yandexcloud.net/histology-content/"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    /**
     * Универсальный резолвер путей для изображений и медиа.
     * Приоритет: 1. Локальная директория синхронизации (files/content/)
     *            2. Assets приложения (fallback)
     */
    fun resolveMediaPath(context: Context, relativePath: String): Any {
        val normalizedPath = if (relativePath.contains("/")) {
            relativePath
        } else {
            "images/$relativePath"
        }
        
        val localFile = File(context.filesDir, "content/$normalizedPath")
        
        return if (localFile.exists() && localFile.length() > 0) {
            // Обход кэша Coil: добавляем ?v=lastModified для автоматического обновления
            Uri.fromFile(localFile).buildUpon()
                .appendQueryParameter("v", localFile.lastModified().toString())
                .build().toString()
        } else {
            "file:///android_asset/$normalizedPath"
        }
    }

    suspend fun ensureFile(context: Context, relativePath: String): File? = withContext(Dispatchers.IO) {
        // ИСПРАВЛЕНО: не добавляем лишний префикс content/, если он уже есть в пути
        val targetPath = if (relativePath.startsWith("content/")) {
            relativePath
        } else {
            "content/$relativePath"
        }
        
        val target = File(context.filesDir, targetPath)
        if (target.exists() && target.length() > 0) {
            return@withContext target
        }

        val url = if (relativePath.startsWith("http")) relativePath else BASE_URL + relativePath
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                target.parentFile?.mkdirs()
                response.body?.byteStream()?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
            if (target.exists() && target.length() > 0) target else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun localFile(context: Context, relativePath: String): File? {
        // ИСПРАВЛЕНО: не добавляем лишний префикс content/, если он уже есть в пути
        val targetPath = if (relativePath.startsWith("content/")) {
            relativePath
        } else {
            "content/$relativePath"
        }
        
        val f = File(context.filesDir, targetPath)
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

    suspend fun syncIfNeeded(context: Context): SyncResult = withContext(Dispatchers.IO) {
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

        val versions = loadVersions(context)
        var downloaded = 0
        var skipped = 0
        
        for (file in manifest.files) {
            val localVer = versions[file.path] ?: 0
            if (localVer >= file.version) {
                // ИСПРАВЛЕНО: не добавляем лишний префикс content/
                val localPath = if (file.path.startsWith("content/")) {
                    file.path
                } else {
                    "content/${file.path}"
                }
                val local = File(context.filesDir, localPath)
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
                skipped++
            }
        }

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
            // ИСПРАВЛЕНО: не добавляем лишний префикс content/
            val targetPath = if (relativePath.startsWith("content/")) {
                relativePath
            } else {
                "content/$relativePath"
            }
            
            val target = File(context.filesDir, targetPath)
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
            e.printStackTrace()
            false
        }
    }

    private fun loadVersions(context: Context): MutableMap<String, Int> {
        val f = File(context.filesDir, "content/$VERSIONS_FILE")
        if (!f.exists()) return mutableMapOf()
        return try {
            val type = object : TypeToken<MutableMap<String, Int>>() {}.type
            gson.fromJson<MutableMap<String, Int>>(f.readText(), type) ?: mutableMapOf()
        } catch (e: Exception) {
            mutableMapOf()
        }
    }

    private fun saveVersions(context: Context, versions: Map<String, Int>) {
        try {
            val dir = File(context.filesDir, "content").apply { mkdirs() }
            File(dir, VERSIONS_FILE).writeText(gson.toJson(versions))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
