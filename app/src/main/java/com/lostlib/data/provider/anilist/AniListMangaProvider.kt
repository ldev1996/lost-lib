package com.lostlib.data.provider.anilist

import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

import org.json.JSONObject
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

import com.lostlib.domain.model.Media
import com.lostlib.domain.model.MediaKind
import com.lostlib.domain.provider.MediaProvider

class AniListMangaProvider(
    private val client: OkHttpClient = OkHttpClient()
) : MediaProvider {

    override val id = "anilist-manga"
    override val name = "AniList"
    override val kind = MediaKind.MANGA

    override suspend fun search(query: String): List<Media> {
        if (query.isBlank()) return emptyList()

        val data = executeGraphQl(
            SEARCH_QUERY,
            JSONObject().put("search", query.trim())
        )

        val results = data
            .getJSONObject("Page")
            .getJSONArray("media")

        return (0 until results.length()).mapNotNull { index ->
            val item = results.getJSONObject(index)
            val title = item.getJSONObject("title")
            val cover = item.optJSONObject("coverImage")

            val romaji = title.optString("romaji")
                .takeIf { it.isNotBlank() && it != "null" }

            val english = title.optString("english")
                .takeIf { it.isNotBlank() && it != "null" }

            val native = title.optString("native")
                .takeIf { it.isNotBlank() && it != "null" }

            val name = romaji ?: english ?: native
            ?: return@mapNotNull null

            val coverSmallUrl = cover?.optString("medium")
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: cover?.optString("large")
                    ?.takeIf { it.isNotBlank() && it != "null" }
                ?: return@mapNotNull null

            val coverLargeUrl = cover?.optString("extraLarge")
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: coverSmallUrl

            Media(
                kind = kind,
                name = name,
                alias = english?.takeIf { it != name },
                coverSmallUrl = coverSmallUrl,
                coverLargeUrl = coverLargeUrl
            )
        }
    }

    private suspend fun executeGraphQl(
        query: String,
        variables: JSONObject
    ): JSONObject {
        val body = JSONObject()
            .put("query", query)
            .put("variables", variables)
            .toString()
            .toRequestBody(JSON_MEDIA_TYPE)

        val request = Request.Builder()
            .url(API_URL)
            .post(body)
            .build()

        val responseBody = client.newCall(request).await().use { response ->
            if (!response.isSuccessful) {
                throw IOException("AniList request failed: HTTP ${response.code}")
            }

            response.body?.string()
                ?: throw IOException("AniList returned an empty response.")
        }

        val json = JSONObject(responseBody)

        if (json.has("errors")) {
            throw IOException(
                "AniList GraphQL error: ${json.getJSONArray("errors")}"
            )
        }

        return json.optJSONObject("data")
            ?: throw IOException("AniList response has no data.")
    }

    private suspend fun Call.await(): Response =
        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                cancel()
            }

            enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isActive) {
                        continuation.resume(response)
                    } else {
                        response.close()
                    }
                }
            })
        }

    private companion object {
        const val API_URL = "https://graphql.anilist.co"

        val JSON_MEDIA_TYPE =
            "application/json; charset=utf-8".toMediaType()

        const val SEARCH_QUERY = """
            query (${'$'}search: String) {
                Page(perPage: 10) {
                    media(search: ${'$'}search, type: MANGA) {
                        title {
                            romaji
                            english
                            native
                        }
                        coverImage {
                            extraLarge
                            medium
                        }
                    }
                }
            }
        """
    }
}
