package com.lostlib.data.provider.igdb

import com.lostlib.domain.model.Media
import com.lostlib.domain.model.MediaKind
import com.lostlib.domain.provider.MediaProvider
import com.lostlib.domain.settings.AppSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray

class IGDBGameProvider(
    private val settingsRepository: AppSettingsRepository,
    private val authClient: IGDBAuthClient = IGDBAuthClient(),
    private val httpClient: OkHttpClient = OkHttpClient()
) : MediaProvider {

    override val id = "igdb-games"
    override val name = "IGDB"
    override val kind = MediaKind.GAME

    override suspend fun search(query: String): List<Media> {
        if (query.isBlank()) return emptyList()

        val settings = settingsRepository.observeSettings().first()

        require(settings.igdbClientId.isNotBlank()) {
            "IGDB Client ID is not configured."
        }

        val clientSecret = settingsRepository.getIgdbClientSecret()
            ?: error("IGDB Client Secret is not configured.")

        val accessToken = authClient.getAccessToken(
            clientId = settings.igdbClientId,
            clientSecret = clientSecret
        )

        return withContext(Dispatchers.IO) {
            val escapedQuery = query
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")

            val queryBody = """
                    search "$escapedQuery";
                    fields name, cover.url, game_type.type;
                    where version_parent = null;
                    limit 50;
                """.trimIndent()

            val request = Request.Builder()
                .url(GAMES_URL)
                .addHeader("Client-ID", settings.igdbClientId)
                .addHeader("Authorization", "Bearer $accessToken")
                .post(
                    queryBody.toRequestBody(
                        "text/plain".toMediaType()
                    )
                )
                .build()

            httpClient.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                    ?: error("Empty IGDB response.")

                check(response.isSuccessful) {
                    "IGDB search failed: $responseBody"
                }

                parseGames(responseBody, query)
            }
        }
    }

    private fun parseGames(
        responseBody: String,
        query: String
    ): List<Media> {
        val games = JSONArray(responseBody)

        return buildList {
            for (index in 0 until games.length()) {
                val game = games.getJSONObject(index)

                val name = game.optString("name")
                    .takeIf(String::isNotBlank)
                    ?: continue

                val gameType = game.optJSONObject("game_type")
                    ?.optString("type")
                    .orEmpty()

                // Updates should not appear as independent games.
                if (gameType.equals("Update", ignoreCase = true)) {
                    continue
                }

                val cover = game.optJSONObject("cover")
                    ?: continue

                val coverUrl = cover.optString("url")
                    .takeIf(String::isNotBlank)
                    ?: continue

                val normalizedUrl = if (coverUrl.startsWith("//")) {
                    "https:$coverUrl"
                } else {
                    coverUrl
                }

                add(
                    Media(
                        kind = MediaKind.GAME,
                        name = name,
                        coverSmallUrl = normalizedUrl.replace(
                            "/t_thumb/",
                            "/t_cover_small/"
                        ),
                        coverLargeUrl = normalizedUrl.replace(
                            "/t_thumb/",
                            "/t_cover_big_2x/"
                        )
                    )
                )
            }
        }.sortedBy {
            when {
                it.name.equals(query.trim(), ignoreCase = true) -> 0
                it.name.startsWith(query.trim(), ignoreCase = true) -> 1
                else -> 2
            }
        }
    }

    companion object {
        private const val GAMES_URL =
            "https://api.igdb.com/v4/games"
    }
}
