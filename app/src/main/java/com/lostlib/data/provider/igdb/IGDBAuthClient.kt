package com.lostlib.data.provider.igdb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class IGDBAuthClient(
    private val httpClient: OkHttpClient = OkHttpClient()
) {
    private var accessToken: String? = null
    private var expiresAt: Long = 0L
    private val mutex = Mutex()

    suspend fun getAccessToken(
        clientId: String,
        clientSecret: String
    ): String = mutex.withLock {
        val now = System.currentTimeMillis()

        accessToken?.let { token ->
            if (now < expiresAt - TOKEN_EXPIRATION_MARGIN) {
                return@withLock token
            }
        }

        withContext(Dispatchers.IO) {
            val requestBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("client_secret", clientSecret)
                .add("grant_type", "client_credentials")
                .build()

            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(requestBody)
                .build()

            httpClient.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                    ?: error("Empty Twitch authentication response.")

                check(response.isSuccessful) {
                    "Twitch authentication failed: $responseBody"
                }

                val json = JSONObject(responseBody)
                val token = json.getString("access_token")
                val expiresIn = json.getLong("expires_in")

                accessToken = token
                expiresAt = System.currentTimeMillis() + expiresIn * 1000

                token
            }
        }
    }

    companion object {
        private const val TOKEN_URL =
            "https://id.twitch.tv/oauth2/token"

        private const val TOKEN_EXPIRATION_MARGIN = 60_000L
    }
}
