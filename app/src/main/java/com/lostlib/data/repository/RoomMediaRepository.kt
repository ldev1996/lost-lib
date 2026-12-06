package com.lostlib.data.repository

import com.lostlib.data.database.dao.MediaDao
import com.lostlib.data.database.entity.MediaEntity
import com.lostlib.domain.model.*
import com.lostlib.domain.repository.MediaRepository

import androidx.sqlite.db.*
import kotlinx.coroutines.flow.*

class RoomMediaRepository(
    private val mediaDao: MediaDao
) : MediaRepository {

    override fun getAll(): Flow<List<Media>> {
        return mediaDao.getAll().map { medias ->
            medias.map { it.toDomain() }
        }
    }

    override fun search(filter: MediaFilter): Flow<List<Media>> {
        val filteredMedia = mediaDao.search(
            filter.toFilteredQuery()
        )

        val query = filter.query.trim()

        if (query.isEmpty()) {
            return filteredMedia.map { medias ->
                medias.map { it.toDomain() }
            }
        }

        val ftsQuery = MediaSearchMatcher.toFtsQuery(query)
            ?: return flowOf(emptyList())

        return combine(
            filteredMedia,
            mediaDao.searchFullText(ftsQuery)
        ) { candidates, fullTextMatches ->
            MediaSearchMatcher.rank(
                candidates = candidates,
                fullTextMatches = fullTextMatches,
                query = query
            )
        }.map { medias ->
            medias.map { it.toDomain() }
        }
    }

    private fun MediaFilter.toFilteredQuery(): SupportSQLiteQuery {
        val conditions = mutableListOf<String>()
        val args = mutableListOf<Any>()

        if (kinds.isNotEmpty()) {
            val values = kinds.sortedBy { it.name }

            conditions += "kind IN (${values.joinToString(",") { "?" }})"
            args.addAll(values.map { it.name })
        }

        if (statuses.isNotEmpty()) {
            val values = statuses.sortedBy { it.name }

            conditions += "status IN (${values.joinToString(",") { "?" }})"
            args.addAll(values.map { it.name })
        }

        if (filter.ratings.isNotEmpty() || filter.unrated) {
            val ratingConditions = mutableListOf<String>()

            if (filter.ratings.isNotEmpty()) {
                ratingConditions += "rating IN (${filter.ratings.joinToString(",") { "?" }})"
                args.addAll(filter.ratings.sorted())
            }

            if (filter.unrated) {
                ratingConditions += "rating IS NULL"
            }

            conditions += "(${ratingConditions.joinToString(" OR ")})"
        }

        val sql = buildString {
            append("SELECT * FROM medias")

            if (conditions.isNotEmpty()) {
                append(" WHERE ")
                append(conditions.joinToString(" AND "))
            }

            append(" ORDER BY name COLLATE NOCASE ASC")
        }

        return SimpleSQLiteQuery(sql, args.toTypedArray())
    }

    override suspend fun getById(id: Long): Media? {
        return mediaDao.getById(id)?.toDomain()
    }

    override suspend fun insert(media: Media): Media {
        require(media.id == null) {
            "Only remote media can be inserted."
        }

        val id = mediaDao.insert(media.toEntity())

        return media.copy(
            id = id,
            coverSmallUrl = null
        )
    }

    override suspend fun update(media: Media) {
        requireNotNull(media.id) {
            "Only local media can be updated."
        }

        mediaDao.update(media.toEntity())
    }

    override suspend fun delete(media: Media) {
        requireNotNull(media.id) {
            "Only local media can be deleted."
        }

        mediaDao.delete(media.toEntity())
    }

    private fun MediaEntity.toDomain(): Media {
        return Media(
            id = id,
            kind = MediaKind.valueOf(kind),
            name = name,
            coverSmallUrl = null,
            coverLargeUrl = coverUrl,
            status = MediaStatus.valueOf(status),
            rating = rating,
            alias = alias
        )
    }

    private fun Media.toEntity(): MediaEntity {
        return MediaEntity(
            id = id ?: 0,
            kind = kind.name,
            name = name,
            coverUrl = coverLargeUrl,
            status = status.name,
            rating = rating,
            alias = alias
        )
    }
}
