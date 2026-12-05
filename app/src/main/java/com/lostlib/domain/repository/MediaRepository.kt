package com.lostlib.domain.repository

import com.lostlib.domain.model.Media
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun getAll(): Flow<List<Media>>

    suspend fun getById(id: Long): Media?

    suspend fun insert(media: Media): Media

    suspend fun update(media: Media)

    suspend fun delete(media: Media)
}
