package com.lostlib.data.repository

import com.lostlib.data.database.dao.MediaDao
import com.lostlib.data.database.entity.MediaEntity
import com.lostlib.domain.model.Media
import com.lostlib.domain.model.MediaKind
import com.lostlib.domain.model.MediaStatus
import com.lostlib.domain.repository.MediaRepository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMediaRepository(
    private val mediaDao: MediaDao
) : MediaRepository {

    override fun getAll(): Flow<List<Media>> {
        return mediaDao.getAll().map { medias ->
            medias.map { it.toDomain() }
        }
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
