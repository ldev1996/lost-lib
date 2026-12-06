package com.lostlib.data.database.dao

import androidx.room.*
import androidx.sqlite.db.SupportSQLiteQuery

import com.lostlib.data.database.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM medias ORDER BY name ASC")
    fun getAll(): Flow<List<MediaEntity>>

    @RawQuery(observedEntities = [MediaEntity::class])
    fun search(query: SupportSQLiteQuery): Flow<List<MediaEntity>>

    @Query(
        """
        SELECT medias.*
        FROM medias
        INNER JOIN media_fts
            ON media_fts.rowid = medias.id
        WHERE media_fts MATCH :query
        ORDER BY medias.name COLLATE NOCASE ASC
        """
    )
    fun searchFullText(query: String): Flow<List<MediaEntity>>

    @Query("SELECT * FROM medias WHERE id = :id")
    suspend fun getById(id: Long): MediaEntity?

    @Insert
    suspend fun insert(media: MediaEntity): Long

    @Update
    suspend fun update(media: MediaEntity)

    @Delete
    suspend fun delete(media: MediaEntity)
}
