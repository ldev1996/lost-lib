package com.lostlib.data.repository

import com.lostlib.data.database.entity.MediaEntity

import java.text.Normalizer
import java.util.Locale

internal object MediaSearchMatcher {

    private val TOKEN_REGEX = Regex("[\\p{L}\\p{N}]+")
    private val MARK_REGEX = Regex("\\p{M}+")

    fun toFtsQuery(query: String): String? {
        val tokens = TOKEN_REGEX
            .findAll(query.lowercase(Locale.ROOT))
            .map { it.value }
            .toList()

        if (tokens.isEmpty()) return null

        return tokens.joinToString(" ") { "$it*" }
    }

    fun rank(
        candidates: List<MediaEntity>,
        fullTextMatches: List<MediaEntity>,
        query: String
    ): List<MediaEntity> {
        val queryTokens = tokenize(query)

        if (queryTokens.isEmpty()) return emptyList()

        val fullTextIds = fullTextMatches
            .mapTo(mutableSetOf()) { it.id }

        val normalizedQuery = queryTokens.joinToString(" ")

        return candidates.mapNotNull { media ->
            if (media.id in fullTextIds) {
                RankedMedia(
                    media = media,
                    priority = 0,
                    score = fullTextScore(media, normalizedQuery)
                )
            } else {
                val distance = fuzzyDistance(media, queryTokens)
                    ?: return@mapNotNull null

                RankedMedia(
                    media = media,
                    priority = 1,
                    score = distance
                )
            }
        }
            .sortedWith(
                compareBy<RankedMedia> { it.priority }
                    .thenBy { it.score }
                    .thenBy { it.media.name.lowercase(Locale.ROOT) }
            )
            .map { it.media }
    }

    private fun fullTextScore(
        media: MediaEntity,
        query: String
    ): Int {
        val fields = listOf(
            media.name,
            media.alias.orEmpty()
        ).map { tokenize(it).joinToString(" ") }

        return when {
            fields.any { it == query } -> 0
            fields.any { it.startsWith(query) } -> 1
            else -> 2
        }
    }

    private fun fuzzyDistance(
        media: MediaEntity,
        queryTokens: List<String>
    ): Int? {
        val targetTokens = tokenize(
            "${media.name} ${media.alias.orEmpty()}"
        )

        if (targetTokens.isEmpty()) return null

        var totalDistance = 0

        for (queryToken in queryTokens) {
            val maxDistance = when (queryToken.length) {
                in 1..3 -> 0
                in 4..7 -> 1
                else -> 2
            }

            val bestDistance = targetTokens.minOfOrNull {
                damerauLevenshtein(queryToken, it)
            } ?: return null

            if (bestDistance > maxDistance) return null

            totalDistance += bestDistance
        }

        return totalDistance
    }

    private fun tokenize(value: String): List<String> {
        val normalized = Normalizer
            .normalize(value, Normalizer.Form.NFD)
            .replace(MARK_REGEX, "")
            .lowercase(Locale.ROOT)

        return TOKEN_REGEX
            .findAll(normalized)
            .map { it.value }
            .toList()
    }

    private fun damerauLevenshtein(
        first: String,
        second: String
    ): Int {
        val rows = first.length
        val columns = second.length
        val maximum = rows + columns

        val matrix = Array(rows + 2) {
            IntArray(columns + 2)
        }

        matrix[0][0] = maximum

        for (i in 0..rows) {
            matrix[i + 1][0] = maximum
            matrix[i + 1][1] = i
        }

        for (j in 0..columns) {
            matrix[0][j + 1] = maximum
            matrix[1][j + 1] = j
        }

        val lastSeen = mutableMapOf<Char, Int>()

        for (i in 1..rows) {
            var lastMatchColumn = 0

            for (j in 1..columns) {
                val previousRow = lastSeen[second[j - 1]] ?: 0
                val previousColumn = lastMatchColumn

                val cost = if (first[i - 1] == second[j - 1]) {
                    lastMatchColumn = j
                    0
                } else {
                    1
                }

                matrix[i + 1][j + 1] = minOf(
                    matrix[i][j] + cost,
                    matrix[i + 1][j] + 1,
                    matrix[i][j + 1] + 1,
                    matrix[previousRow][previousColumn] +
                            (i - previousRow - 1) +
                            1 +
                            (j - previousColumn - 1)
                )
            }

            lastSeen[first[i - 1]] = i
        }

        return matrix[rows + 1][columns + 1]
    }

    private data class RankedMedia(
        val media: MediaEntity,
        val priority: Int,
        val score: Int
    )
}
