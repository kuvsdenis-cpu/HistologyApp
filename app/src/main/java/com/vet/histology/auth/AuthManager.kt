package com.vet.histology.auth

import android.content.Context
import androidx.core.net.toUri
import androidx.browser.customtabs.CustomTabsIntent
import com.google.gson.Gson
import okhttp3.*
import java.io.IOException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthManager(private val context: Context) {

    companion object {
        // ===== ИСПРАВЛЕНО: совпадает с манифестом =====
        private const val CLIENT_ID = "2d9d34716d6f41b9951a7e8188cb09e1"   // замените на свой
        private const val REDIRECT_URI = "histojourney://auth"
        private const val AUTH_URL = "https://oauth.yandex.ru/authorize"
        private const val TOKEN_URL = "https://oauth.yandex.ru/token"
        private const val SCOPE = "login:info login:birthday login:email"
    }

    private val okHttpClient = OkHttpClient()
    private val gson = Gson()

    private var accessToken: String? = null
    private var refreshToken: String? = null

    fun getToken(): String? = accessToken

    fun startAuthorization() {
        val url = AUTH_URL.toUri()
            .buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", CLIENT_ID)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("scope", SCOPE)
            .build()
            .toString()

        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
            .launchUrl(context, url.toUri())
    }

    suspend fun handleCallback(uri: android.net.Uri): Boolean {
        val code = uri.getQueryParameter("code") ?: return false
        return exchangeCodeForToken(code)
    }

    private suspend fun exchangeCodeForToken(code: String): Boolean =
        suspendCancellableCoroutine { continuation ->
            val formBody = FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("client_id", CLIENT_ID)
                .add("redirect_uri", REDIRECT_URI)
                .build()

            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(formBody)
                .build()

            okHttpClient.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (!response.isSuccessful) {
                        continuation.resume(false)
                        return
                    }
                    val json = response.body?.string()
                    if (json == null) {
                        continuation.resume(false)
                        return
                    }
                    try {
                        val tokenData = gson.fromJson(json, TokenResponse::class.java)
                        accessToken = tokenData.access_token
                        refreshToken = tokenData.refresh_token
                        continuation.resume(true)
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                }
            })
        }

    fun logout() {
        accessToken = null
        refreshToken = null
    }

    fun isLoggedIn(): Boolean = accessToken != null

    private data class TokenResponse(
        val access_token: String,
        val refresh_token: String,
        val expires_in: Int
    )
}