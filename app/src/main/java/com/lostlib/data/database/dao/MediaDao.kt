package com.lostlib.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import com.lostlib.data.database.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM medias ORDER BY name ASC")
    fun getAll(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM medias WHERE id = :id")
    suspend fun getById(id: Long): MediaEntity?

    @Insert
    suspend fun insert(media: MediaEntity): Long

    @Update
    suspend fun update(media: MediaEntity)

    @Delete
    suspend fun delete(media: MediaEntity)
}
