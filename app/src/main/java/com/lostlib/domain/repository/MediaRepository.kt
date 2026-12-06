package com.lostlib.domain.repository

import com.lostlib.domain.model.*
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun getAll(): Flow<List<Media>>

    fun search(filter: MediaFilter): Flow<List<Media>>

    suspend fun getById(id: Long): Media?

    suspend fun insert(media: Media): Media

    suspend fun update(media: Media)

    suspend fun delete(media: Media)
}
